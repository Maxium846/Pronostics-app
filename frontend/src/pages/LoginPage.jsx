import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { saveToken } from '../auth/token'
import Alert from '../components/Alert'
import AuthLayout from '../components/AuthLayout'
import { messageErreur } from '../utils/format'

const EMPTY_FORM = { email: '', motDePasse: '' }

function LoginPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState(EMPTY_FORM)
  const [erreur, setErreur] = useState('')
  const [enCours, setEnCours] = useState(false)

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setErreur('')
    setEnCours(true)
    try {
      const data = await apiFetch('/api/auth/login', { method: 'POST', body: JSON.stringify(form) })
      saveToken(data.accessToken)
      navigate('/', { replace: true })
    } catch (err) {
      setErreur(messageErreur(err))
      setEnCours(false)
    }
  }

  return (
    <AuthLayout
      title="Connexion"
      footer={
        <>
          Pas encore de compte ? <Link to="/inscription">Créer un compte</Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} className="form">
        <label className="field">
          Email
          <input className="input" type="email" name="email" value={form.email} onChange={handleChange} autoComplete="email" required />
        </label>
        <label className="field">
          Mot de passe
          <input
            className="input"
            type="password"
            name="motDePasse"
            value={form.motDePasse}
            onChange={handleChange}
            autoComplete="current-password"
            required
          />
        </label>
        {erreur && <Alert>{erreur}</Alert>}
        <button type="submit" className="btn btn--block" disabled={enCours}>
          {enCours ? 'Connexion…' : 'Se connecter'}
        </button>
      </form>
    </AuthLayout>
  )
}

export default LoginPage
