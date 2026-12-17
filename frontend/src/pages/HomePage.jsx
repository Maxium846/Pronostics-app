import { useEffect, useState } from 'react'
import { Link, useOutletContext } from 'react-router-dom'
import { apiFetch } from '../api/client'
import Alert from '../components/Alert'
import LeagueCard from '../components/LeagueCard'
import { messageErreur } from '../utils/format'
import './HomePage.css'

function HomePage() {
  const { user } = useOutletContext() // fourni par AppLayout
  const [leagues, setLeagues] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    let annule = false
    apiFetch('/api/leagues')
      .then((data) => {
        if (!annule) setLeagues(data)
      })
      .catch((err) => {
        if (!annule) setErreur(messageErreur(err))
      })
    return () => {
      annule = true
    }
  }, [])

  return (
    <>
      <div>
        <p className="muted">Bonjour,</p>
        <h1 className="page-title">{user.pseudo}</h1>
      </div>

      <div className="home__columns">
        <section className="stack home__main" aria-labelledby="titre-matchs">
          <div className="section-header">
            <h2 id="titre-matchs" className="section-title">À pronostiquer</h2>
          </div>
          <p className="empty">Les matchs arrivent bientôt : tu pourras pronostiquer ici les prochaines rencontres.</p>
        </section>

        <section className="stack home__side" aria-labelledby="titre-ligues">
          <div className="section-header">
            <h2 id="titre-ligues" className="section-title">Mes ligues</h2>
            <Link to="/ligues" className="section-link">Gérer</Link>
          </div>
          {erreur && <Alert>{erreur}</Alert>}
          {leagues === null && !erreur && <p className="muted">Chargement…</p>}
          {leagues?.length === 0 && (
            <div className="empty">
              <p>Tu ne fais encore partie d'aucune ligue.</p>
              <p style={{ marginTop: 12 }}>
                <Link to="/ligues" className="btn">Créer ou rejoindre une ligue</Link>
              </p>
            </div>
          )}
          {leagues?.map((league, index) => (
            <LeagueCard key={league.id} league={league} highlighted={index === 0} />
          ))}
        </section>
      </div>
    </>
  )
}

export default HomePage
