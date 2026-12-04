package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Inscripcion;
import com.duoc.cursos.service.InscripcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supabase/inscripciones")
@RequiredArgsConstructor
public class InscripcionController {

    private final InscripcionService service;

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<ApiResponse<List<Inscripcion>>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorUsuario(idUsuario), "Inscripciones del usuario"));
    }

    @GetMapping("/evento/{idEvento}")
    public ResponseEntity<ApiResponse<List<Inscripcion>>> listarPorEvento(@PathVariable Long idEvento) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorEvento(idEvento), "Inscripciones del evento"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Inscripcion>> inscribir(@RequestBody Map<String, Long> body) {
        Long idUsuario = Long.valueOf(body.get("idUsuario").toString());
        Long idEvento = Long.valueOf(body.get("idEvento").toString());
        return ResponseEntity.ok(ApiResponse.ok(service.inscribir(idUsuario, idEvento), "Inscripción exitosa"));
    }

    @DeleteMapping("/{idUsuario}/{idEvento}")
    public ResponseEntity<ApiResponse<Inscripcion>> cancelar(@PathVariable Long idUsuario, @PathVariable Long idEvento) {
        return ResponseEntity.ok(ApiResponse.ok(service.cancelar(idUsuario, idEvento), "Inscripción cancelada"));
    }
}