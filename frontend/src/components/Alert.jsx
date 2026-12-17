import { IconAlert, IconCheck } from './Icons'

// Message de succès, d'erreur ou d'avertissement.
// role="alert" fait lire immédiatement les erreurs par les lecteurs d'écran.
function Alert({ type = 'error', children }) {
  return (
    <div className={`alert alert--${type}`} role={type === 'error' ? 'alert' : 'status'}>
      {type === 'success' ? <IconCheck /> : <IconAlert />}
      <span>{children}</span>
    </div>
  )
}

export default Alert
