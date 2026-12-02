package cl.kcorp.syncpass.api.repository;

import cl.kcorp.syncpass.api.common.JdbcSupport;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EventoRepository {

    private static final String SELECT = """
        SELECT e.id_evento, e.id_proyecto, p.titulo AS proyecto_titulo,
               e.nombre, e.descripcion, e.fecha_inicio, e.fecha_termino,
               e.cupos_maximos, e.recinto, e.direccion, e.region, e.comuna,
               e.latitud, e.longitud, e.radio_validacion_metros, e.estado,
               e.creado_por, e.creado_en
        FROM evento e
        JOIN proyecto p ON p.id_proyecto = e.id_proyecto
        """;

    private final JdbcTemplate jdbc;

    public EventoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Modelos.Evento> findAll() {
        return jdbc.query(SELECT + " ORDER BY e.fecha_inicio ASC", this::map);
    }

    public List<Modelos.Evento> findByProyecto(int idProyecto) {
        return jdbc.query(
            SELECT + " WHERE e.id_proyecto = ? ORDER BY e.fecha_inicio ASC",
            this::map,
            idProyecto
        );
    }

    public List<Modelos.Evento> findByVoluntario(int idUsuario) {
        return jdbc.query(
            SELECT + """
                 WHERE e.id_evento IN (
                     SELECT er.id_evento FROM evento_responsable er
                     WHERE er.id_usuario = ? AND er.rol = 'VOLUNTARIO'
                 )
                 ORDER BY e.fecha_inicio ASC
                """,
            this::map,
            idUsuario
        );
    }

    public Optional<Modelos.Evento> findById(int id) {
        return jdbc.query(SELECT + " WHERE e.id_evento = ?", this::map, id)
            .stream()
            .findFirst();
    }

    public boolean existe(int id) {
        Integer total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM evento WHERE id_evento = ?",
            Integer.class,
            id
        );
        return total != null && total > 0;
    }

    public int crear(Peticiones.EventoRequest r) {
        int id = JdbcSupport.insert(
            jdbc,
            """
            INSERT INTO evento (
                id_proyecto, nombre, descripcion, fecha_inicio, fecha_termino,
                cupos_maximos, recinto, direccion, region, comuna, latitud, longitud,
                radio_validacion_metros, estado, creado_por, creado_en
            ) VALUES (?, ?, ?, CAST(? AS TIMESTAMP), CAST(? AS TIMESTAMP), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS TIMESTAMP))
            """,
            r.idProyecto(),
            r.nombre(),
            r.descripcion(),
            r.fechaInicio(),
            r.fechaTermino(),
            r.cuposMaximos() == null ? 25 : r.cuposMaximos(),
            r.recinto(),
            r.direccion(),
            r.region(),
            r.comuna(),
            r.latitud(),
            r.longitud(),
            r.radioValidacionMetros() == null ? 100 : r.radioValidacionMetros(),
            r.estado() == null || r.estado().isBlank() ? "PROGRAMADO" : r.estado(),
            r.creadoPor(),
            java.time.LocalDateTime.now()
        );
        reemplazarResponsables(id, r.docentesIds(), r.voluntariosIds(), r.creadoPor());
        return id;
    }

    public void actualizar(int id, Peticiones.EventoRequest r) {
        jdbc.update(
            """
            UPDATE evento SET
                id_proyecto = COALESCE(?, id_proyecto),
                nombre = COALESCE(?, nombre),
                descripcion = COALESCE(?, descripcion),
                fecha_inicio = COALESCE(CAST(? AS TIMESTAMP), fecha_inicio),
                fecha_termino = COALESCE(CAST(? AS TIMESTAMP), fecha_termino),
                cupos_maximos = COALESCE(?, cupos_maximos),
                recinto = COALESCE(?, recinto),
                direccion = COALESCE(?, direccion),
                region = COALESCE(?, region),
                comuna = COALESCE(?, comuna),
                latitud = COALESCE(?, latitud),
                longitud = COALESCE(?, longitud),
                radio_validacion_metros = COALESCE(?, radio_validacion_metros),
                estado = COALESCE(?, estado)
            WHERE id_evento = ?
            """,
            r.idProyecto(),
            r.nombre(),
            r.descripcion(),
            r.fechaInicio(),
            r.fechaTermino(),
            r.cuposMaximos(),
            r.recinto(),
            r.direccion(),
            r.region(),
            r.comuna(),
            r.latitud(),
            r.longitud(),
            r.radioValidacionMetros(),
            r.estado(),
            id
        );
        if (r.docentesIds() != null || r.voluntariosIds() != null) {
            reemplazarResponsables(id, r.docentesIds(), r.voluntariosIds(), r.creadoPor());
        }
    }

    public void eliminar(int id) {
        jdbc.update("DELETE FROM evento WHERE id_evento = ?", id);
    }

    public List<Modelos.Responsable> responsables(int idEvento) {
        return jdbc.query(
            """
            SELECT u.id_usuario, u.nombre_mostrar, u.correo, er.rol
            FROM evento_responsable er
            JOIN usuario u ON u.id_usuario = er.id_usuario
            WHERE er.id_evento = ?
            ORDER BY er.rol, u.nombre_mostrar
            """,
            (rs, i) -> new Modelos.Responsable(
                rs.getInt("id_usuario"),
                rs.getString("nombre_mostrar"),
                rs.getString("correo"),
                rs.getString("rol")
            ),
            idEvento
        );
    }

    private void reemplazarResponsables(
        int idEvento,
        List<Integer> docentes,
        List<Integer> voluntarios,
        String actor
    ) {
        jdbc.update("DELETE FROM evento_responsable WHERE id_evento = ?", idEvento);
        Map<Integer, String> asignaciones = new LinkedHashMap<>();
        for (Integer id : JdbcSupport.lista(docentes)) {
            if (id != null) {
                asignaciones.put(id, "DOCENTE");
            }
        }
        for (Integer id : JdbcSupport.lista(voluntarios)) {
            if (id != null) {
                asignaciones.putIfAbsent(id, "VOLUNTARIO");
            }
        }
        for (Map.Entry<Integer, String> asignacion : asignaciones.entrySet()) {
            jdbc.update(
                """
                INSERT INTO evento_responsable (id_evento, id_usuario, rol, asignado_en, asignado_por)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)
                """,
                idEvento,
                asignacion.getKey(),
                asignacion.getValue(),
                actor
            );
        }
    }

    private Modelos.Evento map(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        return new Modelos.Evento(
            rs.getInt("id_evento"),
            rs.getInt("id_proyecto"),
            new Modelos.ProyectoRef(rs.getInt("id_proyecto"), rs.getString("proyecto_titulo")),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            JdbcSupport.iso(rs.getObject("fecha_inicio")),
            JdbcSupport.iso(rs.getObject("fecha_termino")),
            rs.getInt("cupos_maximos"),
            rs.getString("recinto"),
            rs.getString("direccion"),
            rs.getString("region"),
            rs.getString("comuna"),
            valorDouble(rs.getObject("latitud")),
            valorDouble(rs.getObject("longitud")),
            rs.getInt("radio_validacion_metros"),
            rs.getString("estado"),
            responsables(rs.getInt("id_evento")),
            rs.getString("creado_por"),
            JdbcSupport.iso(rs.getObject("creado_en"))
        );
    }

    private static Double valorDouble(Object valor) {
        return valor == null ? null : ((Number) valor).doubleValue();
    }
}
