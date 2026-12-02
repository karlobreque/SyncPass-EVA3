package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.service.EventoService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/supabase/eventos")
public class EventoController {

    private final EventoService service;

    public EventoController(EventoService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<Modelos.Evento>> listar(
        @RequestParam(required = false) Integer idProyecto,
        @RequestParam(name = "id_proyecto", required = false) Integer idProyectoSnake,
        @RequestParam(required = false) Integer idVoluntario,
        @RequestParam(name = "id_voluntario", required = false) Integer idVoluntarioSnake
    ) {
        return ApiResponse.of(service.listar(
            idProyecto != null ? idProyecto : idProyectoSnake,
            idVoluntario != null ? idVoluntario : idVoluntarioSnake
        ));
    }

    @GetMapping("/proyecto/{id}")
    public ApiResponse<List<Modelos.Evento>> porProyecto(@PathVariable int id) {
        return ApiResponse.of(service.listar(id, null));
    }

    @GetMapping("/voluntario/{id}")
    public ApiResponse<List<Modelos.Evento>> porVoluntario(@PathVariable int id) {
        return ApiResponse.of(service.listar(null, id));
    }

    @GetMapping("/{id}")
    public ApiResponse<Modelos.Evento> obtener(@PathVariable int id) {
        return ApiResponse.of(service.obtener(id));
    }

    @PostMapping
    public ApiResponse<Modelos.Evento> crear(@RequestBody Peticiones.EventoRequest body) {
        return ApiResponse.of(service.crear(body));
    }

    @PutMapping("/{id}")
    public ApiResponse<Modelos.Evento> actualizar(
        @PathVariable int id,
        @RequestBody Peticiones.EventoRequest body
    ) {
        return ApiResponse.of(service.actualizar(id, body));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> eliminar(@PathVariable int id) {
        service.eliminar(id);
        return ApiResponse.of(true);
    }
}
