package cl.kcorp.syncpass.api.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Autorización por rol después de validar el JWT de Cognito.
 *
 * Reglas:
 *  - Administrador: acceso total.
 *  - Docente: lectura y escritura de proyectos/eventos y lectura de todo.
 *  - Voluntario: lectura y registro de asistencias.
 *  - Beneficiario: inscripciones, encuestas y lectura de eventos.
 *
 * Si Cognito está deshabilitado (perfil local) no se aplican restricciones,
 * porque el objetivo de ese perfil es probar el contrato y la base H2.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class RolesFilter extends OncePerRequestFilter {

    private final boolean habilitado;

    public RolesFilter(@Value("${syncpass.cognito.enabled:false}") boolean habilitado) {
        this.habilitado = habilitado;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws ServletException, IOException {
        if (!habilitado || "OPTIONS".equalsIgnoreCase(request.getMethod()) || esPublica(request)) {
            chain.doFilter(request, response);
            return;
        }

        List<String> grupos = grupos(request);
        if (grupos.contains("Administrador") || permitido(request, grupos)) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
            """
            {"message":"No tienes permisos para esta operación.","status":403}
            """
        );
    }

    private boolean esPublica(HttpServletRequest request) {
        String path = ruta(request);
        return path.startsWith("/actuator/")
            || path.startsWith("/api/v1/public/")
            || path.equals("/error");
    }

    private boolean permitido(HttpServletRequest request, List<String> grupos) {
        String path = ruta(request);
        String metodo = request.getMethod().toUpperCase(Locale.ROOT);
        boolean lectura = "GET".equals(metodo);

        if (path.startsWith("/supabase/usuarios/me") || path.startsWith("/supabase/usuarios/correo/")) {
            return true;
        }
        if (path.startsWith("/supabase/usuarios") || path.startsWith("/supabase/roles")) {
            return false; // solo Administrador
        }
        if (path.startsWith("/supabase/proyectos") || path.startsWith("/supabase/eventos")) {
            return lectura || grupos.contains("Docente");
        }
        if (path.startsWith("/supabase/inscripciones")) {
            return lectura || grupos.contains("Beneficiario");
        }
        if (path.startsWith("/supabase/asistencias")) {
            return lectura || grupos.contains("Voluntario") || grupos.contains("Docente");
        }
        if (path.startsWith("/supabase/encuestas")) {
            return lectura || grupos.contains("Beneficiario");
        }
        if (path.startsWith("/supabase/sync/asistencias")) {
            return grupos.contains("Voluntario") || grupos.contains("Docente");
        }
        if (path.startsWith("/supabase/sync/encuestas")) {
            return grupos.contains("Beneficiario");
        }
        if (path.startsWith("/supabase/sync")) {
            return true; // lote mixto: cada acción se valida por su tipo
        }
        return false;
    }

    private String ruta(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contexto = request.getContextPath();
        if (!contexto.isEmpty() && path.startsWith(contexto)) {
            return path.substring(contexto.length());
        }
        return path;
    }

    @SuppressWarnings("unchecked")
    private List<String> grupos(HttpServletRequest request) {
        Object valor = request.getAttribute(CognitoAuthFilter.ATTR_GROUPS);
        if (!(valor instanceof List<?> lista)) {
            return List.of();
        }
        return lista.stream()
            .map(g -> normalizar(String.valueOf(g)))
            .filter(g -> !g.isBlank())
            .toList();
    }

    private String normalizar(String grupo) {
        String g = grupo.toLowerCase(Locale.ROOT);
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
        return "";
    }
}
