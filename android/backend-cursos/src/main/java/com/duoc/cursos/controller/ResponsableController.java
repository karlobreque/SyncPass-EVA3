package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.common.dto.ResponsableRef;
import com.duoc.cursos.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Candidatos a responsables de un proyecto o de un evento.
 *
 * El listado completo de usuarios es solo para administradores
 * (``/api/supabase/usuarios``), pero cualquier docente necesita ver a los
 * docentes y voluntarios disponibles para asignarlos, igual que en la app
 * Android. Se expone solo lo necesario: id, nombre, correo y rol.
 */
@RestController
@RequestMapping("/api/supabase")
@RequiredArgsConstructor
public class ResponsableController {

    private final UsuarioService usuarioService;

    @GetMapping("/docentes")
    public ResponseEntity<ApiResponse<List<ResponsableRef>>> docentes() {
        return ResponseEntity.ok(ApiResponse.ok(
                usuarioService.listarPorRol("DOCENTE"), "Docentes disponibles"));
    }

    @GetMapping("/voluntarios")
    public ResponseEntity<ApiResponse<List<ResponsableRef>>> voluntarios() {
        return ResponseEntity.ok(ApiResponse.ok(
                usuarioService.listarPorRol("VOLUNTARIO"), "Voluntarios disponibles"));
    }
}
