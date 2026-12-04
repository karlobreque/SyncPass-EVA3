package com.duoc.cursos.repository;

import com.duoc.cursos.model.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    Optional<Asistencia> findByInscripcion_IdInscripcion(Long idInscripcion);
}