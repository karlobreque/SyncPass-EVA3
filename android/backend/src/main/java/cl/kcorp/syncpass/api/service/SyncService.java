package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.web.Peticiones;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Procesa un lote de acciones pendientes de Android (asistencias y encuestas).
 * Cada acción es independiente: un error no aborta el resto del lote.
 */
@Service
public class SyncService {

    private final AsistenciaService asistencias;
    private final EncuestaService encuestas;
    private final int maxAcciones;

    public SyncService(
        AsistenciaService asistencias,
        EncuestaService encuestas,
        @Value("${syncpass.sync.max-acciones:200}") int maxAcciones
    ) {
        this.asistencias = asistencias;
        this.encuestas = encuestas;
        this.maxAcciones = maxAcciones;
    }

    public List<Peticiones.ResultadoSync> procesar(Peticiones.LoteSyncRequest lote) {
        if (lote == null || lote.acciones() == null || lote.acciones().isEmpty()) {
            throw ApiException.solicitudInvalida("El lote no contiene acciones.");
        }
        if (lote.acciones().size() > maxAcciones) {
            throw ApiException.solicitudInvalida(
                "El lote supera el máximo de " + maxAcciones + " acciones."
            );
        }

        List<Peticiones.ResultadoSync> resultados = new ArrayList<>();
        for (Peticiones.AccionSync accion : lote.acciones()) {
            resultados.add(procesarUna(accion));
        }
        return resultados;
    }

    private Peticiones.ResultadoSync procesarUna(Peticiones.AccionSync accion) {
        if (accion == null || accion.tipo() == null) {
            return new Peticiones.ResultadoSync(
                accion == null ? null : accion.clave(),
                "ERROR",
                "La acción no indica su tipo.",
                null
            );
        }
        try {
            return switch (accion.tipo().toUpperCase(Locale.ROOT)) {
                case "ASISTENCIA" -> {
                    if (accion.asistencia() == null) {
                        yield error(accion, "La acción ASISTENCIA no trae el objeto asistencia.");
                    }
                    AsistenciaService.Resultado r = asistencias.registrar(accion.asistencia());
                    yield new Peticiones.ResultadoSync(
                        accion.clave(),
                        r.creada() ? "APLICADO" : "DUPLICADO",
                        r.creada() ? "Asistencia registrada." : "La asistencia ya estaba registrada.",
                        r.asistencia().idAsistencia()
                    );
                }
                case "ENCUESTA" -> {
                    if (accion.encuesta() == null) {
                        yield error(accion, "La acción ENCUESTA no trae el objeto encuesta.");
                    }
                    var encuesta = encuestas.guardar(accion.encuesta());
                    yield new Peticiones.ResultadoSync(
                        accion.clave(),
                        "APLICADO",
                        "Encuesta sincronizada.",
                        encuesta.idEncuesta()
                    );
                }
                default -> error(accion, "Tipo de acción desconocido: " + accion.tipo());
            };
        } catch (ApiException ex) {
            return error(accion, ex.getMessage());
        } catch (Exception ex) {
            return error(accion, "Error inesperado: " + ex.getMessage());
        }
    }

    private static Peticiones.ResultadoSync error(Peticiones.AccionSync accion, String mensaje) {
        return new Peticiones.ResultadoSync(accion.clave(), "ERROR", mensaje, null);
    }
}
