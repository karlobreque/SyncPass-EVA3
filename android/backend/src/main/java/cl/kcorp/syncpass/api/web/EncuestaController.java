package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.service.EncuestaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/supabase")
public class EncuestaController {

    private final EncuestaService service;

    public EncuestaController(EncuestaService service) {
        this.service = service;
    }

    @GetMapping("/encuestas/evento/{id}")
    public ApiResponse<List<Modelos.Encuesta>> porEvento(@PathVariable int id) {
        return ApiResponse.of(service.porEvento(id));
    }

    @PostMapping("/encuestas")
    public ApiResponse<Modelos.Encuesta> guardar(@RequestBody Peticiones.EncuestaRequest body) {
        return ApiResponse.of(service.guardar(body));
    }

    /** Alias usado por la cola offline de Android. */
    @PostMapping("/sync/encuestas")
    public ApiResponse<Modelos.Encuesta> sincronizar(@RequestBody Peticiones.EncuestaRequest body) {
        return ApiResponse.of(service.guardar(body));
    }
}
