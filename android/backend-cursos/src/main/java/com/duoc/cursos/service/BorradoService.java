package com.duoc.cursos.service;

import com.duoc.cursos.model.Evento;
import com.duoc.cursos.model.Inscripcion;
import com.duoc.cursos.repository.AsistenciaRepository;
import com.duoc.cursos.repository.EncuestaRepository;
import com.duoc.cursos.repository.EventoRepository;
import com.duoc.cursos.repository.EventoResponsableRepository;
import com.duoc.cursos.repository.InscripcionRepository;
import com.duoc.cursos.repository.ProyectoRepository;
import com.duoc.cursos.repository.ProyectoResponsableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Borrado en cascada de proyectos y eventos.
 *
 * La base tiene claves foraneas reales: un proyecto con eventos no se puede
 * borrar directamente (la API respondia 500 con
 * {@code violates foreign key constraint "fk_evento_proyecto"}), y lo mismo
 * ocurre con un evento que tiene inscripciones, asistencias o encuestas.
 *
 * Aqui se borra de abajo hacia arriba: primero las filas que dependen y al
 * final el padre.
 */
@Service
@RequiredArgsConstructor
public class BorradoService {

    private final ProyectoRepository proyectoRepo;
    private final EventoRepository eventoRepo;
    private final ProyectoResponsableRepository proyectoResponsableRepo;
    private final EventoResponsableRepository eventoResponsableRepo;
    private final InscripcionRepository inscripcionRepo;
    private final AsistenciaRepository asistenciaRepo;
    private final EncuestaRepository encuestaRepo;

    /** Borra un proyecto junto con sus eventos y todo lo que cuelga de ellos. */
    @Transactional
    public void eliminarProyecto(Long idProyecto) {
        List<Evento> eventos = eventoRepo.findByProyecto_IdProyecto(idProyecto);
        for (Evento evento : eventos) {
            eliminarDependenciasDeEvento(evento);
        }
        if (!eventos.isEmpty()) {
            eventoRepo.deleteAll(eventos);
            eventoRepo.flush();
        }

        proyectoResponsableRepo.deleteByProyecto_IdProyecto(idProyecto);
        proyectoRepo.flush();

        proyectoRepo.deleteById(idProyecto);
    }

    /** Borra un evento con sus responsables, inscripciones, asistencias y encuestas. */
    @Transactional
    public void eliminarEvento(Long idEvento) {
        Evento evento = eventoRepo.findById(idEvento).orElse(null);
        if (evento != null) {
            eliminarDependenciasDeEvento(evento);
        }
        eventoRepo.deleteById(idEvento);
    }

    /** Borra lo que depende de un evento: responsables, inscripciones, asistencias y encuestas. */
    private void eliminarDependenciasDeEvento(Evento evento) {
        Long idEvento = evento.getIdEvento();

        List<Inscripcion> inscripciones = inscripcionRepo.findByEvento_IdEvento(idEvento);
        for (Inscripcion inscripcion : inscripciones) {
            asistenciaRepo.findByInscripcion_IdInscripcion(inscripcion.getIdInscripcion())
                    .ifPresent(asistenciaRepo::delete);
            encuestaRepo.findByInscripcion_IdInscripcion(inscripcion.getIdInscripcion())
                    .ifPresent(encuestaRepo::delete);
        }
        if (!inscripciones.isEmpty()) {
            inscripcionRepo.deleteAll(inscripciones);
            inscripcionRepo.flush();
        }

        eventoResponsableRepo.deleteByEvento_IdEvento(idEvento);
        eventoRepo.flush();
    }
}
