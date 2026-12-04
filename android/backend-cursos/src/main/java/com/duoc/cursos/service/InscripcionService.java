package com.duoc.cursos.service;

import com.duoc.cursos.model.Evento;
import com.duoc.cursos.model.Inscripcion;
import com.duoc.cursos.model.SupabaseUsuario;
import com.duoc.cursos.repository.EventoRepository;
import com.duoc.cursos.repository.InscripcionRepository;
import com.duoc.cursos.repository.SupabaseUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InscripcionService {

    private final InscripcionRepository inscripcionRepo;
    private final SupabaseUsuarioRepository usuarioRepo;
    private final EventoRepository eventoRepo;

    public List<Inscripcion> listarPorUsuario(Long idUsuario) {
        return inscripcionRepo.findByUsuario_IdUsuario(idUsuario);
    }

    public List<Inscripcion> listarPorEvento(Long idEvento) {
        return inscripcionRepo.findByEvento_IdEvento(idEvento);
    }

    @Transactional
    public Inscripcion inscribir(Long idUsuario, Long idEvento) {
        SupabaseUsuario usuario = usuarioRepo.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + idUsuario));
        Evento evento = eventoRepo.findById(idEvento)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado: " + idEvento));

        Optional<Inscripcion> existente = inscripcionRepo.findByUsuario_IdUsuarioAndEvento_IdEvento(idUsuario, idEvento);
        if (existente.isPresent()) {
            Inscripcion ins = existente.get();
            ins.setEstado("INSCRITO");
            return inscripcionRepo.save(ins);
        }

        Inscripcion ins = new Inscripcion();
        ins.setUsuario(usuario);
        ins.setEvento(evento);
        ins.setFechaInscripcion(OffsetDateTime.now());
        ins.setEstado("INSCRITO");
        return inscripcionRepo.save(ins);
    }

    @Transactional
    public Inscripcion cancelar(Long idUsuario, Long idEvento) {
        Inscripcion ins = inscripcionRepo.findByUsuario_IdUsuarioAndEvento_IdEvento(idUsuario, idEvento)
                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada"));
        ins.setEstado("CANCELADO");
        return inscripcionRepo.save(ins);
    }

    public Inscripcion obtener(Long id) {
        return inscripcionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada: " + id));
    }
}