package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Proyecto;
import com.duoc.cursos.service.ProyectoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supabase/proyectos")
@RequiredArgsConstructor
public class ProyectoController {

    private final ProyectoService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Proyecto>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listar(), "Proyectos obtenidos exitosamente"));
    }

    @GetMapping("/coordinador/{idCoordinador}")
    public ResponseEntity<ApiResponse<List<Proyecto>>> listarPorCoordinador(@PathVariable Long idCoordinador) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorCoordinador(idCoordinador), "Proyectos del coordinador"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Proyecto>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.obtener(id), "Proyecto obtenido"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DOCENTE')")
    public ResponseEntity<ApiResponse<Proyecto>> crear(@RequestBody Proyecto p, @RequestParam Long idCoordinador) {
        return ResponseEntity.ok(ApiResponse.ok(service.crear(p, idCoordinador), "Proyecto creado exitosamente"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DOCENTE')")
    public ResponseEntity<ApiResponse<Proyecto>> actualizar(@PathVariable Long id, @RequestBody Proyecto datos) {
        return ResponseEntity.ok(ApiResponse.ok(service.actualizar(id, datos), "Proyecto actualizado"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DOCENTE')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Proyecto eliminado exitosamente"));
    }
}