package cl.kcorp.syncpass.api.repository;

import cl.kcorp.syncpass.api.common.JdbcSupport;
import cl.kcorp.syncpass.api.dominio.Modelos;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AsistenciaRepository {

    private static final String SELECT = """
        SELECT a.id_asistencia, a.id_inscripcion, a.fecha_marcacion, a.latitud,
               a.longitud, a.estado_validacion, a.estado_sincronizacion,
               a.identificador_operacion, a.registrado_por
        FROM asistencia a
        """;

    private final JdbcTemplate jdbc;

    public AsistenciaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Modelos.Asistencia> findByIdentificador(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return Optional.empty();
        }
        return jdbc.query(
            SELECT + " WHERE a.identificador_operacion = ?",
            this::map,
            identificador
        ).stream().findFirst();
    }

    public Optional<Modelos.Asistencia> findByInscripcion(int idInscripcion) {
        return jdbc.query(
            SELECT + " WHERE a.id_inscripcion = ?",
            this::map,
            idInscripcion
        ).stream().findFirst();
    }

    public List<Modelos.Asistencia> findByEvento(int idEvento) {
        return jdbc.query(
            SELECT + """
                 JOIN inscripcion i ON i.id_inscripcion = a.id_inscripcion
                 WHERE i.id_evento = ?
                 ORDER BY a.fecha_marcacion
                """,
            this::map,
            idEvento
        );
    }

    public int crear(
        int idInscripcion,
        String fechaMarcacion,
        Double latitud,
        Double longitud,
        String estadoValidacion,
        String estadoSincronizacion,
        String identificador,
        String registradoPor
    ) {
        return JdbcSupport.insert(
            jdbc,
            """
            INSERT INTO asistencia (
                id_inscripcion, fecha_marcacion, latitud, longitud, estado_validacion,
                estado_sincronizacion, identificador_operacion, registrado_por
            ) VALUES (?, CAST(? AS TIMESTAMP), ?, ?, ?, ?, ?, ?)
            """,
            idInscripcion,
            fechaMarcacion,
            latitud,
            longitud,
            estadoValidacion,
            estadoSincronizacion,
            identificador,
            registradoPor
        );
    }

    private Modelos.Asistencia map(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        Object latitud = rs.getObject("latitud");
        Object longitud = rs.getObject("longitud");
        return new Modelos.Asistencia(
            rs.getInt("id_asistencia"),
            rs.getInt("id_inscripcion"),
            JdbcSupport.iso(rs.getObject("fecha_marcacion")),
            latitud == null ? null : ((Number) latitud).doubleValue(),
            longitud == null ? null : ((Number) longitud).doubleValue(),
            rs.getString("estado_validacion"),
            rs.getString("estado_sincronizacion"),
            rs.getString("identificador_operacion"),
            rs.getString("registrado_por")
        );
    }
}
