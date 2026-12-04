package com.duoc.cursos.service;

import com.duoc.cursos.model.Encuesta;
import com.duoc.cursos.model.Inscripcion;
import com.duoc.cursos.repository.EncuestaRepository;
import com.duoc.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EncuestaService {

    private final EncuestaRepository encuestaRepo;
    private final InscripcionRepository inscripcionRepo;

    public List<Encuesta> listarPorEvento(Long idEvento) {
        List<Inscripcion> inscripciones = inscripcionRepo.findByEvento_IdEvento(idEvento);
        return inscripciones.stream()
                .map(i -> encuestaRepo.findByInscripcion_IdInscripcion(i.getIdInscripcion()).orElse(null))
                .filter(e -> e != null)
                .toList();
    }

    @Transactional
    public Encuesta responder(Long idInscripcion, Short calificacion, String utilidad, String comentarios) {
        Inscripcion ins = inscripcionRepo.findById(idInscripcion)
                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada: " + idInscripcion));

        Optional<Encuesta> existente = encuestaRepo.findByInscripcion_IdInscripcion(idInscripcion);
        if (existente.isPresent()) {
            Encuesta e = existente.get();
            e.setCalificacion(calificacion);
            e.setUtilidad(utilidad);
            e.setComentarios(comentarios);
            return encuestaRepo.save(e);
        }

        Encuesta e = new Encuesta();
        e.setInscripcion(ins);
        e.setCalificacion(calificacion);
        e.setUtilidad(utilidad);
        e.setComentarios(comentarios);
        e.setFechaRespuesta(OffsetDateTime.now());
        e.setEstadoSincronizacion("SINCRONIZADO");
        e.setIdentificadorOperacion(UUID.randomUUID());
        return encuestaRepo.save(e);
    }

    public Encuesta obtener(Long id) {
        return encuestaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Encuesta no encontrada: " + id));
    }
}