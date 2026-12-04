package com.duoc.cursos.repository;

import com.duoc.cursos.model.SupabaseUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupabaseUsuarioRepository extends JpaRepository<SupabaseUsuario, Long> {
    boolean existsByCorreo(String correo);
    boolean existsByNombreUsuario(String nombreUsuario);
    SupabaseUsuario findByCorreo(String correo);
}