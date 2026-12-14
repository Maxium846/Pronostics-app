package com.pronoleague.backend.domain.service;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

import com.pronoleague.backend.domain.exception.InvalidCredentialsException;
import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.LoginCommand;
import com.pronoleague.backend.domain.port.in.LoginUseCase;
import com.pronoleague.backend.domain.port.out.PasswordHasher;
import com.pronoleague.backend.domain.port.out.TokenIssuer;
import com.pronoleague.backend.domain.port.out.UserRepository;

/**
 * Cas d'usage "se connecter". Java pur : aucune annotation Spring.
 * Quelle que soit la raison de l'échec, on lève la même exception avec le même message.
 */
public class LoginService implements LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;

    public LoginService(UserRepository userRepository, PasswordHasher passwordHasher, TokenIssuer tokenIssuer) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.tokenIssuer = Objects.requireNonNull(tokenIssuer);
    }

    @Override
    public AuthToken login(LoginCommand command) {
        Objects.requireNonNull(command, "La commande est obligatoire");
        String motDePasse = command.motDePasse();

        // Un mot de passe absent, ou trop long pour BCrypt, ne peut correspondre à aucun compte.
        if (motDePasse == null || command.email() == null
                || motDePasse.getBytes(StandardCharsets.UTF_8).length > RegisterUserService.OCTETS_MAX_MOT_DE_PASSE) {
            throw new InvalidCredentialsException();
        }

        Optional<User> user = trouverParEmail(command.email());
        if (user.isEmpty()) {
            // On hache quand même : sans cela, la réponse "compte inconnu" serait beaucoup plus rapide
            // que "mauvais mot de passe", et le temps de réponse trahirait quels emails sont inscrits.
            passwordHasher.hash(motDePasse);
            throw new InvalidCredentialsException();
        }

        if (!passwordHasher.matches(motDePasse, user.get().passwordHash())) {
            throw new InvalidCredentialsException();
        }
        return tokenIssuer.issue(user.get());
    }

    private Optional<User> trouverParEmail(String email) {
        try {
            return userRepository.findByEmail(new Email(email));
        } catch (IllegalArgumentException emailInvalide) {
            return Optional.empty(); // un email mal formé ne peut appartenir à aucun compte
        }
    }
}
