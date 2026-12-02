package cl.kcorp.syncpass.api.common;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

/** Utilidades JDBC compartidas por los repositorios. */
public final class JdbcSupport {

    private JdbcSupport() {
    }

    public static int insert(JdbcTemplate jdbc, String sql, Object... args) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, keyHolder);

        // H2 puede devolver también columnas con DEFAULT (p. ej. fecha_respuesta),
        // por eso se busca explícitamente la clave cuyo nombre empieza con id_.
        for (Map<String, Object> claves : keyHolder.getKeyList()) {
            for (Map.Entry<String, Object> entrada : claves.entrySet()) {
                if (entrada.getKey().toLowerCase().startsWith("id_")
                    && entrada.getValue() instanceof Number numero) {
                    return numero.intValue();
                }
            }
        }
        for (Map<String, Object> claves : keyHolder.getKeyList()) {
            for (Object valor : claves.values()) {
                if (valor instanceof Number numero) {
                    return numero.intValue();
                }
            }
        }
        throw new IllegalStateException("La base de datos no devolvió la clave generada.");
    }

    /** Normaliza fechas/horas de JDBC a ISO 8601 legible por la app y la web. */
    public static String iso(Object value) {
        if (value == null) {
            return null;
        }
        String texto = value.toString().replace(' ', 'T');
        if (texto.endsWith(".0")) {
            texto = texto.substring(0, texto.length() - 2);
        }
        return texto;
    }

    public static String primerNoNulo(String... valores) {
        for (String valor : valores) {
            if (valor != null && !valor.isBlank()) {
                return valor;
            }
        }
        return null;
    }

    public static List<Integer> lista(List<Integer> valores) {
        return valores == null ? List.of() : valores;
    }
}
