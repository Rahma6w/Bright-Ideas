import { useState } from 'react'
import { get, post } from '../../Data/api.js'
import form from '../Form.module.css'
import styles from './Home.module.css'

// Page provisoire, à remplacer par la page d'accueil de l'équipe
function Home({ user, onLeave, onNavigate }) {
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const isGuest = user.role === 'GUEST'

  // Route réservée aux membres : un invité reçoit une erreur
  async function openMemberArea() {
    setError('')
    try {
      const account = await get('/api/account')
      setSuccess('Member since ' + new Date(account.memberSince).toLocaleDateString('en-GB'))
    } catch (err) {
      setError(err.message)
    }
  }

  async function logout(nextPage) {
    try {
      await post('/api/auth/logout')
      onLeave(nextPage)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <main className={styles.home}>
      <h1>{isGuest ? 'You’re exploring as a guest' : `Welcome, ${user.fullName}`}</h1>
      <p>{isGuest ? 'Create an account to access member features.' : user.email}</p>

      {error && <p className={form.error}>{error}</p>}
      {success && <p className={form.success}>{success}</p>}

      <button type="button" className={form.button} onClick={openMemberArea}>
        Open member area
      </button>
      {user.role === 'MEMBER' && (
        <button type="button" className={form.secondButton} onClick={() => onNavigate('delete-account')}>
          Delete my account
        </button>
      )}
      {isGuest && (
        <button type="button" className={form.secondButton} onClick={() => logout('register')}>
          Create account
        </button>
      )}
      <button type="button" className={form.secondButton} onClick={() => logout('login')}>
        {isGuest ? 'Leave guest mode' : 'Sign out'}
      </button>
    </main>
  )
}

export default Home
