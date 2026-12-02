package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.config.CognitoAuthFilter;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/supabase")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/roles")
    public ApiResponse<List<Modelos.RolItem>> roles() {
        return ApiResponse.of(service.roles());
    }

    @GetMapping("/usuarios")
    public ApiResponse<List<Modelos.UsuarioItem>> usuarios() {
        return ApiResponse.of(service.usuarios());
    }

    @GetMapping("/usuarios/correo/{correo}")
    public ApiResponse<Modelos.UsuarioItem> porCorreo(@PathVariable String correo) {
        return ApiResponse.of(service.porCorreo(correo));
    }

    @GetMapping("/usuarios/{id}")
    public ApiResponse<Modelos.UsuarioItem> porId(@PathVariable int id) {
        return ApiResponse.of(service.porId(id));
    }

    @PostMapping("/usuarios/me")
    public ApiResponse<Modelos.UsuarioItem> me(
        @RequestBody Peticiones.UsuarioMeRequest body,
        HttpServletRequest request
    ) {
        @SuppressWarnings("unchecked")
        List<String> grupos = (List<String>) request.getAttribute(CognitoAuthFilter.ATTR_GROUPS);
        return ApiResponse.of(service.obtenerOCrear(body.email(), body.nombreMostrar(), grupos));
    }

    @PostMapping("/usuarios")
    public ApiResponse<Modelos.UsuarioItem> crear(@RequestBody Peticiones.UsuarioRequest body) {
        return ApiResponse.of(service.crear(body));
    }

    @PutMapping("/usuarios/{id}")
    public ApiResponse<Modelos.UsuarioItem> actualizar(
        @PathVariable int id,
        @RequestBody Peticiones.UsuarioRequest body
    ) {
        return ApiResponse.of(service.actualizar(id, body));
    }

    @DeleteMapping("/usuarios/{id}")
    public ApiResponse<Boolean> eliminar(@PathVariable int id) {
        service.eliminar(id);
        return ApiResponse.of(true);
    }
}
