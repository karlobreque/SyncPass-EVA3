package cl.kcorp.syncpass.api.repository;

import cl.kcorp.syncpass.api.common.JdbcSupport;
import cl.kcorp.syncpass.api.dominio.Modelos;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InscripcionRepository {

    private static final String SELECT = """
        SELECT i.id_inscripcion, i.id_usuario, i.id_evento, i.estado, i.fecha_inscripcion,
               u.id_rol, r.nombre AS rol_nombre, u.nombre_usuario, u.nombre_mostrar,
               u.correo, u.estado AS usuario_estado, u.fecha_creacion,
               e.nombre AS evento_nombre
        FROM inscripcion i
        JOIN usuario u ON u.id_usuario = i.id_usuario
        JOIN rol r ON r.id_rol = u.id_rol
        JOIN evento e ON e.id_evento = i.id_evento
        """;

    private final JdbcTemplate jdbc;
    private final AsistenciaRepository asistencias;
    private final EncuestaRepository encuestas;

    public InscripcionRepository(
        JdbcTemplate jdbc,
        AsistenciaRepository asistencias,
        EncuestaRepository encuestas
    ) {
        this.jdbc = jdbc;
        this.asistencias = asistencias;
        this.encuestas = encuestas;
    }

    public List<Modelos.Inscripcion> findByUsuario(int idUsuario) {
        return jdbc.query(
            SELECT + " WHERE i.id_usuario = ? ORDER BY i.fecha_inscripcion DESC",
            this::map,
            idUsuario
        );
    }

    public List<Modelos.Inscripcion> findByEvento(int idEvento) {
        return jdbc.query(
            SELECT + " WHERE i.id_evento = ? ORDER BY u.nombre_mostrar",
            this::map,
            idEvento
        );
    }

    public Optional<Modelos.Inscripcion> findById(int id) {
        return jdbc.query(SELECT + " WHERE i.id_inscripcion = ?", this::map, id)
            .stream()
            .findFirst();
    }

    public Optional<Modelos.Inscripcion> findByUsuarioEvento(int idUsuario, int idEvento) {
        return jdbc.query(
            SELECT + " WHERE i.id_usuario = ? AND i.id_evento = ?",
            this::map,
            idUsuario,
            idEvento
        ).stream().findFirst();
    }

    public boolean existe(int idInscripcion) {
        Integer total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM inscripcion WHERE id_inscripcion = ?",
            Integer.class,
            idInscripcion
        );
        return total != null && total > 0;
    }

    public int inscribir(int idUsuario, int idEvento) {
        Optional<Modelos.Inscripcion> existente = findByUsuarioEvento(idUsuario, idEvento);
        if (existente.isPresent()) {
            jdbc.update(
                "UPDATE inscripcion SET estado = 'INSCRITO' WHERE id_inscripcion = ?",
                existente.get().idInscripcion()
            );
            return existente.get().idInscripcion();
        }
        try {
            return JdbcSupport.insert(
                jdbc,
                """
                INSERT INTO inscripcion (id_usuario, id_evento, estado)
                VALUES (?, ?, 'INSCRITO')
                """,
                idUsuario,
                idEvento
            );
        } catch (DataIntegrityViolationException ex) {
            // Carrera con otra petición: el UNIQUE (id_usuario, id_evento) ganó.
            return findByUsuarioEvento(idUsuario, idEvento)
                .map(Modelos.Inscripcion::idInscripcion)
                .orElseThrow(() -> ex);
        }
    }

    public boolean desinscribir(int idUsuario, int idEvento) {
        int filas = jdbc.update(
            """
            UPDATE inscripcion SET estado = 'CANCELADO'
            WHERE id_usuario = ? AND id_evento = ?
            """,
            idUsuario,
            idEvento
        );
        return filas > 0;
    }

    private Modelos.Inscripcion map(ResultSet rs, int fila) throws SQLException {
        int idInscripcion = rs.getInt("id_inscripcion");
        int idUsuario = rs.getInt("id_usuario");
        int idEvento = rs.getInt("id_evento");
        Modelos.UsuarioItem usuario = new Modelos.UsuarioItem(
            idUsuario,
            rs.getInt("id_rol"),
            rs.getString("rol_nombre"),
            rs.getString("nombre_usuario"),
            rs.getString("nombre_mostrar"),
            rs.getString("correo"),
            rs.getString("usuario_estado"),
            JdbcSupport.iso(rs.getObject("fecha_creacion"))
        );
        return new Modelos.Inscripcion(
            idInscripcion,
            idUsuario,
            usuario,
            idEvento,
            new Modelos.EventoRef(idEvento, rs.getString("evento_nombre")),
            rs.getString("estado"),
            JdbcSupport.iso(rs.getObject("fecha_inscripcion")),
            asistencias.findByInscripcion(idInscripcion).orElse(null),
            encuestas.findByInscripcion(idInscripcion).orElse(null)
        );
    }
}
