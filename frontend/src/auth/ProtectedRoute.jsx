import { Navigate } from 'react-router-dom'
import { getToken } from './token'

// Sans jeton, inutile d'afficher la page : on envoie vers la connexion.
// Ce n'est qu'un confort : la vraie protection est côté serveur (401 sans jeton valide).
function ProtectedRoute({ children }) {
  return getToken() ? children : <Navigate to="/connexion" replace />
}

export default ProtectedRoute
