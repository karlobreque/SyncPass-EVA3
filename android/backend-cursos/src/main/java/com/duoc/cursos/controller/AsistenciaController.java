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
// Se aceptan las dos rutas: la que usa la web y la que usa la app Android
// (/api/supabase/sync/asistencias) para la cola offline.
@RequestMapping({"/api/supabase/asistencias", "/api/supabase/sync/asistencias"})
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
        // La web manda idInscripcion y la app id_inscripcion: se aceptan ambos.
        Long idInscripcion = numero(body, "idInscripcion", "id_inscripcion");
        BigDecimal lat = decimal(body, "latitud");
        BigDecimal lng = decimal(body, "longitud");
        return ResponseEntity.ok(ApiResponse.ok(service.registrar(idInscripcion, lat, lng), "Asistencia registrada"));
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

    private BigDecimal decimal(Map<String, Object> body, String clave) {
        Object valor = body.get(clave);
        return valor != null ? new BigDecimal(valor.toString()) : null;
    }
}
