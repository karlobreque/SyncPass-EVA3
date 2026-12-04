package com.duoc.cursos.repository;

import com.duoc.cursos.model.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
    List<Inscripcion> findByUsuario_IdUsuario(Long idUsuario);
    List<Inscripcion> findByEvento_IdEvento(Long idEvento);
    Optional<Inscripcion> findByUsuario_IdUsuarioAndEvento_IdEvento(Long idUsuario, Long idEvento);
}