package cl.kcorp.syncpass.api.repository;

import cl.kcorp.syncpass.api.common.JdbcSupport;
import cl.kcorp.syncpass.api.dominio.Modelos;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EncuestaRepository {

    private static final String SELECT = """
        SELECT e.id_encuesta, e.id_inscripcion, e.calificacion, e.utilidad,
               e.comentarios, e.fecha_respuesta, e.estado_sincronizacion,
               e.identificador_operacion
        FROM encuesta e
        """;

    private final JdbcTemplate jdbc;

    public EncuestaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Modelos.Encuesta> findByInscripcion(int idInscripcion) {
        return jdbc.query(
            SELECT + " WHERE e.id_inscripcion = ?",
            this::map,
            idInscripcion
        ).stream().findFirst();
    }

    public List<Modelos.Encuesta> findByEvento(int idEvento) {
        return jdbc.query(
            SELECT + """
                 JOIN inscripcion i ON i.id_inscripcion = e.id_inscripcion
                 WHERE i.id_evento = ?
                 ORDER BY e.fecha_respuesta
                """,
            this::map,
            idEvento
        );
    }

    /** Inserta o actualiza la encuesta de una inscripción (una por inscripción). */
    public int guardar(
        int idInscripcion,
        int calificacion,
        String utilidad,
        String comentarios,
        String identificador
    ) {
        Optional<Modelos.Encuesta> existente = findByInscripcion(idInscripcion);
        if (existente.isPresent()) {
            jdbc.update(
                """
                UPDATE encuesta SET
                    calificacion = ?,
                    utilidad = ?,
                    comentarios = ?,
                    estado_sincronizacion = 'SINCRONIZADO',
                    identificador_operacion = COALESCE(?, identificador_operacion)
                WHERE id_inscripcion = ?
                """,
                calificacion,
                utilidad,
                comentarios,
                identificador,
                idInscripcion
            );
            return existente.get().idEncuesta();
        }
        return JdbcSupport.insert(
            jdbc,
            """
            INSERT INTO encuesta (
                id_inscripcion, calificacion, utilidad, comentarios,
                estado_sincronizacion, identificador_operacion
            ) VALUES (?, ?, ?, ?, 'SINCRONIZADO', ?)
            """,
            idInscripcion,
            calificacion,
            utilidad,
            comentarios,
            identificador
        );
    }

    private Modelos.Encuesta map(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        return new Modelos.Encuesta(
            rs.getInt("id_encuesta"),
            rs.getInt("id_inscripcion"),
            rs.getInt("calificacion"),
            rs.getString("utilidad"),
            rs.getString("comentarios"),
            JdbcSupport.iso(rs.getObject("fecha_respuesta")),
            rs.getString("estado_sincronizacion"),
            rs.getString("identificador_operacion")
        );
    }
}
