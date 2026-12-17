// Petites fonctions d'affichage partagées par les pages.

/** Initiales d'une ligue pour sa pastille : "Les potes du foot" -> "LP". */
export function initiales(nom) {
  const mots = nom.trim().split(/\s+/).filter(Boolean)
  const lettres = mots.length > 1 ? mots[0][0] + mots[1][0] : nom.trim().slice(0, 2)
  return lettres.toUpperCase()
}

/** Message à afficher pour une erreur d'appel à l'API. */
export function messageErreur(error) {
  // error.status n'existe que si le serveur a répondu ; sinon il est injoignable
  return error.status ? error.message : 'Impossible de joindre le serveur. Vérifie ta connexion.'
}

export const LIBELLES_ROLES = { ADMIN: 'Administrateur', MEMBER: 'Membre' }
