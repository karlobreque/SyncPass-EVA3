package cl.kcorp.syncpass.api.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Valida el JWT emitido por AWS Cognito cuando `syncpass.cognito.enabled=true`.
 *
 * La configuración es explícita y no depende de Spring Security para que el
 * flujo sea fácil de auditar: se lee el encabezado Bearer, se verifica la
 * firma contra el JWKS del User Pool, se valida el issuer y se exponen los
 * grupos `cognito:groups` como atributos de la petición para las reglas de
 * autorización de los controladores.
 *
 * En el perfil local (y en la demo sin credenciales) queda deshabilitado.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 20)
public class CognitoAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(CognitoAuthFilter.class);

    public static final String ATTR_SUB = "cognito.sub";
    public static final String ATTR_USERNAME = "cognito.username";
    public static final String ATTR_GROUPS = "cognito.groups";

    private final boolean enabled;
    private final String clientId;
    private final DefaultJWTProcessor<SecurityContext> processor;

    public CognitoAuthFilter(
        @Value("${syncpass.cognito.enabled:false}") boolean enabled,
        @Value("${syncpass.cognito.region:}") String region,
        @Value("${syncpass.cognito.user-pool-id:}") String userPoolId,
        @Value("${syncpass.cognito.client-id:}") String clientId
    ) {
        this.enabled = enabled;
        this.clientId = clientId == null ? "" : clientId.trim();

        if (!enabled) {
            this.processor = null;
            return;
        }
        if (region.isBlank() || userPoolId.isBlank()) {
            throw new IllegalStateException(
                "COGNITO_ENABLED=true requiere COGNITO_REGION y COGNITO_USER_POOL_ID."
            );
        }

        String issuer = "https://cognito-idp.%s.amazonaws.com/%s".formatted(region, userPoolId);
        try {
            JWKSource<SecurityContext> jwkSource = JWKSourceBuilder
                .create(URI.create(issuer + "/.well-known/jwks.json").toURL())
                .retrying(true)
                .build();

            DefaultJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
            jwtProcessor.setJWSKeySelector(
                new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource)
            );
            jwtProcessor.setJWTClaimsSetVerifier(
                new DefaultJWTClaimsVerifier<>(
                    new JWTClaimsSet.Builder().issuer(issuer).build(),
                    Set.of("exp", "sub")
                )
            );
            this.processor = jwtProcessor;
            log.info("Validación Cognito habilitada para issuer {}", issuer);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo inicializar el validador de Cognito.", ex);
        }
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws ServletException, IOException {
        if (!enabled || "OPTIONS".equalsIgnoreCase(request.getMethod()) || esPublica(request)) {
            chain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            noAutorizado(response, "Falta el encabezado Authorization: Bearer <token>.");
            return;
        }

        try {
            JWTClaimsSet claims = processor.process(
                com.nimbusds.jwt.SignedJWT.parse(header.substring("Bearer ".length()).trim()),
                null
            );
            validarTokenUse(claims);

            request.setAttribute(ATTR_SUB, claims.getSubject());
            request.setAttribute(
                ATTR_USERNAME,
                primerTexto(claims, "cognito:username", "username").orElse(null)
            );
            request.setAttribute(ATTR_GROUPS, grupos(claims));
            chain.doFilter(request, response);
        } catch (Exception ex) {
            log.debug("JWT rechazado: {}", ex.getMessage());
            noAutorizado(response, "Token inválido o expirado.");
        }
    }

    private boolean esPublica(HttpServletRequest request) {
        String path = request.getRequestURI();
        int contextoLargo = request.getContextPath().length();
        if (contextoLargo > 0 && path.startsWith(request.getContextPath())) {
            path = path.substring(contextoLargo);
        }
        return path.startsWith("/actuator/health")
            || path.startsWith("/actuator/info")
            || path.startsWith("/api/v1/public/")
            || path.equals("/error");
    }

    private void validarTokenUse(JWTClaimsSet claims) {
        String tokenUse = primerTexto(claims, "token_use").orElse("");
        if (tokenUse.isBlank()) {
            return;
        }
        if ("id".equals(tokenUse)) {
            List<String> audiencia = claims.getAudience();
            if (!clientId.isBlank() && !audiencia.contains(clientId)) {
                throw new IllegalArgumentException("El token no pertenece a este client_id.");
            }
        } else if ("access".equals(tokenUse)) {
            String tokenClient = primerTexto(claims, "client_id").orElse("");
            if (!clientId.isBlank() && !clientId.equals(tokenClient)) {
                throw new IllegalArgumentException("El token no pertenece a este client_id.");
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> grupos(JWTClaimsSet claims) {
        Object valor = claims.getClaim("cognito:groups");
        if (valor instanceof List<?> lista) {
            return lista.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    private java.util.Optional<String> primerTexto(JWTClaimsSet claims, String... nombres) {
        for (String nombre : nombres) {
            Object valor = claims.getClaim(nombre);
            if (valor != null && !String.valueOf(valor).isBlank()) {
                return java.util.Optional.of(String.valueOf(valor));
            }
        }
        return java.util.Optional.empty();
    }

    private void noAutorizado(HttpServletResponse response, String detalle) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write(
            """
            {"type":"about:blank","title":"No autorizado","status":401,"detail":"%s"}
            """.formatted(detalle.replace("\"", "'"))
        );
    }
}
