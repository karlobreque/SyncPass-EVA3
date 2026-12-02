package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.service.ProyectoService;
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
@RequestMapping("/supabase/proyectos")
public class ProyectoController {

    private final ProyectoService service;

    public ProyectoController(ProyectoService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<Modelos.Proyecto>> listar(
        @RequestParam(required = false) Integer idCoordinador,
        @RequestParam(name = "id_coordinador", required = false) Integer idCoordinadorSnake
    ) {
        return ApiResponse.of(service.listar(idCoordinador != null ? idCoordinador : idCoordinadorSnake));
    }

    @GetMapping("/coordinador/{id}")
    public ApiResponse<List<Modelos.Proyecto>> porCoordinador(@PathVariable int id) {
        return ApiResponse.of(service.listar(id));
    }

    @GetMapping("/{id}")
    public ApiResponse<Modelos.Proyecto> obtener(@PathVariable int id) {
        return ApiResponse.of(service.obtener(id));
    }

    @PostMapping
    public ApiResponse<Modelos.Proyecto> crear(
        @RequestBody Peticiones.ProyectoRequest body,
        @RequestParam(required = false) Integer idCoordinador,
        @RequestParam(name = "id_coordinador", required = false) Integer idCoordinadorSnake
    ) {
        Integer coordinador = idCoordinador != null ? idCoordinador : idCoordinadorSnake;
        if (coordinador == null) {
            throw ApiException.solicitudInvalida("Falta el parámetro idCoordinador.");
        }
        return ApiResponse.of(service.crear(body, coordinador));
    }

    @PutMapping("/{id}")
    public ApiResponse<Modelos.Proyecto> actualizar(
        @PathVariable int id,
        @RequestBody Peticiones.ProyectoRequest body
    ) {
        return ApiResponse.of(service.actualizar(id, body));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> eliminar(@PathVariable int id) {
        service.eliminar(id);
        return ApiResponse.of(true);
    }
}
