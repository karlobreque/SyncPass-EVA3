package cl.kcorp.syncpass.api.repository;

import cl.kcorp.syncpass.api.common.JdbcSupport;
import cl.kcorp.syncpass.api.dominio.Modelos;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogoRepository {

    private static final String SELECT_USUARIO = """
        SELECT u.id_usuario, u.id_rol, r.nombre AS rol_nombre, u.nombre_usuario,
               u.nombre_mostrar, u.correo, u.estado, u.fecha_creacion
        FROM usuario u
        JOIN rol r ON r.id_rol = u.id_rol
        """;

    private final JdbcTemplate jdbc;

    public CatalogoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Modelos.RolItem> roles() {
        return jdbc.query(
            "SELECT id_rol, nombre, descripcion FROM rol ORDER BY id_rol",
            (rs, i) -> new Modelos.RolItem(rs.getInt("id_rol"), rs.getString("nombre"), rs.getString("descripcion"))
        );
    }

    public Optional<Integer> rolIdPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return Optional.empty();
        }
        List<Integer> ids = jdbc.query(
            "SELECT id_rol FROM rol WHERE LOWER(nombre) = LOWER(?)",
            (rs, i) -> rs.getInt(1),
            nombre.trim()
        );
        return ids.stream().findFirst();
    }

    public List<Modelos.UsuarioItem> usuarios() {
        return jdbc.query(SELECT_USUARIO + " ORDER BY u.nombre_mostrar", this::mapUsuario);
    }

    public Optional<Modelos.UsuarioItem> usuarioPorId(int id) {
        List<Modelos.UsuarioItem> filas = jdbc.query(
            SELECT_USUARIO + " WHERE u.id_usuario = ?",
            this::mapUsuario,
            id
        );
        return filas.stream().findFirst();
    }

    public Optional<Modelos.UsuarioItem> usuarioPorCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            return Optional.empty();
        }
        List<Modelos.UsuarioItem> filas = jdbc.query(
            SELECT_USUARIO + " WHERE LOWER(u.correo) = LOWER(?)",
            this::mapUsuario,
            correo.trim()
        );
        return filas.stream().findFirst();
    }

    public int crear(
        int idRol,
        String nombreUsuario,
        String nombreMostrar,
        String correo,
        String estado
    ) {
        return JdbcSupport.insert(
            jdbc,
            """
            INSERT INTO usuario (id_rol, nombre_usuario, nombre_mostrar, correo, estado)
            VALUES (?, ?, ?, ?, ?)
            """,
            idRol,
            nombreUsuario,
            nombreMostrar,
            correo,
            estado
        );
    }

    public void actualizar(
        int idUsuario,
        Integer idRol,
        String nombreUsuario,
        String nombreMostrar,
        String correo,
        String estado
    ) {
        jdbc.update(
            """
            UPDATE usuario SET
                id_rol = COALESCE(?, id_rol),
                nombre_usuario = COALESCE(?, nombre_usuario),
                nombre_mostrar = COALESCE(?, nombre_mostrar),
                correo = COALESCE(?, correo),
                estado = COALESCE(?, estado)
            WHERE id_usuario = ?
            """,
            idRol,
            nombreUsuario,
            nombreMostrar,
            correo,
            estado,
            idUsuario
        );
    }

    public void eliminar(int idUsuario) {
        jdbc.update("DELETE FROM usuario WHERE id_usuario = ?", idUsuario);
    }

    private Modelos.UsuarioItem mapUsuario(ResultSet rs, int fila) throws SQLException {
        return new Modelos.UsuarioItem(
            rs.getInt("id_usuario"),
            rs.getInt("id_rol"),
            rs.getString("rol_nombre"),
            rs.getString("nombre_usuario"),
            rs.getString("nombre_mostrar"),
            rs.getString("correo"),
            rs.getString("estado"),
            JdbcSupport.iso(rs.getObject("fecha_creacion"))
        );
    }
}
