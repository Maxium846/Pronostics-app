package com.pronoleague.backend.infrastructure.web;

/** Forme commune des erreurs renvoyées par l'API : un code stable et un message lisible. */
public record ErrorResponse(String code, String message) {
}
