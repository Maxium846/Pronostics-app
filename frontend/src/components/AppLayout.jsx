import { useEffect, useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { clearToken } from '../auth/token'
import { messageErreur } from '../utils/format'
import Alert from './Alert'
import { IconHome, IconTrophy, IconUser } from './Icons'
import './AppLayout.css'

const LIENS = [
  { to: '/', label: 'Accueil', Icon: IconHome, end: true },
  { to: '/ligues', label: 'Ligues', Icon: IconTrophy },
  { to: '/profil', label: 'Profil', Icon: IconUser },
]

// Coquille des pages connectées : en-tête, contenu, et barre de navigation en bas sur mobile.
// Elle charge l'utilisateur connecté une seule fois et le transmet aux pages (useOutletContext).
function AppLayout() {
  const navigate = useNavigate()
  const [user, setUser] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    let annule = false
    apiFetch('/api/me')
      .then((data) => {
        if (!annule) setUser(data)
      })
      .catch((err) => {
        if (annule) return
        if (err.status === 401) {
          navigate('/connexion', { replace: true }) // jeton expiré : client.js l'a déjà effacé
        } else {
          setErreur(messageErreur(err))
        }
      })
    return () => {
      annule = true
    }
  }, [navigate])

  const seDeconnecter = () => {
    clearToken()
    navigate('/connexion', { replace: true })
  }

  const initiale = user ? user.pseudo.slice(0, 2).toUpperCase() : ''

  return (
    <div className="app">
      <header className="app__header">
        <div className="app__header-inner">
          <NavLink to="/" className="app__brand">Ma Ligue Prono</NavLink>

          <nav aria-label="Navigation principale" className="app__nav">
            {LIENS.map(({ to, label, end }) => (
              <NavLink key={to} to={to} end={end} className="app__nav-link">
                {label}
              </NavLink>
            ))}
          </nav>

          {user && (
            <div className="app__user">
              <NavLink to="/profil" className="app__avatar" aria-label={`Mon profil (${user.pseudo})`}>
                {initiale}
              </NavLink>
              <span className="app__pseudo">{user.pseudo}</span>
              <button type="button" className="btn btn--ghost app__logout" onClick={seDeconnecter}>
                Se déconnecter
              </button>
            </div>
          )}
        </div>
      </header>

      <main className="app__main">
        {erreur && <Alert>{erreur}</Alert>}
        {!user && !erreur && <p className="muted">Chargement…</p>}
        {user && <Outlet context={{ user, seDeconnecter }} />}
      </main>

      <nav aria-label="Navigation principale" className="app__tabbar">
        {LIENS.map(({ to, label, Icon, end }) => (
          <NavLink key={to} to={to} end={end} className="app__tab">
            <Icon />
            {label}
          </NavLink>
        ))}
      </nav>
    </div>
  )
}

export default AppLayout
