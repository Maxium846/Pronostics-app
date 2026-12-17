import { useCallback, useEffect, useState } from 'react'
import { apiFetch } from '../api/client'
import Alert from '../components/Alert'
import LeagueCard from '../components/LeagueCard'
import { messageErreur } from '../utils/format'

function LeaguesPage() {
  const [leagues, setLeagues] = useState(null)
  const [erreurListe, setErreurListe] = useState('')
  const [nom, setNom] = useState('')
  const [code, setCode] = useState('')
  const [message, setMessage] = useState(null) // { type, texte }
  const [enCours, setEnCours] = useState(false)

  const chargerLigues = useCallback(
    () =>
      apiFetch('/api/leagues')
        .then((data) => {
          setLeagues(data)
          setErreurListe('')
        })
        .catch((err) => setErreurListe(messageErreur(err))),
    [],
  )

  useEffect(() => {
    let annule = false
    apiFetch('/api/leagues')
      .then((data) => {
        if (!annule) setLeagues(data)
      })
      .catch((err) => {
        if (!annule) setErreurListe(messageErreur(err))
      })
    return () => {
      annule = true
    }
  }, [])

  // Créer et rejoindre partagent le même déroulé : appel, message, rechargement de la liste
  const envoyer = async (event, chemin, corps, succes, vider) => {
    event.preventDefault()
    setEnCours(true)
    setMessage(null)
    try {
      const ligue = await apiFetch(chemin, { method: 'POST', body: JSON.stringify(corps) })
      vider()
      setMessage({ type: 'success', texte: succes(ligue) })
      await chargerLigues()
    } catch (err) {
      setMessage({ type: 'error', texte: messageErreur(err) })
    } finally {
      setEnCours(false)
    }
  }

  const creer = (event) =>
    envoyer(event, '/api/leagues', { name: nom }, (l) => (
      <>Ligue <strong>{l.name}</strong> créée. Partage le code <strong>{l.invitationCode}</strong> à tes amis.</>
    ), () => setNom(''))

  const rejoindre = (event) =>
    envoyer(event, '/api/leagues/join', { invitationCode: code }, (l) => (
      <>Tu as rejoint <strong>{l.name}</strong>. Bienvenue !</>
    ), () => setCode(''))

  return (
    <>
      <h1 className="page-title">Mes ligues</h1>

      {message && <Alert type={message.type}>{message.texte}</Alert>}

      <section className="stack" aria-label="Liste de mes ligues">
        {erreurListe && <Alert>{erreurListe}</Alert>}
        {leagues === null && !erreurListe && <p className="muted">Chargement…</p>}
        {leagues?.length === 0 && (
          <p className="empty">Tu ne fais encore partie d'aucune ligue. Crées-en une ou rejoins celle d'un ami ci-dessous.</p>
        )}
        {leagues?.map((league, index) => (
          <LeagueCard key={league.id} league={league} highlighted={index === 0} />
        ))}
      </section>

      <form onSubmit={rejoindre} className="card card--padded">
        <h2 className="section-title">Rejoindre une ligue</h2>
        <p className="muted">Un ami t'a envoyé un code ? Saisis-le ici.</p>
        <label className="field">
          Code d'invitation
          <span className="input-row">
            <input
              className="input input--code"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="Ex. K7PX2MWQ9H"
              autoComplete="off"
              autoCapitalize="characters"
              spellCheck="false"
              required
            />
            <button type="submit" className="btn" disabled={enCours}>Rejoindre</button>
          </span>
        </label>
      </form>

      <form onSubmit={creer} className="card card--padded">
        <h2 className="section-title">Créer une ligue</h2>
        <label className="field">
          Nom de la ligue
          <span className="input-row">
            <input
              className="input"
              value={nom}
              onChange={(e) => setNom(e.target.value)}
              placeholder="Ex. Les potes du foot"
              minLength={3}
              maxLength={50}
              required
            />
            <button type="submit" className="btn btn--secondary" disabled={enCours}>Créer</button>
          </span>
        </label>
      </form>
    </>
  )
}

export default LeaguesPage
