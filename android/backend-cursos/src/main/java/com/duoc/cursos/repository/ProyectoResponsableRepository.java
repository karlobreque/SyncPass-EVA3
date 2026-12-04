package com.duoc.cursos.repository;

import com.duoc.cursos.model.ProyectoResponsable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProyectoResponsableRepository extends JpaRepository<ProyectoResponsable, Long> {
    List<ProyectoResponsable> findByProyecto_IdProyecto(Long idProyecto);

    void deleteByProyecto_IdProyecto(Long idProyecto);
}
