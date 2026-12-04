package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Asistencia;
import com.duoc.cursos.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supabase/asistencias")
@RequiredArgsConstructor
public class AsistenciaController {

    private final AsistenciaService service;

    @GetMapping("/evento/{idEvento}")
    public ResponseEntity<ApiResponse<List<Asistencia>>> listarPorEvento(@PathVariable Long idEvento) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorEvento(idEvento), "Asistencias del evento"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('VOLUNTARIO')")
    public ResponseEntity<ApiResponse<Asistencia>> registrar(@RequestBody Map<String, Object> body) {
        Long idInscripcion = Long.valueOf(body.get("idInscripcion").toString());
        BigDecimal lat = body.get("latitud") != null ? new BigDecimal(body.get("latitud").toString()) : null;
        BigDecimal lng = body.get("longitud") != null ? new BigDecimal(body.get("longitud").toString()) : null;
        return ResponseEntity.ok(ApiResponse.ok(service.registrar(idInscripcion, lat, lng), "Asistencia registrada"));
    }
}