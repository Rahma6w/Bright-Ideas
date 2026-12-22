import { useState } from 'react'
import { post } from '../../Data/api.js'
import { checkEmail } from '../../Data/validation.js'
import PasswordInput from '../PasswordInput/PasswordInput.jsx'
import form from '../Form.module.css'
import styles from './Admin.module.css'

// Page de connexion de l'administration (adresse /admin).
// Elle utilise la connexion existante (/api/auth/login) : le serveur renvoie le rôle du compte.
// Un compte qui n'est pas ADMIN est aussitôt déconnecté. L'accès aux routes /api/admin reste
// de toute façon refusé par le serveur : cette vérification sert seulement au message affiché.
function AdminLogin({ onConnected, onBack }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    const newErrors = {
      email: checkEmail(email),
      password: password ? '' : 'Enter your password.',
    }
    setErrors(newErrors)
    if (newErrors.email || newErrors.password) return

    setLoading(true)
    setServerError('')
    try {
      const user = await post('/api/auth/login', { email, password })
      if (user.role !== 'ADMIN') {
        await post('/api/auth/logout').catch(() => {})
        setServerError('This account does not have administrator access.')
        setLoading(false)
        return
      }
      onConnected(user)
    } catch (error) {
      setServerError(error.message)
      setLoading(false)
    }
  }

  return (
    <main className={styles.loginCard}>
      <h1>Administration</h1>
      <p className={styles.muted}>Sign in with an administrator account.</p>

      <form className={form.form} onSubmit={handleSubmit} noValidate>
        {serverError && <p className={form.error} role="alert">{serverError}</p>}

        <div className={form.field}>
          <label htmlFor="admin-email">Email</label>
          <input
            id="admin-email"
            type="email"
            value={email}
            autoComplete="email"
            onChange={(e) => setEmail(e.target.value)}
          />
          {errors.email && <p className={form.fieldError}>{errors.email}</p>}
        </div>

        <PasswordInput
          id="admin-password"
          label="Password"
          value={password}
          onChange={setPassword}
          error={errors.password}
          autoComplete="current-password"
        />

        <button type="submit" className={form.button} disabled={loading}>
          {loading ? 'Please wait...' : 'Sign in'}
        </button>
        <button type="button" className={form.secondButton} disabled={loading} onClick={onBack}>
          Back to the app
        </button>
      </form>
    </main>
  )
}

export default AdminLogin
