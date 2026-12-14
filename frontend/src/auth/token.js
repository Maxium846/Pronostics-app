// Un seul endroit sait où le jeton est rangé : si on change de stockage plus tard
// (cookie HttpOnly par exemple), seul ce fichier sera modifié.
const CLE = 'accessToken'

export function getToken() {
  return localStorage.getItem(CLE)
}

export function saveToken(token) {
  localStorage.setItem(CLE, token)
}

export function clearToken() {
  localStorage.removeItem(CLE)
}
