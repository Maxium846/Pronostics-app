package com.pronoleague.backend.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.pronoleague.backend.domain.exception.AlreadyMemberException;
import com.pronoleague.backend.domain.exception.EmailAlreadyUsedException;
import com.pronoleague.backend.domain.exception.InvalidCredentialsException;
import com.pronoleague.backend.domain.exception.InvalidInvitationCodeException;
import com.pronoleague.backend.domain.exception.InvalidPasswordException;
import com.pronoleague.backend.domain.exception.LeagueNotFoundException;
import com.pronoleague.backend.domain.exception.PseudoAlreadyUsedException;
import com.pronoleague.backend.domain.exception.UserNotFoundException;

/**
 * Traduit les erreurs métier du domaine en réponses HTTP claires.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidPasswordException.class)
    ResponseEntity<ErrorResponse> motDePasseInvalide(InvalidPasswordException e) {
        return reponse(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorResponse> donneeInvalide(IllegalArgumentException e) {
        return reponse(HttpStatus.BAD_REQUEST, "INVALID_INPUT", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> champsManquants(MethodArgumentNotValidException e) {
        return reponse(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "Tous les champs sont obligatoires");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> corpsIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "Le corps de la requête n'est pas un JSON valide");
    }

    @ExceptionHandler(EmailAlreadyUsedException.class)
    ResponseEntity<ErrorResponse> emailDejaUtilise(EmailAlreadyUsedException e) {
        return reponse(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", e.getMessage());
    }

    @ExceptionHandler(PseudoAlreadyUsedException.class)
    ResponseEntity<ErrorResponse> pseudoDejaUtilise(PseudoAlreadyUsedException e) {
        return reponse(HttpStatus.CONFLICT, "PSEUDO_ALREADY_USED", e.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ErrorResponse> identifiantsIncorrects(InvalidCredentialsException e) {
        return reponse(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ErrorResponse> utilisateurIntrouvable(UserNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> parametreInvalide(MethodArgumentTypeMismatchException e) {
        // Par exemple /api/leagues/pas-un-uuid
        return reponse(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "Paramètre invalide : " + e.getName());
    }

    @ExceptionHandler(LeagueNotFoundException.class)
    ResponseEntity<ErrorResponse> ligueIntrouvable(LeagueNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "LEAGUE_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(InvalidInvitationCodeException.class)
    ResponseEntity<ErrorResponse> codeInvalide(InvalidInvitationCodeException e) {
        return reponse(HttpStatus.NOT_FOUND, "INVALID_INVITATION_CODE", e.getMessage());
    }

    @ExceptionHandler(AlreadyMemberException.class)
    ResponseEntity<ErrorResponse> dejaMembre(AlreadyMemberException e) {
        return reponse(HttpStatus.CONFLICT, "ALREADY_MEMBER", e.getMessage());
    }

    private ResponseEntity<ErrorResponse> reponse(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(code, message));
    }
}
