package com.duoc.cursos.repository;

import com.duoc.cursos.model.AreaTematica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AreaTematicaRepository extends JpaRepository<AreaTematica, Long> {
}