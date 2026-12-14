package com.pronoleague.backend.infrastructure.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Règles de sécurité HTTP de l'application.
 * Routes publiques : la santé de l'appli, la route de test, l'inscription et la connexion.
 * Tout le reste exige un jeton JWT valide.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // API appelée par un front séparé, avec un jeton : pas de cookie de session, donc pas de CSRF
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth
                // Le navigateur envoie une requête OPTIONS avant les appels cross-origin (CORS preflight)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/actuator/health/**", "/api/ping").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .anyRequest().authenticated()
            )
            // Lit l'en-tête "Authorization: Bearer <jeton>", vérifie le JWT avec le JwtDecoder de JwtConfig.
            // Jeton absent, falsifié ou expiré : réponse 401.
            .oauth2ResourceServer(oauth2 -> oauth2
                .bearerTokenResolver(bearerTokenResolver())
                .jwt(Customizer.withDefaults()));
        return http.build();
    }

    /**
     * Où lire le jeton. Par défaut, Spring vérifie l'en-tête Authorization sur TOUTES les routes,
     * même publiques : un vieux jeton expiré envoyé à l'inscription provoquerait un 401.
     * Les routes /api/auth/** (inscription, connexion) ignorent donc tout jeton reçu.
     */
    static BearerTokenResolver bearerTokenResolver() {
        DefaultBearerTokenResolver parDefaut = new DefaultBearerTokenResolver();
        return request -> request.getRequestURI().startsWith("/api/auth/") ? null : parDefaut.resolve(request);
    }

    /**
     * CORS : quels sites web ont le droit d'appeler cette API depuis un navigateur.
     * En dev, le front tourne sur un autre port (Vite 5173, Nginx 3000) que l'API.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000}") List<String> allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
