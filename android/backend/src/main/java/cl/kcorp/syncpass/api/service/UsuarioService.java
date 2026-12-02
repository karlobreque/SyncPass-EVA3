package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.repository.CatalogoRepository;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final CatalogoRepository repo;

    public UsuarioService(CatalogoRepository repo) {
        this.repo = repo;
    }

    public List<Modelos.RolItem> roles() {
        return repo.roles();
    }

    public List<Modelos.UsuarioItem> usuarios() {
        return repo.usuarios();
    }

    public Modelos.UsuarioItem porId(int id) {
        return repo.usuarioPorId(id)
            .orElseThrow(() -> ApiException.noEncontrado("No existe el usuario " + id));
    }

    public Modelos.UsuarioItem porCorreo(String correo) {
        return repo.usuarioPorCorreo(correo)
            .orElseThrow(() -> ApiException.noEncontrado("No existe un usuario con correo " + correo));
    }

    @Transactional
    public Modelos.UsuarioItem crear(Peticiones.UsuarioRequest r) {
        if (r.correo() == null || r.correo().isBlank()) {
            throw ApiException.solicitudInvalida("El correo es obligatorio.");
        }
        String correo = r.correo().trim();
        repo.usuarioPorCorreo(correo).ifPresent(u -> {
            throw ApiException.conflicto("Ya existe un usuario con correo " + correo);
        });
        int idRol = r.idRol() == null ? rolId("Beneficiario") : r.idRol();
        int id = repo.crear(
            idRol,
            texto(r.nombreUsuario(), correo.substring(0, correo.indexOf('@') > 0 ? correo.indexOf('@') : correo.length())),
            texto(r.nombreMostrar(), correo),
            correo,
            texto(r.estado(), "ACTIVO")
        );
        return porId(id);
    }

    @Transactional
    public Modelos.UsuarioItem actualizar(int id, Peticiones.UsuarioRequest r) {
        porId(id);
        repo.actualizar(id, r.idRol(), r.nombreUsuario(), r.nombreMostrar(), r.correo(), r.estado());
        return porId(id);
    }

    @Transactional
    public void eliminar(int id) {
        porId(id);
        repo.eliminar(id);
    }

    /**
     * Login: busca o crea el usuario a partir del correo de Cognito.
     * El rol se toma del primer grupo conocido; si no hay grupos, Beneficiario.
     */
    @Transactional
    public Modelos.UsuarioItem obtenerOCrear(String email, String nombre, List<String> grupos) {
        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El token no contiene correo.");
        }
        String correo = email.trim();
        return repo.usuarioPorCorreo(correo).orElseGet(() -> {
            String rol = rolDesdeGrupos(grupos);
            String base = correo.contains("@") ? correo.substring(0, correo.indexOf('@')) : correo;
            String sufijo = String.valueOf(System.currentTimeMillis() % 10_000);
            int id = repo.crear(
                rolId(rol),
                base + "_" + sufijo,
                texto(nombre, correo),
                correo,
                "ACTIVO"
            );
            return porId(id);
        });
    }

    private int rolId(String nombre) {
        return repo.rolIdPorNombre(nombre)
            .orElseThrow(() -> ApiException.solicitudInvalida("No existe el rol " + nombre + " en la base de datos."));
    }

    private static String rolDesdeGrupos(List<String> grupos) {
        for (String grupo : grupos == null ? List.<String>of() : grupos) {
            String g = grupo == null ? "" : grupo.toLowerCase(Locale.ROOT);
            if (g.contains("admin")) {
                return "Administrador";
            }
            if (g.contains("docente") || g.contains("profesor")) {
                return "Docente";
            }
            if (g.contains("voluntario") || g.contains("colaborador")) {
                return "Voluntario";
            }
            if (g.contains("beneficiario") || g.contains("estudiante") || g.contains("cliente")) {
                return "Beneficiario";
            }
        }
        return "Beneficiario";
    }

    private static String texto(String valor, String porDefecto) {
        return valor == null || valor.isBlank() ? porDefecto : valor.trim();
    }
}
