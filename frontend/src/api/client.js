import { clearToken, getToken } from '../auth/token';

const BASE_URL = import.meta.env.VITE_API_URL;

export async function apiFetch(path, options = {}) {
  const token = getToken();

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token && { Authorization: `Bearer ${token}` }),
      ...options.headers,
    },
  });

  if (!response.ok) {
    // 401 alors qu'on avait envoyé un jeton : il est expiré ou invalide, on l'oublie
    if (response.status === 401 && token) {
      clearToken();
    }
    // L'API renvoie { code, message } pour ses erreurs ; certaines réponses (401, 403) n'ont pas de corps.
    let data = null;
    try {
      data = await response.json();
    } catch {
      // corps vide ou non JSON : on garde le message par défaut
    }
    const error = new Error(data?.message ?? `Erreur API ${response.status}`);
    error.status = response.status;
    error.code = data?.code;
    throw error;
  }

  return response.json();
}
