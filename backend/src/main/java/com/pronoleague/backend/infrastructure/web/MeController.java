package com.pronoleague.backend.infrastructure.web;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pronoleague.backend.domain.port.in.GetCurrentUserUseCase;

/**
 * GET /api/me : renvoie l'utilisateur connecté. Route protégée : sans jeton valide,
 * Spring Security répond 401 avant même d'arriver ici.
 */
@RestController
public class MeController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;

    public MeController(GetCurrentUserUseCase getCurrentUserUseCase) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
    }

    @GetMapping("/api/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        // Le "sub" du jeton contient l'identifiant de l'utilisateur (voir JwtTokenIssuer)
        UUID id = UUID.fromString(jwt.getSubject());
        return UserResponse.from(getCurrentUserUseCase.getById(id));
    }
}
