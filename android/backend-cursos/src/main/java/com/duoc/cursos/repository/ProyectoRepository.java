package com.duoc.cursos.repository;

import com.duoc.cursos.model.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {
    List<Proyecto> findByCoordinador_IdUsuario(Long idCoordinador);
}