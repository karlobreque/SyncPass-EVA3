package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.service.AsistenciaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/supabase")
public class AsistenciaController {

    private final AsistenciaService service;

    public AsistenciaController(AsistenciaService service) {
        this.service = service;
    }

    @GetMapping("/asistencias/evento/{id}")
    public ApiResponse<List<Modelos.Asistencia>> porEvento(@PathVariable int id) {
        return ApiResponse.of(service.porEvento(id));
    }

    @PostMapping("/asistencias")
    public ResponseEntity<ApiResponse<Modelos.Asistencia>> registrar(
        @RequestBody Peticiones.AsistenciaRequest body
    ) {
        AsistenciaService.Resultado r = service.registrar(body);
        return ResponseEntity
            .status(r.creada() ? HttpStatus.CREATED : HttpStatus.OK)
            .body(ApiResponse.of(r.asistencia()));
    }

    /** Alias usado por la cola offline de Android. */
    @PostMapping("/sync/asistencias")
    public ResponseEntity<ApiResponse<Modelos.Asistencia>> sincronizar(
        @RequestBody Peticiones.AsistenciaRequest body
    ) {
        return registrar(body);
    }
}
