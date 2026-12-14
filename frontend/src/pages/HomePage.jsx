import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { clearToken } from '../auth/token'
import './RegisterPage.css'

function HomePage() {
  const navigate = useNavigate()
  const [user, setUser] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    // "annule" évite de modifier l'état d'une page déjà quittée
    // (et le double appel de React en mode développement, StrictMode)
    let annule = false

    apiFetch('/api/me')
      .then((data) => {
        if (!annule) setUser(data)
      })
      .catch((err) => {
        if (annule) return
        if (err.status === 401) {
          // Jeton expiré ou invalide : on l'oublie et on renvoie vers la connexion
          clearToken()
          navigate('/connexion', { replace: true })
        } else {
          setError(err.status ? err.message : 'Impossible de joindre le serveur')
        }
      })

    return () => {
      annule = true
    }
  }, [navigate])

  const handleLogout = () => {
    clearToken()
    navigate('/connexion', { replace: true })
  }

  if (error) {
    return (
      <section className="register">
        <p className="register__message register__message--error" role="alert">{error}</p>
      </section>
    )
  }

  if (!user) {
    return <section className="register"><p>Chargement…</p></section>
  }

  return (
    <section className="register">
      <h1>Bonjour {user.pseudo}</h1>
      <p>Connecté avec {user.email}</p>
      <div className="register__form">
        <button type="button" onClick={handleLogout}>Se déconnecter</button>
      </div>
    </section>
  )
}

export default HomePage
