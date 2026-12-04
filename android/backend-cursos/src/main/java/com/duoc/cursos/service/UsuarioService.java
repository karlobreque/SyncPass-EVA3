package com.duoc.cursos.service;

import com.duoc.cursos.common.dto.ResponsableRef;
import com.duoc.cursos.model.Rol;
import com.duoc.cursos.model.SupabaseUsuario;
import com.duoc.cursos.repository.SupabaseRolRepository;
import com.duoc.cursos.repository.SupabaseUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final SupabaseUsuarioRepository usuarioRepo;
    private final SupabaseRolRepository rolRepo;

    public List<SupabaseUsuario> listar() {
        return usuarioRepo.findAll();
    }

    /**
     * Usuarios de un rol (DOCENTE o VOLUNTARIO) que se pueden asignar como
     * responsables de un proyecto o de un evento.
     */
    public List<ResponsableRef> listarPorRol(String rol) {
        String buscado = rol == null ? "" : rol.trim().toUpperCase();
        return usuarioRepo.findAll().stream()
                .filter(u -> u.getRol() != null && u.getRol().getNombre() != null
                        && buscado.equals(u.getRol().getNombre().trim().toUpperCase()))
                .map(u -> ResponsableRef.builder()
                        .idUsuario(u.getIdUsuario())
                        .nombre(u.getNombreMostrar() != null && !u.getNombreMostrar().isBlank()
                                ? u.getNombreMostrar()
                                : u.getNombreUsuario())
                        .correo(u.getCorreo())
                        .rol(buscado)
                        .build())
                .toList();
    }

    public SupabaseUsuario obtenerPorCorreo(String correo) {
        SupabaseUsuario u = usuarioRepo.findByCorreo(correo);
        if (u == null) throw new RuntimeException("Usuario no encontrado por correo: " + correo);
        return u;
    }

    public SupabaseUsuario obtenerOCrearPorCorreo(String correo, String nombreMostrar, String cognitoRole) {
        SupabaseUsuario existente = usuarioRepo.findByCorreo(correo);
        if (existente != null) return existente;

        String roleMap = switch (cognitoRole) {
            case "Administrador", "administrador", "admin" -> "Administrador";
            case "Docente", "docente" -> "Docente";
            case "Voluntario", "voluntario", "colaborador" -> "Voluntario";
            default -> "Beneficiario";
        };
        Rol rol = rolRepo.findByNombre(roleMap);
        if (rol == null) rol = rolRepo.findByNombre("Beneficiario");

        SupabaseUsuario u = new SupabaseUsuario();
        u.setRol(rol);
        u.setNombreUsuario(correo.split("@")[0] + "_" + System.currentTimeMillis() % 10000);
        u.setNombreMostrar(nombreMostrar != null ? nombreMostrar : correo);
        u.setCorreo(correo);
        u.setEstado("ACTIVO");
        return usuarioRepo.save(u);
    }
    public SupabaseUsuario obtener(Long id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + id));
    }

    @Transactional
    public SupabaseUsuario crear(SupabaseUsuario u) {
        if (u.getIdRolTmp() != null) {
            Rol rol = rolRepo.findById(u.getIdRolTmp()).orElse(null);
            u.setRol(rol);
        } else if (u.getRol() != null && u.getRol().getIdRol() == null && u.getRol().getNombre() != null) {
            Rol rol = rolRepo.findByNombre(u.getRol().getNombre());
            u.setRol(rol);
        }
        return usuarioRepo.save(u);
    }

    @Transactional
    public SupabaseUsuario actualizar(Long id, SupabaseUsuario datos) {
        SupabaseUsuario u = obtener(id);
        if (datos.getNombreUsuario() != null) u.setNombreUsuario(datos.getNombreUsuario());
        if (datos.getNombreMostrar() != null) u.setNombreMostrar(datos.getNombreMostrar());
        if (datos.getCorreo() != null) u.setCorreo(datos.getCorreo());
        if (datos.getEstado() != null) u.setEstado(datos.getEstado());
        if (datos.getIdRolTmp() != null) {
            Rol rol = rolRepo.findById(datos.getIdRolTmp()).orElse(null);
            u.setRol(rol);
        } else if (datos.getRol() != null && datos.getRol().getIdRol() != null) {
            Rol rol = rolRepo.findById(datos.getRol().getIdRol()).orElse(null);
            u.setRol(rol);
        }
        return usuarioRepo.save(u);
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioRepo.deleteById(id);
    }
}