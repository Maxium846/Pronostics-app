import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { saveToken } from '../auth/token'
import './RegisterPage.css'

const EMPTY_FORM = { email: '', motDePasse: '' }

function LoginPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState(EMPTY_FORM)
  const [status, setStatus] = useState({ type: 'idle', message: '' })

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setStatus({ type: 'loading', message: '' })

    try {
      const data = await apiFetch('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify(form),
      })
      saveToken(data.accessToken)
      navigate('/', { replace: true })
    } catch (error) {
      setStatus({
        type: 'error',
        message: error.status ? error.message : 'Impossible de joindre le serveur',
      })
    }
  }

  const isLoading = status.type === 'loading'

  return (
    <section className="register">
      <h1>Connexion</h1>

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
          Mot de passe
          <input
            type="password"
            name="motDePasse"
            value={form.motDePasse}
            onChange={handleChange}
            autoComplete="current-password"
            required
          />
        </label>

        <button type="submit" disabled={isLoading}>
          {isLoading ? 'Connexion…' : 'Se connecter'}
        </button>
      </form>

      {status.type === 'error' && (
        <p className="register__message register__message--error" role="alert">
          {status.message}
        </p>
      )}

      <p className="register__switch">
        Pas encore de compte ? <Link to="/inscription">Créer un compte</Link>
      </p>
    </section>
  )
}

export default LoginPage
