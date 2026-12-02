package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.repository.AsistenciaRepository;
import cl.kcorp.syncpass.api.repository.InscripcionRepository;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsistenciaService {

    private final AsistenciaRepository repo;
    private final InscripcionRepository inscripciones;

    public AsistenciaService(AsistenciaRepository repo, InscripcionRepository inscripciones) {
        this.repo = repo;
        this.inscripciones = inscripciones;
    }

    public List<Modelos.Asistencia> porEvento(int idEvento) {
        return repo.findByEvento(idEvento);
    }

    /**
     * Registro idempotente: el mismo identificador_operacion o la misma
     * inscripción no generan filas duplicadas. Es la base del reintento
     * offline desde Android.
     */
    @Transactional
    public Resultado registrar(Peticiones.AsistenciaRequest r) {
        if (r.idInscripcion() == null) {
            throw ApiException.solicitudInvalida("id_inscripcion es obligatorio.");
        }
        if (!inscripciones.existe(r.idInscripcion())) {
            throw ApiException.noEncontrado("No existe la inscripción " + r.idInscripcion());
        }

        Optional<Modelos.Asistencia> porIdentificador = repo.findByIdentificador(r.identificadorOperacion());
        if (porIdentificador.isPresent()) {
            return new Resultado(porIdentificador.get(), false);
        }
        Optional<Modelos.Asistencia> porInscripcion = repo.findByInscripcion(r.idInscripcion());
        if (porInscripcion.isPresent()) {
            return new Resultado(porInscripcion.get(), false);
        }

        String identificador = r.identificadorOperacion() == null || r.identificadorOperacion().isBlank()
            ? "ELEC-" + UUID.randomUUID()
            : r.identificadorOperacion().trim();
        String fecha = r.fechaMarcacion() == null || r.fechaMarcacion().isBlank()
            ? LocalDateTime.now().withNano(0).toString()
            : r.fechaMarcacion().trim();
        String estado = r.estadoValidacion() == null || r.estadoValidacion().isBlank()
            ? (r.latitud() != null && r.longitud() != null ? "VALIDADA" : "SIN_VALIDACION")
            : r.estadoValidacion().trim();

        try {
            repo.crear(
                r.idInscripcion(),
                fecha,
                r.latitud(),
                r.longitud(),
                estado,
                "SINCRONIZADO",
                identificador,
                r.registradoPor()
            );
        } catch (DataIntegrityViolationException ex) {
            // Reintento concurrente: devolvemos la fila que ganó la carrera.
            return repo.findByIdentificador(identificador)
                .or(() -> repo.findByInscripcion(r.idInscripcion()))
                .map(a -> new Resultado(a, false))
                .orElseThrow(() -> ex);
        }

        return repo.findByIdentificador(identificador)
            .map(a -> new Resultado(a, true))
            .orElseThrow(() -> new IllegalStateException("La asistencia se insertó pero no se pudo leer."));
    }

    public record Resultado(Modelos.Asistencia asistencia, boolean creada) {
    }
}
