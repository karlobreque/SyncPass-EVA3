package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.repository.EncuestaRepository;
import cl.kcorp.syncpass.api.repository.InscripcionRepository;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EncuestaService {

    private final EncuestaRepository repo;
    private final InscripcionRepository inscripciones;

    public EncuestaService(EncuestaRepository repo, InscripcionRepository inscripciones) {
        this.repo = repo;
        this.inscripciones = inscripciones;
    }

    public List<Modelos.Encuesta> porEvento(int idEvento) {
        return repo.findByEvento(idEvento);
    }

    @Transactional
    public Modelos.Encuesta guardar(Peticiones.EncuestaRequest r) {
        if (r.idInscripcion() == null) {
            throw ApiException.solicitudInvalida("id_inscripcion es obligatorio.");
        }
        if (!inscripciones.existe(r.idInscripcion())) {
            throw ApiException.noEncontrado("No existe la inscripción " + r.idInscripcion());
        }
        if (r.calificacion() == null || r.calificacion() < 1 || r.calificacion() > 5) {
            throw ApiException.solicitudInvalida("La calificación debe estar entre 1 y 5.");
        }
        String utilidad = r.utilidad() == null || r.utilidad().isBlank() ? "MUY_UTIL" : r.utilidad().trim();
        repo.guardar(
            r.idInscripcion(),
            r.calificacion(),
            utilidad,
            r.comentarios(),
            r.identificadorOperacion()
        );
        return repo.findByInscripcion(r.idInscripcion())
            .orElseThrow(() -> new IllegalStateException("La encuesta se guardó pero no se pudo leer."));
    }
}
