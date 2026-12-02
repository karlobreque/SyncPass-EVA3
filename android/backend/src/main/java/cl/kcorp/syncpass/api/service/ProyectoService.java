package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.repository.ProyectoRepository;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProyectoService {

    private final ProyectoRepository repo;

    public ProyectoService(ProyectoRepository repo) {
        this.repo = repo;
    }

    public List<Modelos.Proyecto> listar(Integer idCoordinador) {
        return repo.findAll(idCoordinador);
    }

    public Modelos.Proyecto obtener(int id) {
        return repo.findById(id)
            .orElseThrow(() -> ApiException.noEncontrado("No existe el proyecto " + id));
    }

    @Transactional
    public Modelos.Proyecto crear(Peticiones.ProyectoRequest r, int idCoordinador) {
        validar(r, true);
        int id = repo.crear(r, idCoordinador);
        return obtener(id);
    }

    @Transactional
    public Modelos.Proyecto actualizar(int id, Peticiones.ProyectoRequest r) {
        obtener(id);
        validar(r, false);
        repo.actualizar(id, r);
        return obtener(id);
    }

    @Transactional
    public void eliminar(int id) {
        obtener(id);
        repo.eliminar(id);
    }

    private void validar(Peticiones.ProyectoRequest r, boolean esCreacion) {
        if (esCreacion && (r.titulo() == null || r.titulo().isBlank())) {
            throw ApiException.solicitudInvalida("El título del proyecto es obligatorio.");
        }
        if (esCreacion && (r.fechaInicio() == null || r.fechaTermino() == null)) {
            throw ApiException.solicitudInvalida("Las fechas de inicio y término son obligatorias.");
        }
        if (r.fechaInicio() != null && r.fechaTermino() != null && r.fechaInicio().compareTo(r.fechaTermino()) > 0) {
            throw ApiException.solicitudInvalida("La fecha de término no puede ser anterior a la de inicio.");
        }
        validarFormato(r.fechaInicio());
        validarFormato(r.fechaTermino());
    }

    private void validarFormato(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return;
        }
        try {
            LocalDate.parse(fecha.substring(0, 10));
        } catch (DateTimeParseException | StringIndexOutOfBoundsException ex) {
            throw ApiException.solicitudInvalida("La fecha '" + fecha + "' no usa el formato yyyy-MM-dd.");
        }
    }
}
