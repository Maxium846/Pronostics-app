import { Link } from 'react-router-dom'
import { initiales } from '../utils/format'
import { IconChevronRight } from './Icons'

// Une ligue dans une liste : pastille d'initiales, nom, ligne d'information, flèche.
function LeagueCard({ league, meta, highlighted = false }) {
  return (
    <Link to={`/ligues/${league.id}`} className="list-card">
      <span className={`badge${highlighted ? ' badge--strong' : ''}`} aria-hidden="true">
        {initiales(league.name)}
      </span>
      <span className="list-card__body">
        <span className="list-card__title">{league.name}</span>
        {meta && <span className="list-card__meta">{meta}</span>}
      </span>
      <IconChevronRight />
    </Link>
  )
}

export default LeagueCard
