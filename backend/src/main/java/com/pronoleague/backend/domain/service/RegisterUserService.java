package com.pronoleague.backend.domain.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.pronoleague.backend.domain.exception.EmailAlreadyUsedException;
import com.pronoleague.backend.domain.exception.InvalidPasswordException;
import com.pronoleague.backend.domain.exception.PseudoAlreadyUsedException;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.RegisterUserCommand;
import com.pronoleague.backend.domain.port.in.RegisterUserUseCase;
import com.pronoleague.backend.domain.port.out.PasswordHasher;
import com.pronoleague.backend.domain.port.out.UserRepository;

/**
 * Cas d'usage "créer un compte". Java pur : aucune annotation Spring.
 * Spring le branchera depuis le dossier config/.
 */
public class RegisterUserService implements RegisterUserUseCase {

    static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;
    // BCrypt ne lit que les 72 premiers octets : au-delà, la fin du mot de passe serait ignorée
    static final int OCTETS_MAX_MOT_DE_PASSE = 72;

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public RegisterUserService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
    }

    @Override
    public User register(RegisterUserCommand command) {
        Objects.requireNonNull(command, "La commande est obligatoire");

        verifierMotDePasse(command.motDePasse());

        Email email = new Email(command.email());           // refuse un email invalide
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        String pseudo = Objects.requireNonNull(command.pseudo(), "Pseudo obligatoire").trim();
        if (userRepository.existsByPseudo(pseudo)) {
            throw new PseudoAlreadyUsedException();
        }

        String empreinte = passwordHasher.hash(command.motDePasse());
        User user = new User(UUID.randomUUID(), email, pseudo, empreinte, Instant.now()); // valide le pseudo
        return userRepository.save(user);
    }

    private void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new InvalidPasswordException(
                    "Le mot de passe doit faire au moins " + LONGUEUR_MIN_MOT_DE_PASSE + " caractères");
        }
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > OCTETS_MAX_MOT_DE_PASSE) {
            throw new InvalidPasswordException("Le mot de passe est trop long");
        }
    }
}
