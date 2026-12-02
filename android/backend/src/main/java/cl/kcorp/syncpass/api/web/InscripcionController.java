package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.service.InscripcionService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/supabase/inscripciones")
public class InscripcionController {

    private final InscripcionService service;

    public InscripcionController(InscripcionService service) {
        this.service = service;
    }

    @GetMapping("/usuario/{id}")
    public ApiResponse<List<Modelos.Inscripcion>> porUsuario(@PathVariable int id) {
        return ApiResponse.of(service.porUsuario(id));
    }

    @GetMapping("/evento/{id}")
    public ApiResponse<List<Modelos.Inscripcion>> porEvento(@PathVariable int id) {
        return ApiResponse.of(service.porEvento(id));
    }

    @GetMapping("/{id}")
    public ApiResponse<Modelos.Inscripcion> obtener(@PathVariable int id) {
        return ApiResponse.of(service.obtener(id));
    }

    @PostMapping
    public ApiResponse<Modelos.Inscripcion> inscribir(@RequestBody Peticiones.InscripcionRequest body) {
        if (body.idUsuario() == null || body.idEvento() == null) {
            throw ApiException.solicitudInvalida("id_usuario e id_evento son obligatorios.");
        }
        return ApiResponse.of(service.inscribir(body.idUsuario(), body.idEvento()));
    }

    @DeleteMapping("/{idUsuario}/{idEvento}")
    public ApiResponse<Boolean> desinscribir(
        @PathVariable int idUsuario,
        @PathVariable int idEvento
    ) {
        return ApiResponse.of(service.desinscribir(idUsuario, idEvento));
    }
}
