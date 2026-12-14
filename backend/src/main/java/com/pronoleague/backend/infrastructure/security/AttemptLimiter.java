package com.pronoleague.backend.infrastructure.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Compte les tentatives par clé (par exemple "adresse IP + route") sur une fenêtre glissante :
 * au plus N tentatives sur les X dernières secondes.
 * Stockage en mémoire : suffisant avec un seul serveur. Avec plusieurs serveurs, il faudrait
 * un stockage partagé (Redis par exemple), sinon chaque serveur compterait de son côté.
 */
class AttemptLimiter {

    /** Au-delà, on fait le ménage des clés inactives pour que la mémoire ne grossisse pas sans fin. */
    private static final int NOMBRE_DE_CLES_AVANT_NETTOYAGE = 10_000;

    private final int maxTentatives;
    private final Duration fenetre;
    private final Clock horloge;
    private final Map<String, Deque<Instant>> tentatives = new ConcurrentHashMap<>();

    AttemptLimiter(int maxTentatives, Duration fenetre, Clock horloge) {
        if (maxTentatives < 1) {
            throw new IllegalArgumentException("Le nombre maximal de tentatives doit être d'au moins 1");
        }
        if (fenetre.isNegative() || fenetre.isZero()) {
            throw new IllegalArgumentException("La fenêtre doit être une durée positive");
        }
        this.maxTentatives = maxTentatives;
        this.fenetre = fenetre;
        this.horloge = horloge;
    }

    /**
     * Enregistre une tentative pour cette clé.
     *
     * @return vide si la tentative est autorisée, sinon le délai à attendre avant de réessayer
     */
    Optional<Duration> tryAcquire(String cle) {
        if (tentatives.size() > NOMBRE_DE_CLES_AVANT_NETTOYAGE) {
            nettoyer();
        }
        Instant maintenant = horloge.instant();
        Deque<Instant> historique = tentatives.computeIfAbsent(cle, k -> new ArrayDeque<>());

        synchronized (historique) {
            oublierLesAnciennes(historique, maintenant);
            if (historique.size() >= maxTentatives) {
                // On pourra réessayer quand la plus ancienne tentative sortira de la fenêtre
                return Optional.of(Duration.between(maintenant, historique.peekFirst().plus(fenetre)));
            }
            historique.addLast(maintenant);
            return Optional.empty();
        }
    }

    private void oublierLesAnciennes(Deque<Instant> historique, Instant maintenant) {
        Instant limite = maintenant.minus(fenetre);
        while (!historique.isEmpty() && !historique.peekFirst().isAfter(limite)) {
            historique.pollFirst();
        }
    }

    private void nettoyer() {
        Instant maintenant = horloge.instant();
        tentatives.entrySet().removeIf(entree -> {
            synchronized (entree.getValue()) {
                oublierLesAnciennes(entree.getValue(), maintenant);
                return entree.getValue().isEmpty();
            }
        });
    }
}
