package com.pronoleague.backend.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.pronoleague.backend.domain.exception.AlreadyMemberException;
import com.pronoleague.backend.domain.exception.InvalidInvitationCodeException;
import com.pronoleague.backend.domain.exception.LeagueNotFoundException;
import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.model.League;
import com.pronoleague.backend.domain.model.LeagueDetails;
import com.pronoleague.backend.domain.model.LeagueMember;
import com.pronoleague.backend.domain.model.LeagueRole;
import com.pronoleague.backend.domain.port.in.CreateLeagueUseCase;
import com.pronoleague.backend.domain.port.in.GetLeagueDetailsUseCase;
import com.pronoleague.backend.domain.port.in.JoinLeagueUseCase;
import com.pronoleague.backend.domain.port.in.ListMyLeaguesUseCase;
import com.pronoleague.backend.infrastructure.security.JwtConfig;
import com.pronoleague.backend.infrastructure.security.SecurityConfig;

/**
 * Couche web des ligues : cas d'usage simulés (Mockito), utilisateur simulé par jwt().
 */
@WebMvcTest(LeagueController.class)
@Import({SecurityConfig.class, JwtConfig.class})
class LeagueControllerTest {

    private static final UUID MAX = UUID.randomUUID();
    private static final League LIGUE = new League(UUID.randomUUID(), "Les potes", new InvitationCode("K7PX2MWQ9H"),
            MAX, Instant.parse("2026-12-17T12:00:00Z"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateLeagueUseCase createLeague;
    @MockitoBean
    private JoinLeagueUseCase joinLeague;
    @MockitoBean
    private ListMyLeaguesUseCase listMyLeagues;
    @MockitoBean
    private GetLeagueDetailsUseCase leagueDetails;

    private static RequestPostProcessor connecteEnTantQueMax() {
        return jwt().jwt(j -> j.subject(MAX.toString()));
    }

    @Test
    void sans_jeton_tout_est_refuse() throws Exception {
        mockMvc.perform(get("/api/leagues")).andExpect(status().isUnauthorized());
    }

    @Test
    void creer_une_ligue_renvoie_201_et_utilise_l_identite_du_jeton() throws Exception {
        when(createLeague.create(eq(MAX), any())).thenReturn(LIGUE);

        mockMvc.perform(post("/api/leagues").with(connecteEnTantQueMax())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Les potes\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Les potes"))
                .andExpect(jsonPath("$.invitationCode").value("K7PX2MWQ9H"));
        verify(createLeague).create(MAX, "Les potes");
    }

    @Test
    void creer_sans_nom_renvoie_400() throws Exception {
        mockMvc.perform(post("/api/leagues").with(connecteEnTantQueMax())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejoindre_avec_un_code_invalide_renvoie_404() throws Exception {
        when(joinLeague.join(eq(MAX), any())).thenThrow(new InvalidInvitationCodeException());

        mockMvc.perform(post("/api/leagues/join").with(connecteEnTantQueMax())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"invitationCode\":\"ZZZZZZZZZZ\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("INVALID_INVITATION_CODE"));
    }

    @Test
    void rejoindre_une_ligue_dont_on_est_deja_membre_renvoie_409() throws Exception {
        when(joinLeague.join(eq(MAX), any())).thenThrow(new AlreadyMemberException());

        mockMvc.perform(post("/api/leagues/join").with(connecteEnTantQueMax())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"invitationCode\":\"K7PX2MWQ9H\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_MEMBER"));
    }

    @Test
    void mes_ligues() throws Exception {
        when(listMyLeagues.myLeagues(MAX)).thenReturn(List.of(LIGUE));

        mockMvc.perform(get("/api/leagues").with(connecteEnTantQueMax()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Les potes"));
    }

    @Test
    void detail_avec_les_membres_sans_email() throws Exception {
        when(leagueDetails.details(LIGUE.id(), MAX)).thenReturn(new LeagueDetails(LIGUE,
                List.of(new LeagueMember("max", LeagueRole.ADMIN, LIGUE.createdAt()))));

        mockMvc.perform(get("/api/leagues/" + LIGUE.id()).with(connecteEnTantQueMax()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].pseudo").value("max"))
                .andExpect(jsonPath("$.members[0].role").value("ADMIN"))
                .andExpect(jsonPath("$.members[0].email").doesNotExist());
    }

    @Test
    void detail_d_une_ligue_dont_on_n_est_pas_membre_renvoie_404() throws Exception {
        when(leagueDetails.details(any(), eq(MAX))).thenThrow(new LeagueNotFoundException());

        mockMvc.perform(get("/api/leagues/" + UUID.randomUUID()).with(connecteEnTantQueMax()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LEAGUE_NOT_FOUND"));
    }

    @Test
    void un_identifiant_de_ligue_mal_forme_renvoie_400() throws Exception {
        mockMvc.perform(get("/api/leagues/pas-un-uuid").with(connecteEnTantQueMax()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }
}
