package com.pronoleague.backend.infrastructure.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.pronoleague.backend.domain.exception.UserNotFoundException;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.GetCurrentUserUseCase;
import com.pronoleague.backend.infrastructure.security.JwtConfig;
import com.pronoleague.backend.infrastructure.security.SecurityConfig;

/**
 * Test de la couche web pour GET /api/me. jwt() simule un utilisateur authentifié par jeton,
 * sans fabriquer de vrai JWT : on teste ici le contrôleur et les règles d'accès, pas la signature.
 */
@WebMvcTest(MeController.class)
@Import({SecurityConfig.class, JwtConfig.class})
class MeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetCurrentUserUseCase getCurrentUserUseCase;

    @Test
    void sans_jeton_la_route_est_refusee_en_401() throws Exception {
        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void avec_un_jeton_renvoie_l_utilisateur_sans_donnees_sensibles() throws Exception {
        UUID id = UUID.randomUUID();
        when(getCurrentUserUseCase.getById(id))
                .thenReturn(new User(id, new Email("max@test.fr"), "max", "hash-secret", Instant.now()));

        mockMvc.perform(get("/api/me").with(jwt().jwt(j -> j.subject(id.toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.pseudo").value("max"))
                .andExpect(jsonPath("$.email").value("max@test.fr"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void utilisateur_supprime_renvoie_404() throws Exception {
        UUID id = UUID.randomUUID();
        when(getCurrentUserUseCase.getById(id)).thenThrow(new UserNotFoundException());

        mockMvc.perform(get("/api/me").with(jwt().jwt(j -> j.subject(id.toString()))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }
}
