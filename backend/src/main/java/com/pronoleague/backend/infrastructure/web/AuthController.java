package com.pronoleague.backend.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.LoginCommand;
import com.pronoleague.backend.domain.port.in.LoginUseCase;
import com.pronoleague.backend.domain.port.in.RegisterUserCommand;
import com.pronoleague.backend.domain.port.in.RegisterUserUseCase;

import jakarta.validation.Valid;

/**
 * Adaptateur d'entrée : traduit une requête HTTP en appel du cas d'usage.
 * Aucune règle métier ici.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase, LoginUseCase loginUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUseCase = loginUseCase;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        User user = registerUserUseCase.register(
                new RegisterUserCommand(request.email(), request.pseudo(), request.motDePasse()));
        return RegisterResponse.from(user);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AuthToken token = loginUseCase.login(new LoginCommand(request.email(), request.motDePasse()));
        return LoginResponse.from(token);
    }
}
