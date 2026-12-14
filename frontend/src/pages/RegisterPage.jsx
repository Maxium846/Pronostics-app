import { useState } from 'react'
import { Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import './RegisterPage.css'

const EMPTY_FORM = { email: '', pseudo: '', motDePasse: '' }

function RegisterPage() {
  const [form, setForm] = useState(EMPTY_FORM)
  const [status, setStatus] = useState({ type: 'idle', message: '' })

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault() // empêche le rechargement de la page
    setStatus({ type: 'loading', message: '' })

    try {
      const user = await apiFetch('/api/auth/register', {
        method: 'POST',
        body: JSON.stringify(form),
      })
      setStatus({
        type: 'success',
        message: `Compte créé pour ${user.pseudo} (${user.email}). Tu peux maintenant te connecter.`,
      })
      setForm(EMPTY_FORM)
    } catch (error) {
      // error.status n'existe que si le serveur a répondu ; sinon il est injoignable
      setStatus({
        type: 'error',
        message: error.status ? error.message : 'Impossible de joindre le serveur',
      })
    }
  }

  const isLoading = status.type === 'loading'

  return (
    <section className="register">
      <h1>Créer un compte</h1>

      <form onSubmit={handleSubmit} className="register__form">
        <label>
          Email
          <input
            type="email"
            name="email"
            value={form.email}
            onChange={handleChange}
            autoComplete="email"
            required
          />
        </label>

        <label>
          Pseudo
          <input
            type="text"
            name="pseudo"
            value={form.pseudo}
            onChange={handleChange}
            minLength={3}
            maxLength={20}
            autoComplete="username"
            required
          />
        </label>

        <label>
          Mot de passe
          <input
            type="password"
            name="motDePasse"
            value={form.motDePasse}
            onChange={handleChange}
            minLength={8}
            autoComplete="new-password"
            required
          />
        </label>

        <button type="submit" disabled={isLoading}>
          {isLoading ? 'Création…' : 'Valider'}
        </button>
      </form>

      {status.type === 'success' && (
        <p className="register__message register__message--success" role="status">
          {status.message}
        </p>
      )}
      {status.type === 'error' && (
        <p className="register__message register__message--error" role="alert">
          {status.message}
        </p>
      )}

      <p className="register__switch">
        Déjà un compte ? <Link to="/connexion">Se connecter</Link>
      </p>
    </section>
  )
}

export default RegisterPage
