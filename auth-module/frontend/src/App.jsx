import { useCallback, useEffect, useState } from 'react'
import { get } from './Data/api.js'
import Presentation from './components/Presentation/Presentation.jsx'
import AuthCard from './components/AuthCard/AuthCard.jsx'
import Login from './components/Login/Login.jsx'
import Register from './components/Register/Register.jsx'
import ForgotPassword from './components/ForgotPassword/ForgotPassword.jsx'
import ResetPassword from './components/ResetPassword/ResetPassword.jsx'
import Home from './components/Home/Home.jsx'
import Legal from './components/Legal/Legal.jsx'
import DeleteAccount from './components/DeleteAccount/DeleteAccount.jsx'
import './App.css'

// Le lien reçu par e-mail ouvre /reset-password#token=...
const resetToken = window.location.pathname === '/reset-password'
  ? new URLSearchParams(window.location.hash.slice(1)).get('token')
  : null

function App() {
  const [page, setPage] = useState(window.location.pathname === '/reset-password' ? 'reset' : 'login')
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [message, setMessage] = useState('')
  const [email, setEmail] = useState('')
  // Zone ouverte en plus du parcours de connexion : 'delete-account' ou aucune.
  const [area, setArea] = useState(null)

  // Au démarrage : est-ce qu'une session est déjà ouverte ?
  useEffect(() => {
    get('/api/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))

    // On retire le token de la barre d'adresse
    if (window.location.pathname === '/reset-password') {
      window.history.replaceState(null, '', '/')
    }
  }, [])

  function goTo(newPage, newMessage = '', newEmail = '') {
    setPage(newPage)
    setMessage(newMessage)
    setEmail(newEmail)
  }

  const closeArea = useCallback(() => setArea(null), [])

  function handleConnected(connectedUser) {
    setUser(connectedUser)
    goTo('login')
  }

  if (loading) return <p className="loading">Loading...</p>

  if (page === 'terms') return <Legal title="Terms of Service" onBack={() => goTo('login')} />
  if (page === 'guidelines') return <Legal title="Community Guidelines" onBack={() => goTo('login')} />

  if (user?.role === 'MEMBER' && area === 'delete-account') {
    return (
      <DeleteAccount
        onCancel={closeArea}
        onDeleted={(text) => {
          // Le serveur a fermé la session : on repart de l'écran de connexion.
          setUser(null)
          setArea(null)
          goTo('login', text)
        }}
      />
    )
  }

  if (user && page !== 'reset') {
    return (
      <Home
        user={user}
        onNavigate={setArea}
        onLeave={(nextPage) => {
          setUser(null)
          goTo(nextPage)
        }}
      />
    )
  }

  return (
    <main className="auth-page">
      <Presentation />
      <AuthCard page={page} goTo={goTo}>
        {page === 'login' && (
          <Login message={message} defaultEmail={email} goTo={goTo} onConnected={handleConnected} />
        )}
        {page === 'register' && <Register goTo={goTo} />}
        {page === 'forgot' && <ForgotPassword goTo={goTo} />}
        {page === 'reset' && (
          <ResetPassword
            token={resetToken}
            goTo={goTo}
            onSuccess={(text) => {
              setUser(null)
              goTo('login', text)
            }}
          />
        )}
      </AuthCard>
    </main>
  )
}

export default App
