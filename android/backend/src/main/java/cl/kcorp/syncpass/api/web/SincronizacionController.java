package cl.kcorp.syncpass.api.web;

import cl.kcorp.syncpass.api.service.SyncService;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/supabase/sync")
public class SincronizacionController {

    private final SyncService service;

    public SincronizacionController(SyncService service) {
        this.service = service;
    }

    @PostMapping("/lote")
    public ApiResponse<List<Peticiones.ResultadoSync>> procesar(
        @RequestBody Peticiones.LoteSyncRequest body
    ) {
        return ApiResponse.of(service.procesar(body));
    }
}
