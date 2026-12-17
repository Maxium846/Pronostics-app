import { useEffect, useState } from 'react'
import { Link, useOutletContext, useParams } from 'react-router-dom'
import { apiFetch } from '../api/client'
import Alert from '../components/Alert'
import { IconChevronLeft, IconShare } from '../components/Icons'
import { initiales, LIBELLES_ROLES, messageErreur } from '../utils/format'
import './LeagueDetailsPage.css'

function LeagueDetailsPage() {
  const { leagueId } = useParams()
  const { user } = useOutletContext()
  const [ligue, setLigue] = useState(null)
  const [erreur, setErreur] = useState('')
  const [retour, setRetour] = useState('')

  useEffect(() => {
    let annule = false
    apiFetch(`/api/leagues/${leagueId}`)
      .then((data) => {
        if (!annule) setLigue(data)
      })
      .catch((err) => {
        if (!annule) setErreur(messageErreur(err))
      })
    return () => {
      annule = true
    }
  }, [leagueId])

  // Sur mobile : la feuille de partage du téléphone (WhatsApp, SMS…). Sinon : copie dans le presse-papiers.
  const partager = async () => {
    const texte = `Rejoins ma ligue « ${ligue.name} » sur Ma Ligue Prono avec le code ${ligue.invitationCode}`
    try {
      if (navigator.share) {
        await navigator.share({ title: 'Ma Ligue Prono', text: texte })
      } else {
        await navigator.clipboard.writeText(ligue.invitationCode)
        setRetour('Code copié !')
      }
    } catch {
      // Partage annulé par l'utilisateur, ou presse-papiers refusé : le code reste affiché
    }
  }

  return (
    <>
      <Link to="/ligues" className="back-link">
        <IconChevronLeft /> Mes ligues
      </Link>

      {erreur && <Alert>{erreur}</Alert>}
      {!ligue && !erreur && <p className="muted">Chargement…</p>}

      {ligue && (
        <>
          <div className="league__head">
            <span className="badge badge--strong badge--large" aria-hidden="true">{initiales(ligue.name)}</span>
            <div>
              <h1 className="league__title">{ligue.name}</h1>
              <p className="muted">
                {ligue.members.length} membre{ligue.members.length > 1 ? 's' : ''}
              </p>
            </div>
          </div>

          <section className="league__invite" aria-label="Code d'invitation">
            <p className="league__invite-label">Invite tes amis avec ce code</p>
            <div className="league__invite-row">
              <span className="league__code">{ligue.invitationCode}</span>
              <button type="button" className="league__share" onClick={partager}>
                <IconShare /> Partager
              </button>
            </div>
            {retour && <p className="league__invite-label" role="status">{retour}</p>}
          </section>

          <section className="league__members" aria-labelledby="titre-membres">
            <div className="section-header league__members-head">
              <h2 id="titre-membres" className="section-title">Membres</h2>
              <span className="muted">Le classement arrive avec les pronostics</span>
            </div>
            <ol className="league__list">
              {ligue.members.map((membre) => {
                const moi = membre.pseudo === user.pseudo
                return (
                  <li key={membre.pseudo} className={`league__row${moi ? ' league__row--me' : ''}`}>
                    <span className="league__member">
                      <span className="league__pseudo">
                        {membre.pseudo}
                        {moi && ' (toi)'}
                      </span>
                      <span className="league__role">{LIBELLES_ROLES[membre.role] ?? membre.role}</span>
                    </span>
                    <span className="muted">
                      depuis le {new Date(membre.joinedAt).toLocaleDateString('fr-FR')}
                    </span>
                  </li>
                )
              })}
            </ol>
          </section>
        </>
      )}
    </>
  )
}

export default LeagueDetailsPage
