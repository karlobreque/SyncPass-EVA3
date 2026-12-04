package com.duoc.cursos.repository;

import com.duoc.cursos.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByProyecto_IdProyecto(Long idProyecto);
}