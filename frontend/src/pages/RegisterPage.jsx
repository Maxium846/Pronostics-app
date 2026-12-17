import { useState } from 'react'
import { Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import Alert from '../components/Alert'
import AuthLayout from '../components/AuthLayout'
import { messageErreur } from '../utils/format'

const EMPTY_FORM = { email: '', pseudo: '', motDePasse: '' }

function RegisterPage() {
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
      const user = await apiFetch('/api/auth/register', { method: 'POST', body: JSON.stringify(form) })
      setStatus({ type: 'success', message: `Compte créé pour ${user.pseudo}. Tu peux maintenant te connecter.` })
      setForm(EMPTY_FORM)
    } catch (err) {
      setStatus({ type: 'error', message: messageErreur(err) })
    }
  }

  return (
    <AuthLayout
      title="Créer un compte"
      footer={
        <>
          Déjà un compte ? <Link to="/connexion">Se connecter</Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} className="form">
        <label className="field">
          Email
          <input className="input" type="email" name="email" value={form.email} onChange={handleChange} autoComplete="email" required />
        </label>
        <label className="field">
          Pseudo
          <input
            className="input"
            type="text"
            name="pseudo"
            value={form.pseudo}
            onChange={handleChange}
            minLength={3}
            maxLength={20}
            autoComplete="username"
            aria-describedby="aide-pseudo"
            required
          />
          <span id="aide-pseudo" className="muted">3 à 20 caractères, visible par les membres de tes ligues</span>
        </label>
        <label className="field">
          Mot de passe
          <input
            className="input"
            type="password"
            name="motDePasse"
            value={form.motDePasse}
            onChange={handleChange}
            minLength={8}
            autoComplete="new-password"
            aria-describedby="aide-mdp"
            required
          />
          <span id="aide-mdp" className="muted">8 caractères minimum</span>
        </label>
        {status.type === 'error' && <Alert>{status.message}</Alert>}
        {status.type === 'success' && (
          <Alert type="success">
            {status.message} <Link to="/connexion">Se connecter</Link>
          </Alert>
        )}
        <button type="submit" className="btn btn--block" disabled={status.type === 'loading'}>
          {status.type === 'loading' ? 'Création…' : 'Créer mon compte'}
        </button>
      </form>
    </AuthLayout>
  )
}

export default RegisterPage
