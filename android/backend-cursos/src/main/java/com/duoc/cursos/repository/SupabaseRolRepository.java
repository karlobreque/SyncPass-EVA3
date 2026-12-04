package com.duoc.cursos.repository;

import com.duoc.cursos.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupabaseRolRepository extends JpaRepository<Rol, Long> {
    boolean existsByNombre(String nombre);
    Rol findByNombre(String nombre);
}