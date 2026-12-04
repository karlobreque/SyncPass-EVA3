package com.duoc.cursos.repository;

import com.duoc.cursos.model.UnidadVecinal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UnidadVecinalRepository extends JpaRepository<UnidadVecinal, Long> {
}