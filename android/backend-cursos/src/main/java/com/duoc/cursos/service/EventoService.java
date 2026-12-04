package com.duoc.cursos.service;

import com.duoc.cursos.model.Evento;
import com.duoc.cursos.model.Proyecto;
import com.duoc.cursos.repository.EventoRepository;
import com.duoc.cursos.repository.ProyectoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository eventoRepo;
    private final ProyectoRepository proyectoRepo;
    private final ResponsableService responsableService;
    private final BorradoService borradoService;

    public List<Evento> listar() {
        return eventoRepo.findAll();
    }

    public List<Evento> listarPorProyecto(Long idProyecto) {
        return eventoRepo.findByProyecto_IdProyecto(idProyecto);
    }

    public Evento obtener(Long id) {
        return eventoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado: " + id));
    }

    @Transactional
    public Evento crear(Evento e) {
        Long idProyecto = (e.getProyecto() != null && e.getProyecto().getIdProyecto() != null)
                ? e.getProyecto().getIdProyecto() : e.getIdProyectoTmp();
        if (idProyecto == null) {
            throw new RuntimeException("id_proyecto es requerido");
        }
        Proyecto proyecto = proyectoRepo.findById(idProyecto)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado: " + idProyecto));
        e.setProyecto(proyecto);
        if (e.getEstado() == null) e.setEstado("PROGRAMADO");
        if (e.getRadioValidacionMetros() == null) e.setRadioValidacionMetros(100);
        Evento creado = eventoRepo.save(e);

        List<Long> docentes = e.getDocentesIds();
        List<Long> voluntarios = e.getVoluntariosIds();
        boolean sinIds = (docentes == null || docentes.isEmpty())
                && (voluntarios == null || voluntarios.isEmpty());
        if (sinIds) {
            // Sin responsables explicitos, el evento hereda los del proyecto:
            // asi el voluntario del proyecto ve tambien sus eventos.
            docentes = proyecto.getDocentes().stream()
                    .map(r -> r.getIdUsuario())
                    .filter(java.util.Objects::nonNull)
                    .toList();
            voluntarios = proyecto.getVoluntarios().stream()
                    .map(r -> r.getIdUsuario())
                    .filter(java.util.Objects::nonNull)
                    .toList();
        }
        responsableService.reemplazarEvento(creado.getIdEvento(), docentes, voluntarios);
        return eventoRepo.findById(creado.getIdEvento()).orElse(creado);
    }

    @Transactional
    public Evento actualizar(Long id, Evento datos) {
        Evento e = obtener(id);
        if (datos.getNombre() != null) e.setNombre(datos.getNombre());
        if (datos.getDescripcion() != null) e.setDescripcion(datos.getDescripcion());
        if (datos.getFechaInicio() != null) e.setFechaInicio(datos.getFechaInicio());
        if (datos.getFechaTermino() != null) e.setFechaTermino(datos.getFechaTermino());
        if (datos.getCuposMaximos() != null) e.setCuposMaximos(datos.getCuposMaximos());
        if (datos.getRecinto() != null) e.setRecinto(datos.getRecinto());
        if (datos.getDireccion() != null) e.setDireccion(datos.getDireccion());
        if (datos.getRegion() != null) e.setRegion(datos.getRegion());
        if (datos.getComuna() != null) e.setComuna(datos.getComuna());
        if (datos.getRadioValidacionMetros() != null) e.setRadioValidacionMetros(datos.getRadioValidacionMetros());
        if (datos.getLatitud() != null) e.setLatitud(datos.getLatitud());
        if (datos.getLongitud() != null) e.setLongitud(datos.getLongitud());
        if (datos.getEstado() != null) e.setEstado(datos.getEstado());
        Evento guardado = eventoRepo.save(e);

        // Solo se reemplazan los responsables si el cliente los envia.
        if (datos.getDocentesIds() != null || datos.getVoluntariosIds() != null) {
            responsableService.reemplazarEvento(
                    guardado.getIdEvento(),
                    datos.getDocentesIds(),
                    datos.getVoluntariosIds());
            return eventoRepo.findById(guardado.getIdEvento()).orElse(guardado);
        }
        return guardado;
    }

    @Transactional
    public void eliminar(Long id) {
        // Cascada: el evento puede tener responsables, inscripciones, asistencias
        // y encuestas; las claves foraneas impedian el borrado directo (500).
        borradoService.eliminarEvento(id);
    }
}