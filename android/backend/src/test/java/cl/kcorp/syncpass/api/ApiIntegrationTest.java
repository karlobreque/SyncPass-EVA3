package cl.kcorp.syncpass.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

/**
 * Prueba de integración sobre el perfil local (H2 + datos ficticios).
 * Valida el contrato que consume la web y la idempotencia que necesita Android.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTest {

    private final HttpClient http = HttpClient.newHttpClient();

    @Autowired
    private Environment environment;

    @Autowired
    private ObjectMapper json;

    private String base;

    @BeforeEach
    void prepararBase() {
        base = "http://localhost:" + environment.getProperty("local.server.port") + "/api";
    }

    @Test
    void catalogoYEventosRespondenConEnvelopeData() throws Exception {
        HttpResponse<String> roles = get("/supabase/roles");
        assertEquals(200, roles.statusCode());
        JsonNode dataRoles = json.readTree(roles.body()).get("data");
        assertEquals(4, dataRoles.size());
        assertEquals("Administrador", dataRoles.get(0).get("nombre").asText());

        HttpResponse<String> eventos = get("/supabase/eventos");
        assertEquals(200, eventos.statusCode());
        JsonNode dataEventos = json.readTree(eventos.body()).get("data");
        assertTrue(dataEventos.size() >= 1);
        JsonNode primerEvento = dataEventos.get(0);
        assertTrue(primerEvento.has("proyecto"));
        assertTrue(primerEvento.get("proyecto").has("titulo"));
        assertTrue(primerEvento.has("fecha_inicio"));
    }

    @Test
    void asistenciaYEncuestaSonIdempotentesYElLoteReportaDuplicados() throws Exception {
        String asistencia = """
            {
              "id_inscripcion": 1,
              "latitud": -33.4489,
              "longitud": -70.6693,
              "identificador_operacion": "test-asistencia-1",
              "registrado_por": "voluntario@kcorp.cl"
            }
            """;

        HttpResponse<String> primera = post("/supabase/asistencias", asistencia);
        assertEquals(201, primera.statusCode());
        int idAsistencia = json.readTree(primera.body()).get("data").get("id_asistencia").asInt();

        HttpResponse<String> segunda = post("/supabase/asistencias", asistencia);
        assertEquals(200, segunda.statusCode());
        assertEquals(
            idAsistencia,
            json.readTree(segunda.body()).get("data").get("id_asistencia").asInt()
        );

        HttpResponse<String> asistencias = get("/supabase/asistencias/evento/1");
        assertEquals(1, json.readTree(asistencias.body()).get("data").size());

        String encuesta = """
            {"id_inscripcion": 1, "calificacion": 5, "utilidad": "MUY_UTIL", "comentarios": "Buen taller"}
            """;
        assertEquals(200, post("/supabase/encuestas", encuesta).statusCode());
        String encuestaEditada = """
            {"id_inscripcion": 1, "calificacion": 4, "utilidad": "UTIL", "comentarios": "Buen taller"}
            """;
        HttpResponse<String> actualizada = post("/supabase/encuestas", encuestaEditada);
        assertEquals(4, json.readTree(actualizada.body()).get("data").get("calificacion").asInt());

        String lote = """
            {
              "acciones": [
                {
                  "tipo": "ASISTENCIA",
                  "clave": "ASISTENCIA:1",
                  "asistencia": {
                    "id_inscripcion": 1,
                    "identificador_operacion": "test-asistencia-1"
                  }
                },
                {"tipo": "DESCONOCIDO", "clave": "OTRO:1"}
              ]
            }
            """;
        HttpResponse<String> respuesta = post("/supabase/sync/lote", lote);
        assertEquals(200, respuesta.statusCode());
        JsonNode resultados = json.readTree(respuesta.body()).get("data");
        assertEquals("DUPLICADO", resultados.get(0).get("estado").asText());
        assertEquals("ERROR", resultados.get(1).get("estado").asText());
        assertEquals(1, json.readTree(get("/supabase/encuestas/evento/1").body()).get("data").size());
    }

    @Test
    void responde404ConMensajeY400EnFechasInvalidas() throws Exception {
        HttpResponse<String> usuario = get("/supabase/usuarios/correo/nadie@example.com");
        assertEquals(404, usuario.statusCode());
        assertTrue(json.readTree(usuario.body()).get("message").asText().contains("nadie@example.com"));

        String proyectoInvalido = """
            {"titulo": "Proyecto inválido", "fecha_inicio": "2026-12-31", "fecha_termino": "2026-01-01"}
            """;
        HttpResponse<String> respuesta = post("/supabase/proyectos?idCoordinador=2", proyectoInvalido);
        assertEquals(400, respuesta.statusCode());
        assertFalse(json.readTree(respuesta.body()).get("message").asText().isBlank());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return enviar("GET", path, null);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return enviar("POST", path, body);
    }

    private HttpResponse<String> enviar(String metodo, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
            .header("Content-Type", "application/json");
        if (body == null) {
            builder.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(metodo, HttpRequest.BodyPublishers.ofString(body));
        }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
