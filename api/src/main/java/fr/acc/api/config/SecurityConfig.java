package fr.acc.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.acc.api.auth.KeycloakJwtConverter;
import fr.acc.api.common.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * API en consultation libre (GET), écritures réservées au rôle Keycloak {@code admin}. Exception : les comptes
 * ({@code /api/utilisateurs}) exigent un utilisateur connecté, même en lecture.
 *
 * <p>L'API est un <em>resource server</em> OAuth 2 sans état : chaque requête protégée porte un jeton d'accès
 * Keycloak ({@code Authorization: Bearer ...}) dont la signature (JWKS), l'émetteur et l'audience sont vérifiés.
 * Aucun cookie n'étant utilisé pour l'authentification, la protection CSRF est inutile.
 */
@Configuration
public class SecurityConfig {

    private static final String ROLE_ADMIN = "ADMIN";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        AuthenticationEntryPoint nonAuthentifie = (req, res, e) -> {
            res.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            ecrireErreur(res, objectMapper, HttpStatus.UNAUTHORIZED, "Authentification requise");
        };
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> { })
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/actuator/health/**").permitAll()
                        .requestMatchers("/api/auth/moi").authenticated()
                        // Comptes : tout utilisateur connecté ; propriétaire ou admin vérifié par le service
                        .requestMatchers("/api/utilisateurs/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                        .anyRequest().hasRole(ROLE_ADMIN))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakJwtConverter()))
                        .authenticationEntryPoint(nonAuthentifie))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(nonAuthentifie)
                        .accessDeniedHandler((req, res, e) ->
                                ecrireErreur(res, objectMapper, HttpStatus.FORBIDDEN, "Accès refusé")));
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(AppProperties properties) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(properties.corsOrigines());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of(HttpHeaders.CONTENT_TYPE, HttpHeaders.AUTHORIZATION));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    private static void ecrireErreur(HttpServletResponse response, ObjectMapper mapper, HttpStatus status,
                                     String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getOutputStream(), ApiError.of(status, message));
    }
}
