package com.duoc.cursos.service;

import com.duoc.cursos.model.Proyecto;
import com.duoc.cursos.model.SupabaseUsuario;
import com.duoc.cursos.repository.AreaTematicaRepository;
import com.duoc.cursos.repository.ProyectoRepository;
import com.duoc.cursos.repository.SupabaseUsuarioRepository;
import com.duoc.cursos.repository.UnidadVecinalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProyectoService {

    private final ProyectoRepository proyectoRepo;
    private final SupabaseUsuarioRepository usuarioRepo;
    private final UnidadVecinalRepository unidadRepo;
    private final AreaTematicaRepository areaRepo;
    private final ResponsableService responsableService;
    private final BorradoService borradoService;

    public List<Proyecto> listar() {
        return proyectoRepo.findAll();
    }

    public List<Proyecto> listarPorCoordinador(Long idCoordinador) {
        return proyectoRepo.findByCoordinador_IdUsuario(idCoordinador);
    }

    public Proyecto obtener(Long id) {
        return proyectoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado: " + id));
    }

    @Transactional
    public Proyecto crear(Proyecto p, Long idCoordinador) {
        Long coordId = idCoordinador != null ? idCoordinador : p.getIdCoordinadorTmp();
        SupabaseUsuario coordinador = usuarioRepo.findById(coordId)
                .orElseThrow(() -> new RuntimeException("Usuario coordinador no encontrado: " + coordId));
        p.setCoordinador(coordinador);

        if (p.getUnidad() == null || p.getUnidad().getIdUnidad() == null) {
            Long uid = p.getIdUnidadTmp() != null ? p.getIdUnidadTmp() : 1L;
            p.setUnidad(unidadRepo.findById(uid).orElse(unidadRepo.findById(1L).orElse(null)));
        }
        if (p.getArea() == null || p.getArea().getIdArea() == null) {
            Long aid = p.getIdAreaTmp() != null ? p.getIdAreaTmp() : 1L;
            p.setArea(areaRepo.findById(aid).orElse(areaRepo.findById(1L).orElse(null)));
        }
        if (p.getEstado() == null) p.setEstado("PLANIFICADO");
        Proyecto creado = proyectoRepo.save(p);

        // Responsables: si el cliente no los envia, el coordinador queda como
        // docente responsable para que el proyecto nunca quede huerfano.
        List<Long> docentes = p.getDocentesIds();
        List<Long> voluntarios = p.getVoluntariosIds();
        boolean sinIds = (docentes == null || docentes.isEmpty())
                && (voluntarios == null || voluntarios.isEmpty());
        if (sinIds) {
            docentes = List.of(coordinador.getIdUsuario());
            voluntarios = List.of();
        }
        responsableService.reemplazarProyecto(creado.getIdProyecto(), docentes, voluntarios);
        return proyectoRepo.findById(creado.getIdProyecto()).orElse(creado);
    }

    @Transactional
    public Proyecto actualizar(Long id, Proyecto datos) {
        Proyecto p = obtener(id);
        if (datos.getTitulo() != null) p.setTitulo(datos.getTitulo());
        if (datos.getDescripcion() != null) p.setDescripcion(datos.getDescripcion());
        if (datos.getFechaInicio() != null) p.setFechaInicio(datos.getFechaInicio());
        if (datos.getFechaTermino() != null) p.setFechaTermino(datos.getFechaTermino());
        if (datos.getEstado() != null) p.setEstado(datos.getEstado());
        Proyecto guardado = proyectoRepo.save(p);

        // Solo se reemplazan los responsables si el cliente los envia: si no,
        // se conservan los que ya tenia.
        if (datos.getDocentesIds() != null || datos.getVoluntariosIds() != null) {
            responsableService.reemplazarProyecto(
                    guardado.getIdProyecto(),
                    datos.getDocentesIds(),
                    datos.getVoluntariosIds());
            return proyectoRepo.findById(guardado.getIdProyecto()).orElse(guardado);
        }
        return guardado;
    }

    @Transactional
    public void eliminar(Long id) {
        // Cascada: el proyecto tiene eventos (y los eventos inscripciones), y las
        // claves foraneas impedian el borrado directo (500).
        borradoService.eliminarProyecto(id);
    }
}