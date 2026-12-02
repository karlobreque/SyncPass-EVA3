package cl.kcorp.syncpass.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cl.kcorp.syncpass.api.config.CognitoAuthFilter;
import cl.kcorp.syncpass.api.config.RolesFilter;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RolesFilterTest {

    private final RolesFilter filtro = new RolesFilter(true);

    @Test
    void administradorPuedeGestionarUsuarios() throws Exception {
        assertEquals(200, ejecutar("DELETE", "/api/supabase/usuarios/3", List.of("Administrador")));
    }

    @Test
    void voluntarioNoPuedeBorrarUsuarios() throws Exception {
        assertEquals(403, ejecutar("DELETE", "/api/supabase/usuarios/3", List.of("Voluntario")));
    }

    @Test
    void docentePuedeCrearEventosPeroNoGestionarUsuarios() throws Exception {
        assertEquals(200, ejecutar("POST", "/api/supabase/eventos", List.of("Docente")));
        assertEquals(403, ejecutar("POST", "/api/supabase/usuarios", List.of("Docente")));
    }

    @Test
    void voluntarioPuedeRegistrarAsistenciaYBeneficiarioNo() throws Exception {
        assertEquals(200, ejecutar("POST", "/api/supabase/asistencias", List.of("Voluntario")));
        assertEquals(403, ejecutar("POST", "/api/supabase/asistencias", List.of("Beneficiario")));
    }

    @Test
    void beneficiarioPuedeResponderEncuesta() throws Exception {
        assertEquals(200, ejecutar("POST", "/api/supabase/encuestas", List.of("Beneficiario")));
    }

    @Test
    void loginYPermisosDeLecturaQuedanAbiertosParaCualquierAutenticado() throws Exception {
        assertEquals(200, ejecutar("POST", "/api/supabase/usuarios/me", List.of("Beneficiario")));
        assertEquals(200, ejecutar("GET", "/api/supabase/eventos", List.of("Beneficiario")));
    }

    @Test
    void sinGruposConocidosSeRechazaLaEscritura() throws Exception {
        assertEquals(403, ejecutar("POST", "/api/supabase/proyectos", List.of("Invitado")));
    }

    private int ejecutar(String metodo, String uri, List<String> grupos) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(metodo, uri);
        request.setContextPath("/api");
        request.setRequestURI(uri);
        request.setAttribute(CognitoAuthFilter.ATTR_GROUPS, grupos);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filtro.doFilter(request, response, new MockFilterChain());
        return response.getStatus() == 0 ? 200 : response.getStatus();
    }
}
