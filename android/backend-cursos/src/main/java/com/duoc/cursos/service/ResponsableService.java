package com.duoc.cursos.service;

import com.duoc.cursos.common.dto.ResponsableRef;
import com.duoc.cursos.model.Evento;
import com.duoc.cursos.model.EventoResponsable;
import com.duoc.cursos.model.Proyecto;
import com.duoc.cursos.model.ProyectoResponsable;
import com.duoc.cursos.model.SupabaseUsuario;
import com.duoc.cursos.repository.EventoRepository;
import com.duoc.cursos.repository.EventoResponsableRepository;
import com.duoc.cursos.repository.ProyectoRepository;
import com.duoc.cursos.repository.ProyectoResponsableRepository;
import com.duoc.cursos.repository.SupabaseUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda y reemplaza los responsables de proyectos y eventos.
 *
 * Sin esto, un proyecto o evento creado desde la web o desde el móvil queda
 * "sin responsables": el panel del voluntario no lo muestra y Android avisa
 * "Sin responsables asignados".
 */
@Service
@RequiredArgsConstructor
public class ResponsableService {

    private final ProyectoResponsableRepository proyectoRepo;
    private final EventoResponsableRepository eventoRepo;
    private final ProyectoRepository proyectos;
    private final EventoRepository eventos;
    private final SupabaseUsuarioRepository usuarioRepo;

    /**
     * Reemplaza los responsables de un proyecto.
     *
     * La coleccion del proyecto se vacia y se vuelve a llenar sobre la misma
     * instancia: con {@code orphanRemoval} Hibernate falla ("A collection with
     * orphan deletion was no longer referenced by the owning entity instance")
     * si se reemplaza la referencia de la coleccion por otra lista.
     */
    @Transactional
    public void reemplazarProyecto(Long idProyecto, List<Long> docentesIds, List<Long> voluntariosIds) {
        Proyecto proyecto = proyectos.findById(idProyecto).orElse(null);
        if (proyecto == null) {
            return;
        }
        // Se vacia y se hace flush para que las filas viejas se borren antes de
        // insertar las nuevas (puede repetirse un usuario en ambos conjuntos).
        proyecto.getFilasResponsables().clear();
        proyectoRepo.flush();

        for (Map.Entry<Long, String> asignacion : asignaciones(docentesIds, voluntariosIds).entrySet()) {
            SupabaseUsuario usuario = usuarioRepo.findById(asignacion.getKey()).orElse(null);
            if (usuario == null) {
                continue;
            }
            ProyectoResponsable fila = new ProyectoResponsable();
            fila.setProyecto(proyecto);
            fila.setUsuario(usuario);
            fila.setRol(asignacion.getValue());
            proyecto.getFilasResponsables().add(fila);
        }
        proyectos.save(proyecto);
    }

    /** Reemplaza los responsables de un evento (misma logica que el proyecto). */
    @Transactional
    public void reemplazarEvento(Long idEvento, List<Long> docentesIds, List<Long> voluntariosIds) {
        Evento evento = eventos.findById(idEvento).orElse(null);
        if (evento == null) {
            return;
        }
        evento.getFilasResponsables().clear();
        eventoRepo.flush();

        for (Map.Entry<Long, String> asignacion : asignaciones(docentesIds, voluntariosIds).entrySet()) {
            SupabaseUsuario usuario = usuarioRepo.findById(asignacion.getKey()).orElse(null);
            if (usuario == null) {
                continue;
            }
            EventoResponsable fila = new EventoResponsable();
            fila.setEvento(evento);
            fila.setUsuario(usuario);
            fila.setRol(asignacion.getValue());
            evento.getFilasResponsables().add(fila);
        }
        eventos.save(evento);
    }

    private Map<Long, String> asignaciones(List<Long> docentesIds, List<Long> voluntariosIds) {
        Map<Long, String> asignaciones = new LinkedHashMap<>();
        for (Long id : ids(docentesIds)) {
            asignaciones.put(id, ProyectoResponsable.ROL_DOCENTE);
        }
        for (Long id : ids(voluntariosIds)) {
            asignaciones.putIfAbsent(id, ProyectoResponsable.ROL_VOLUNTARIO);
        }
        return asignaciones;
    }

    private List<Long> ids(List<Long> valores) {
        if (valores == null) {
            return List.of();
        }
        return valores.stream().filter(v -> v != null && v > 0).distinct().toList();
    }

    /** Convierte una fila de responsable al contrato que ven la web y Android. */
    public ResponsableRef aRef(ProyectoResponsable fila) {
        return aRef(fila.getUsuario(), fila.getRol());
    }

    /** Convierte una fila de responsable al contrato que ven la web y Android. */
    public ResponsableRef aRef(EventoResponsable fila) {
        return aRef(fila.getUsuario(), fila.getRol());
    }

    private ResponsableRef aRef(SupabaseUsuario usuario, String rol) {
        if (usuario == null) {
            return ResponsableRef.builder().rol(rol).build();
        }
        return ResponsableRef.builder()
                .idUsuario(usuario.getIdUsuario())
                .nombre(usuario.getNombreMostrar())
                .correo(usuario.getCorreo())
                .rol(rol)
                .build();
    }
}
