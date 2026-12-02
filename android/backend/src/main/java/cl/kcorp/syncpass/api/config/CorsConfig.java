package cl.kcorp.syncpass.api.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] origenes;

    public CorsConfig(@Value("${syncpass.cors.allowed-origins:*}") String origenes) {
        List<String> lista = new ArrayList<>();
        for (String origen : origenes.split(",")) {
            String limpio = origen.trim();
            if (!limpio.isEmpty()) {
                lista.add(limpio);
            }
        }
        this.origenes = lista.toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // El context-path es /api; los patrones de CORS son relativos al
        // servlet, por eso se usa /** y no /api/**.
        registry.addMapping("/**")
            .allowedOriginPatterns(origenes)
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .maxAge(3600);
    }
}
