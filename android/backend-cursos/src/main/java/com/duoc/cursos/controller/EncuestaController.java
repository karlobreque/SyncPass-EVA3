package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Encuesta;
import com.duoc.cursos.service.EncuestaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supabase/encuestas")
@RequiredArgsConstructor
public class EncuestaController {

    private final EncuestaService service;

    @GetMapping("/evento/{idEvento}")
    public ResponseEntity<ApiResponse<List<Encuesta>>> listarPorEvento(@PathVariable Long idEvento) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorEvento(idEvento), "Encuestas del evento"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Encuesta>> responder(@RequestBody Map<String, Object> body) {
        Long idInscripcion = Long.valueOf(body.get("id_inscripcion").toString());
        Short calificacion = Short.valueOf(body.get("calificacion").toString());
        String utilidad = body.get("utilidad") != null ? body.get("utilidad").toString() : "MUY_UTIL";
        String comentarios = body.get("comentarios") != null ? body.get("comentarios").toString() : null;
        return ResponseEntity.ok(ApiResponse.ok(service.responder(idInscripcion, calificacion, utilidad, comentarios), "Encuesta registrada"));
    }
}