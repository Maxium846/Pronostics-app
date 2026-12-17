package com.pronoleague.backend.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Limite le nombre de tentatives de connexion, d'inscription et de « rejoindre une ligue » par adresse IP,
 * contre les attaques par force brute, la création de comptes en masse et la recherche de codes d'invitation.
 * Au-delà de la limite : 429 Too Many Requests, avec l'en-tête Retry-After.
 */
@Component
class AuthRateLimitFilter extends OncePerRequestFilter {

    // /api/leagues/join aussi : on empêche d'essayer des codes d'invitation en masse
    private static final Set<String> ROUTES_LIMITEES =
            Set.of("/api/auth/login", "/api/auth/register", "/api/leagues/join");

    private final AttemptLimiter limiter;

    @Autowired
    AuthRateLimitFilter(@Value("${app.rate-limit.auth.max-attempts:5}") int maxTentatives,
                        @Value("${app.rate-limit.auth.window:1m}") Duration fenetre) {
        this(new AttemptLimiter(maxTentatives, fenetre, Clock.systemUTC()));
    }

    /** Pour les tests : on fournit un limiteur avec une horloge contrôlée. */
    AuthRateLimitFilter(AttemptLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || !ROUTES_LIMITEES.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // getRemoteAddr() donne la vraie IP du client même derrière Nginx,
        // grâce à server.forward-headers-strategy=native (voir application.properties)
        String cle = request.getRemoteAddr() + " " + request.getRequestURI();
        Optional<Duration> attente = limiter.tryAcquire(cle);

        if (attente.isPresent()) {
            long secondes = Math.max(1, (attente.get().toMillis() + 999) / 1000); // arrondi au-dessus
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(secondes));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"code\":\"TOO_MANY_REQUESTS\",\"message\":\"Trop de tentatives. Réessaie dans "
                    + secondes + " secondes.\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
