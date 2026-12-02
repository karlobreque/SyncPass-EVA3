package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.repository.EventoRepository;
import cl.kcorp.syncpass.api.repository.ProyectoRepository;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventoService {

    private final EventoRepository repo;
    private final ProyectoRepository proyectos;

    public EventoService(EventoRepository repo, ProyectoRepository proyectos) {
        this.repo = repo;
        this.proyectos = proyectos;
    }

    public List<Modelos.Evento> listar(Integer idProyecto, Integer idVoluntario) {
        if (idVoluntario != null) {
            return repo.findByVoluntario(idVoluntario);
        }
        if (idProyecto != null) {
            return repo.findByProyecto(idProyecto);
        }
        return repo.findAll();
    }

    public Modelos.Evento obtener(int id) {
        return repo.findById(id)
            .orElseThrow(() -> ApiException.noEncontrado("No existe el evento " + id));
    }

    @Transactional
    public Modelos.Evento crear(Peticiones.EventoRequest r) {
        validar(r, true);
        int id = repo.crear(r);
        return obtener(id);
    }

    @Transactional
    public Modelos.Evento actualizar(int id, Peticiones.EventoRequest r) {
        Modelos.Evento actual = obtener(id);
        validar(r, false);
        repo.actualizar(id, r);
        return obtener(id);
    }

    @Transactional
    public void eliminar(int id) {
        obtener(id);
        repo.eliminar(id);
    }

    private void validar(Peticiones.EventoRequest r, boolean esCreacion) {
        if (esCreacion && r.idProyecto() == null) {
            throw ApiException.solicitudInvalida("El proyecto del evento es obligatorio.");
        }
        if (esCreacion && (r.nombre() == null || r.nombre().isBlank())) {
            throw ApiException.solicitudInvalida("El nombre del evento es obligatorio.");
        }
        if (esCreacion && (r.fechaInicio() == null || r.fechaTermino() == null)) {
            throw ApiException.solicitudInvalida("Las fechas de inicio y término son obligatorias.");
        }
        if (r.fechaInicio() != null && r.fechaTermino() != null && r.fechaInicio().compareTo(r.fechaTermino()) > 0) {
            throw ApiException.solicitudInvalida("La fecha de término no puede ser anterior a la de inicio.");
        }
        if (r.idProyecto() != null && !proyectos.existe(r.idProyecto())) {
            throw ApiException.noEncontrado("No existe el proyecto " + r.idProyecto());
        }
        if (r.radioValidacionMetros() != null && r.radioValidacionMetros() <= 0) {
            throw ApiException.solicitudInvalida("El radio de validación debe ser mayor que cero.");
        }
        validarFechaHora(r.fechaInicio());
        validarFechaHora(r.fechaTermino());
    }

    private void validarFechaHora(String valor) {
        if (valor == null || valor.isBlank()) {
            return;
        }
        try {
            LocalDateTime.parse(valor);
        } catch (DateTimeParseException ex) {
            throw ApiException.solicitudInvalida("La fecha y hora '" + valor + "' no usan el formato yyyy-MM-ddTHH:mm.");
        }
    }
}
