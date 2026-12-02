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
public class ProyectoRepository {

    private static final String SELECT = """
        SELECT p.id_proyecto, p.id_coordinador, p.id_unidad, p.id_area, p.titulo,
               p.descripcion, p.fecha_inicio, p.fecha_termino, p.estado,
               p.creado_por, p.creado_en,
               u.id_usuario AS coord_id, u.id_rol AS coord_rol, r.nombre AS coord_rol_nombre,
               u.nombre_usuario AS coord_nombre_usuario, u.nombre_mostrar AS coord_nombre,
               u.correo AS coord_correo, u.estado AS coord_estado, u.fecha_creacion AS coord_fecha,
               v.nombre AS unidad_nombre, v.direccion_referencial AS unidad_direccion,
               v.latitud AS unidad_lat, v.longitud AS unidad_lng,
               a.nombre AS area_nombre, a.descripcion AS area_desc
        FROM proyecto p
        JOIN usuario u ON u.id_usuario = p.id_coordinador
        JOIN rol r ON r.id_rol = u.id_rol
        LEFT JOIN unidad_vecinal v ON v.id_unidad = p.id_unidad
        LEFT JOIN area_tematica a ON a.id_area = p.id_area
        """;

    private final JdbcTemplate jdbc;

    public ProyectoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Modelos.Proyecto> findAll(Integer idCoordinador) {
        if (idCoordinador == null) {
            return jdbc.query(SELECT + " ORDER BY p.fecha_inicio DESC", this::map);
        }
        return jdbc.query(
            SELECT + " WHERE p.id_coordinador = ? ORDER BY p.fecha_inicio DESC",
            this::map,
            idCoordinador
        );
    }

    public Optional<Modelos.Proyecto> findById(int id) {
        return jdbc.query(SELECT + " WHERE p.id_proyecto = ?", this::map, id)
            .stream()
            .findFirst();
    }

    public boolean existe(int id) {
        Integer total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM proyecto WHERE id_proyecto = ?",
            Integer.class,
            id
        );
        return total != null && total > 0;
    }

    public int crear(Peticiones.ProyectoRequest r, int idCoordinador) {
        int id = JdbcSupport.insert(
            jdbc,
            """
            INSERT INTO proyecto (
                id_coordinador, id_unidad, id_area, titulo, descripcion,
                fecha_inicio, fecha_termino, estado, creado_por, creado_en
            ) VALUES (?, ?, ?, ?, ?, CAST(? AS DATE), CAST(? AS DATE), ?, ?, CAST(? AS TIMESTAMP))
            """,
            idCoordinador,
            r.idUnidad() == null ? 1 : r.idUnidad(),
            r.idArea() == null ? 1 : r.idArea(),
            r.titulo(),
            r.descripcion(),
            r.fechaInicio(),
            r.fechaTermino(),
            r.estado() == null || r.estado().isBlank() ? "ACTIVO" : r.estado(),
            r.creadoPor(),
            java.time.LocalDateTime.now()
        );
        reemplazarResponsables(id, r.docentesIds(), r.voluntariosIds(), r.creadoPor());
        return id;
    }

    public void actualizar(int id, Peticiones.ProyectoRequest r) {
        jdbc.update(
            """
            UPDATE proyecto SET
                id_unidad = COALESCE(?, id_unidad),
                id_area = COALESCE(?, id_area),
                titulo = COALESCE(?, titulo),
                descripcion = COALESCE(?, descripcion),
                fecha_inicio = COALESCE(CAST(? AS DATE), fecha_inicio),
                fecha_termino = COALESCE(CAST(? AS DATE), fecha_termino),
                estado = COALESCE(?, estado)
            WHERE id_proyecto = ?
            """,
            r.idUnidad(),
            r.idArea(),
            r.titulo(),
            r.descripcion(),
            r.fechaInicio(),
            r.fechaTermino(),
            r.estado(),
            id
        );
        if (r.docentesIds() != null || r.voluntariosIds() != null) {
            reemplazarResponsables(id, r.docentesIds(), r.voluntariosIds(), r.creadoPor());
        }
    }

    public void eliminar(int id) {
        jdbc.update("DELETE FROM proyecto WHERE id_proyecto = ?", id);
    }

    public List<Modelos.Responsable> responsables(int idProyecto) {
        return jdbc.query(
            """
            SELECT u.id_usuario, u.nombre_mostrar, u.correo, pr.rol
            FROM proyecto_responsable pr
            JOIN usuario u ON u.id_usuario = pr.id_usuario
            WHERE pr.id_proyecto = ?
            ORDER BY pr.rol, u.nombre_mostrar
            """,
            (rs, i) -> new Modelos.Responsable(
                rs.getInt("id_usuario"),
                rs.getString("nombre_mostrar"),
                rs.getString("correo"),
                rs.getString("rol")
            ),
            idProyecto
        );
    }

    private void reemplazarResponsables(
        int idProyecto,
        List<Integer> docentes,
        List<Integer> voluntarios,
        String actor
    ) {
        jdbc.update("DELETE FROM proyecto_responsable WHERE id_proyecto = ?", idProyecto);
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
                INSERT INTO proyecto_responsable (id_proyecto, id_usuario, rol, asignado_en, asignado_por)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)
                """,
                idProyecto,
                asignacion.getKey(),
                asignacion.getValue(),
                actor
            );
        }
    }

    private Modelos.Proyecto map(java.sql.ResultSet rs, int fila) throws java.sql.SQLException {
        List<Modelos.Responsable> responsables = responsables(rs.getInt("id_proyecto"));
        Modelos.UsuarioItem coordinador = new Modelos.UsuarioItem(
            rs.getInt("coord_id"),
            rs.getInt("coord_rol"),
            rs.getString("coord_rol_nombre"),
            rs.getString("coord_nombre_usuario"),
            rs.getString("coord_nombre"),
            rs.getString("coord_correo"),
            rs.getString("coord_estado"),
            JdbcSupport.iso(rs.getObject("coord_fecha"))
        );
        Modelos.UnidadVecinal unidad = new Modelos.UnidadVecinal(
            rs.getInt("id_unidad"),
            rs.getString("unidad_nombre"),
            rs.getString("unidad_direccion"),
            valorDouble(rs.getObject("unidad_lat")),
            valorDouble(rs.getObject("unidad_lng"))
        );
        Modelos.AreaTematica area = new Modelos.AreaTematica(
            rs.getInt("id_area"),
            rs.getString("area_nombre"),
            rs.getString("area_desc")
        );
        return new Modelos.Proyecto(
            rs.getInt("id_proyecto"),
            rs.getInt("id_coordinador"),
            coordinador,
            rs.getInt("id_unidad"),
            unidad,
            rs.getInt("id_area"),
            area,
            rs.getString("titulo"),
            rs.getString("descripcion"),
            JdbcSupport.iso(rs.getObject("fecha_inicio")),
            JdbcSupport.iso(rs.getObject("fecha_termino")),
            rs.getString("estado"),
            responsables.stream().filter(r -> "DOCENTE".equals(r.rol())).toList(),
            responsables.stream().filter(r -> "VOLUNTARIO".equals(r.rol())).toList(),
            rs.getString("creado_por"),
            JdbcSupport.iso(rs.getObject("creado_en"))
        );
    }

    private static Double valorDouble(Object valor) {
        return valor == null ? null : ((Number) valor).doubleValue();
    }
}
