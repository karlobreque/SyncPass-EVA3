package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.SupabaseUsuario;
import com.duoc.cursos.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supabase/usuarios")
@RequiredArgsConstructor
public class SupabaseUsuarioController {

    private final UsuarioService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<List<SupabaseUsuario>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listar(), "Usuarios obtenidos exitosamente"));
    }

    @GetMapping("/correo/{correo}")
    public ResponseEntity<ApiResponse<SupabaseUsuario>> obtenerPorCorreo(@PathVariable String correo) {
        return ResponseEntity.ok(ApiResponse.ok(service.obtenerPorCorreo(correo), "Usuario obtenido"));
    }

    @GetMapping("/{id:[0-9]+}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<SupabaseUsuario>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.obtener(id), "Usuario obtenido"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<SupabaseUsuario>> crear(@RequestBody SupabaseUsuario u) {
        return ResponseEntity.ok(ApiResponse.ok(service.crear(u), "Usuario creado exitosamente"));
    }

    @PostMapping("/me")
    public ResponseEntity<ApiResponse<SupabaseUsuario>> obtenerOCrearMe(@AuthenticationPrincipal Jwt jwt, @RequestBody(required = false) Map<String, String> body) {
        String email = (body != null && body.get("email") != null) ? body.get("email") : jwt.getClaimAsString("email");
        if (email == null) email = jwt.getClaimAsString("username");
        String name = (body != null && body.get("nombreMostrar") != null) ? body.get("nombreMostrar") : null;
        if (name == null && body != null) name = body.get("name");
        if (name == null) name = jwt.getClaimAsString("name");
        if (name == null) name = jwt.getClaimAsString("given_name");
        if (name == null) name = jwt.getClaimAsString("preferred_username");
        if (name == null) name = email;
        List<String> groups = jwt.getClaimAsStringList("cognito:groups");
        String cognitoRole = (groups != null && !groups.isEmpty()) ? groups.get(0) : "Beneficiario";
        SupabaseUsuario u = service.obtenerOCrearPorCorreo(email, name, cognitoRole);
        return ResponseEntity.ok(ApiResponse.ok(u, "Usuario obtenido/creado"));
    }

    @PutMapping("/{id:[0-9]+}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<SupabaseUsuario>> actualizar(@PathVariable Long id, @RequestBody SupabaseUsuario datos) {
        return ResponseEntity.ok(ApiResponse.ok(service.actualizar(id, datos), "Usuario actualizado"));
    }

    @DeleteMapping("/{id:[0-9]+}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Usuario eliminado exitosamente"));
    }
}