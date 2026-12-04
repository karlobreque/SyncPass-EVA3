package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Encuesta;
import com.duoc.cursos.service.EncuestaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
// Se aceptan las dos rutas: la que usa la web y la que usa la app Android
// (/api/supabase/sync/encuestas) para la cola offline.
@RequestMapping({"/api/supabase/encuestas", "/api/supabase/sync/encuestas"})
@RequiredArgsConstructor
public class EncuestaController {

    private final EncuestaService service;

    @GetMapping("/evento/{idEvento}")
    public ResponseEntity<ApiResponse<List<Encuesta>>> listarPorEvento(@PathVariable Long idEvento) {
        return ResponseEntity.ok(ApiResponse.ok(service.listarPorEvento(idEvento), "Encuestas del evento"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Encuesta>> responder(@RequestBody Map<String, Object> body) {
        // La web manda id_inscripcion y la app id_inscripcion: se aceptan ambos.
        Long idInscripcion = numero(body, "id_inscripcion", "idInscripcion");
        Short calificacion = Short.valueOf(numero(body, "calificacion").toString());
        Object utilidad = body.get("utilidad");
        Object comentarios = body.get("comentarios");
        return ResponseEntity.ok(ApiResponse.ok(
                service.responder(
                        idInscripcion,
                        calificacion,
                        utilidad != null ? utilidad.toString() : "MUY_UTIL",
                        comentarios != null ? comentarios.toString() : null),
                "Encuesta registrada"));
    }

    private Long numero(Map<String, Object> body, String... claves) {
        for (String clave : claves) {
            Object valor = body.get(clave);
            if (valor != null) {
                return Long.valueOf(valor.toString());
            }
        }
        throw new IllegalArgumentException("Falta " + claves[0]);
    }
}
