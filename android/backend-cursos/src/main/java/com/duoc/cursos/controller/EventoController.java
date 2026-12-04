package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Evento;
import com.duoc.cursos.service.EventoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supabase/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Evento>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listar(), "Eventos obtenidos"));
    }

    @GetMapping("/proyecto/{idProyecto}")
    public ResponseEntity<ApiResponse<List<Evento>>> listarPorProyecto(@PathVariable Long idProyecto) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorProyecto(idProyecto), "Eventos del proyecto"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Evento>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.obtener(id), "Evento obtenido"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DOCENTE')")
    public ResponseEntity<ApiResponse<Evento>> crear(@RequestBody Evento e) {
        return ResponseEntity.ok(ApiResponse.ok(service.crear(e), "Evento creado exitosamente"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DOCENTE')")
    public ResponseEntity<ApiResponse<Evento>> actualizar(@PathVariable Long id, @RequestBody Evento datos) {
        return ResponseEntity.ok(ApiResponse.ok(service.actualizar(id, datos), "Evento actualizado"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DOCENTE')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Evento eliminado exitosamente"));
    }
}