package com.duoc.cursos.service;

import com.duoc.cursos.model.Asistencia;
import com.duoc.cursos.model.Inscripcion;
import com.duoc.cursos.repository.AsistenciaRepository;
import com.duoc.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepo;
    private final InscripcionRepository inscripcionRepo;

    public List<Asistencia> listarPorEvento(Long idEvento) {
        List<Inscripcion> inscripciones = inscripcionRepo.findByEvento_IdEvento(idEvento);
        return inscripciones.stream()
                .map(i -> asistenciaRepo.findByInscripcion_IdInscripcion(i.getIdInscripcion()).orElse(null))
                .filter(a -> a != null)
                .toList();
    }

    @Transactional
    public Asistencia registrar(Long idInscripcion, BigDecimal lat, BigDecimal lng) {
        Inscripcion ins = inscripcionRepo.findById(idInscripcion)
                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada: " + idInscripcion));

        Optional<Asistencia> existente = asistenciaRepo.findByInscripcion_IdInscripcion(idInscripcion);
        if (existente.isPresent()) {
            Asistencia a = existente.get();
            a.setEstadoValidacion("VALIDADA");
            a.setFechaMarcacion(OffsetDateTime.now());
            if (lat != null) a.setLatitud(lat);
            if (lng != null) a.setLongitud(lng);
            return asistenciaRepo.save(a);
        }

        Asistencia a = new Asistencia();
        a.setInscripcion(ins);
        a.setFechaMarcacion(OffsetDateTime.now());
        a.setLatitud(lat);
        a.setLongitud(lng);
        a.setEstadoValidacion("VALIDADA");
        a.setEstadoSincronizacion("SINCRONIZADO");
        a.setIdentificadorOperacion(UUID.randomUUID());
        return asistenciaRepo.save(a);
    }

    public Asistencia obtener(Long id) {
        return asistenciaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada: " + id));
    }
}