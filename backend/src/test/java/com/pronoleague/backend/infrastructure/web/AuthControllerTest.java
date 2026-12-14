package com.pronoleague.backend.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.pronoleague.backend.domain.exception.EmailAlreadyUsedException;
import com.pronoleague.backend.domain.exception.InvalidCredentialsException;
import com.pronoleague.backend.domain.exception.InvalidPasswordException;
import com.pronoleague.backend.domain.exception.PseudoAlreadyUsedException;
import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.LoginCommand;
import com.pronoleague.backend.domain.port.in.LoginUseCase;
import com.pronoleague.backend.domain.port.in.RegisterUserCommand;
import com.pronoleague.backend.domain.port.in.RegisterUserUseCase;
import com.pronoleague.backend.infrastructure.security.JwtConfig;
import com.pronoleague.backend.infrastructure.security.SecurityConfig;

/**
 * Test de la couche web : le cas d'usage est remplacé par un faux (Mockito), pas de base de données.
 * On vérifie la traduction HTTP : codes de statut, forme des réponses, route publique.
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtConfig.class})
class AuthControllerTest {

    private static final String CORPS_VALIDE =
            "{\"email\":\"max@test.fr\",\"pseudo\":\"max\",\"motDePasse\":\"motdepasse123\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterUserUseCase registerUserUseCase;

    @MockitoBean
    private LoginUseCase loginUseCase;

    private ResultActions appel(String corps) throws Exception {
        return mockMvc.perform(
                post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    @Test
    void inscription_reussie_renvoie_201_sans_donnees_sensibles() throws Exception {
        User user = new User(UUID.randomUUID(), new Email("max@test.fr"), "max", "hash-secret", Instant.now());
        when(registerUserUseCase.register(any(RegisterUserCommand.class))).thenReturn(user);

        appel(CORPS_VALIDE)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("max@test.fr"))
                .andExpect(jsonPath("$.pseudo").value("max"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.motDePasse").doesNotExist())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("hash-secret"))));
    }

    @Test
    void un_vieux_jeton_invalide_n_empeche_pas_l_inscription() throws Exception {
        User user = new User(UUID.randomUUID(), new Email("max@test.fr"), "max", "hash", Instant.now());
        when(registerUserUseCase.register(any(RegisterUserCommand.class))).thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .header("Authorization", "Bearer jeton-expire-ou-invalide")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isCreated());
    }

    @Test
    void email_deja_utilise_renvoie_409() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new EmailAlreadyUsedException());

        appel(CORPS_VALIDE)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void pseudo_deja_utilise_renvoie_409() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new PseudoAlreadyUsedException());

        appel(CORPS_VALIDE)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PSEUDO_ALREADY_USED"));
    }

    @Test
    void mot_de_passe_invalide_renvoie_400() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new InvalidPasswordException("Le mot de passe est trop court"));

        appel(CORPS_VALIDE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PASSWORD"));
    }

    @Test
    void donnee_invalide_renvoie_400() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new IllegalArgumentException("Email invalide"));

        appel(CORPS_VALIDE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.message").value("Email invalide"));
    }

    @Test
    void json_mal_forme_renvoie_400_au_format_de_l_api() throws Exception {
        appel("{pas du json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void champs_manquants_renvoient_400() throws Exception {
        appel("{\"email\":\"max@test.fr\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    // --- Connexion ---

    private ResultActions connexion(String corps) throws Exception {
        return mockMvc.perform(
                post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    @Test
    void connexion_reussie_renvoie_200_et_le_jeton() throws Exception {
        when(loginUseCase.login(any(LoginCommand.class)))
                .thenReturn(new AuthToken("le-jeton", Instant.parse("2030-01-01T00:00:00Z")));

        connexion("{\"email\":\"max@test.fr\",\"motDePasse\":\"motdepasse123\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("le-jeton"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresAt").exists());
    }

    @Test
    void identifiants_incorrects_renvoient_401() throws Exception {
        when(loginUseCase.login(any(LoginCommand.class))).thenThrow(new InvalidCredentialsException());

        connexion("{\"email\":\"max@test.fr\",\"motDePasse\":\"mauvais\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
    }

    @Test
    void connexion_sans_mot_de_passe_renvoie_400() throws Exception {
        connexion("{\"email\":\"max@test.fr\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }
}
