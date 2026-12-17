import { useOutletContext } from 'react-router-dom'

// Profil basique (MVP) : pseudo, email et déconnexion. Les points totaux viendront avec les pronostics.
function ProfilePage() {
  const { user, seDeconnecter } = useOutletContext()

  return (
    <>
      <h1 className="page-title">Mon profil</h1>
      <section className="card card--padded" aria-label="Mes informations">
        <div>
          <p className="muted">Pseudo</p>
          <p style={{ fontWeight: 600 }}>{user.pseudo}</p>
        </div>
        <div>
          <p className="muted">Email</p>
          <p style={{ fontWeight: 600, overflowWrap: 'anywhere' }}>{user.email}</p>
        </div>
      </section>
      <button type="button" className="btn btn--ghost btn--block" onClick={seDeconnecter}>
        Se déconnecter
      </button>
    </>
  )
}

export default ProfilePage
