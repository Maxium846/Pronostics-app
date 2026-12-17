import { IconBall } from './Icons'
import './AuthLayout.css'

// Coquille des pages publiques (connexion, inscription) : bandeau vert + carte du formulaire.
function AuthLayout({ title, children, footer }) {
  return (
    <div className="auth">
      <div className="auth__hero">
        <svg className="auth__pitch" aria-hidden="true" viewBox="0 0 260 260" fill="none" stroke="currentColor" strokeWidth="3">
          <circle cx="130" cy="130" r="70" />
          <line x1="0" y1="130" x2="260" y2="130" />
          <circle cx="130" cy="130" r="5" fill="currentColor" />
        </svg>
        <div className="auth__inner">
          <p className="auth__brand">
            <IconBall size={30} /> Ma Ligue Prono
          </p>
          <p className="auth__slogan">
            Pronostique.
            <br />
            Défie tes potes.
          </p>
          <p className="auth__tagline">Tes ligues privées, tes scores exacts, ton classement.</p>
        </div>
      </div>

      <main className="auth__inner">
        <div className="auth__card">
          <h1 className="auth__title">{title}</h1>
          {children}
        </div>
        {footer && <p className="auth__footer">{footer}</p>}
      </main>
    </div>
  )
}

export default AuthLayout
