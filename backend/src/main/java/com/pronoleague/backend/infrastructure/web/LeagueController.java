package com.pronoleague.backend.infrastructure.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pronoleague.backend.domain.port.in.CreateLeagueUseCase;
import com.pronoleague.backend.domain.port.in.GetLeagueDetailsUseCase;
import com.pronoleague.backend.domain.port.in.JoinLeagueUseCase;
import com.pronoleague.backend.domain.port.in.ListMyLeaguesUseCase;

import jakarta.validation.Valid;

/**
 * Routes des ligues. Toutes exigent un jeton valide (règle par défaut de SecurityConfig).
 * L'identité de l'utilisateur vient TOUJOURS du jeton, jamais du corps de la requête :
 * sinon n'importe qui pourrait agir au nom d'un autre en changeant un identifiant.
 */
@RestController
@RequestMapping("/api/leagues")
public class LeagueController {

    private final CreateLeagueUseCase createLeague;
    private final JoinLeagueUseCase joinLeague;
    private final ListMyLeaguesUseCase listMyLeagues;
    private final GetLeagueDetailsUseCase leagueDetails;

    public LeagueController(CreateLeagueUseCase createLeague, JoinLeagueUseCase joinLeague,
                            ListMyLeaguesUseCase listMyLeagues, GetLeagueDetailsUseCase leagueDetails) {
        this.createLeague = createLeague;
        this.joinLeague = joinLeague;
        this.listMyLeagues = listMyLeagues;
        this.leagueDetails = leagueDetails;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeagueResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateLeagueRequest request) {
        return LeagueResponse.from(createLeague.create(utilisateur(jwt), request.name()));
    }

    @PostMapping("/join")
    public LeagueResponse join(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody JoinLeagueRequest request) {
        return LeagueResponse.from(joinLeague.join(utilisateur(jwt), request.invitationCode()));
    }

    @GetMapping
    public List<LeagueResponse> myLeagues(@AuthenticationPrincipal Jwt jwt) {
        return listMyLeagues.myLeagues(utilisateur(jwt)).stream().map(LeagueResponse::from).toList();
    }

    @GetMapping("/{leagueId}")
    public LeagueDetailsResponse details(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID leagueId) {
        return LeagueDetailsResponse.from(leagueDetails.details(leagueId, utilisateur(jwt)));
    }

    private static UUID utilisateur(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
