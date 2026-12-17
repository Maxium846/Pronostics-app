import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './auth/ProtectedRoute'
import AppLayout from './components/AppLayout'
import HomePage from './pages/HomePage'
import LeagueDetailsPage from './pages/LeagueDetailsPage'
import LeaguesPage from './pages/LeaguesPage'
import LoginPage from './pages/LoginPage'
import ProfilePage from './pages/ProfilePage'
import RegisterPage from './pages/RegisterPage'

function App() {
  return (
    <Routes>
      {/* Pages publiques */}
      <Route path="/connexion" element={<LoginPage />} />
      <Route path="/inscription" element={<RegisterPage />} />

      {/* Pages connectées : toutes partagent la coquille AppLayout (en-tête + navigation) */}
      <Route
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<HomePage />} />
        <Route path="ligues" element={<LeaguesPage />} />
        <Route path="ligues/:leagueId" element={<LeagueDetailsPage />} />
        <Route path="profil" element={<ProfilePage />} />
      </Route>

      {/* Toute autre adresse renvoie vers l'accueil */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App
