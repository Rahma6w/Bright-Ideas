import { useState } from 'react'
import { post } from '../../Data/api.js'
import { checkEmail } from '../../Data/validation.js'
import PasswordInput from '../PasswordInput/PasswordInput.jsx'
import form from '../Form.module.css'

function Login({ message, defaultEmail, goTo, onConnected }) {
  const [email, setEmail] = useState(defaultEmail)
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)

  async function connect(path, body) {
    setLoading(true)
    setServerError('')
    try {
      const user = await post(path, body)
      onConnected(user)
    } catch (error) {
      setServerError(error.message)
      setLoading(false)
    }
  }

  function handleSubmit(e) {
    e.preventDefault()
    const newErrors = {
      email: checkEmail(email),
      password: password ? '' : 'Enter your password.',
    }
    setErrors(newErrors)
    if (newErrors.email || newErrors.password) return

    connect('/api/auth/login', { email, password })
  }

  return (
    <>
      <form className={form.form} onSubmit={handleSubmit} noValidate>
        {message && !serverError && <p className={form.success}>{message}</p>}
        {serverError && <p className={form.error}>{serverError}</p>}

        <div className={form.field}>
          <label htmlFor="email">Email</label>
          <input
            id="email"
            type="email"
            value={email}
            placeholder="you@example.com"
            autoComplete="email"
            onChange={(e) => setEmail(e.target.value)}
          />
          {errors.email && <p className={form.fieldError}>{errors.email}</p>}
        </div>

        <PasswordInput
          id="password"
          label="Password"
          value={password}
          onChange={setPassword}
          error={errors.password}
          placeholder="Enter your password"
          autoComplete="current-password"
        />

        <button type="button" className={form.link} onClick={() => goTo('forgot')}>
          Forgot password?
        </button>

        <button type="submit" className={form.button} disabled={loading}>
          {loading ? 'Please wait...' : 'Sign in'}
        </button>
      </form>

      <p className={form.separator}>or keep exploring</p>

      <button
        type="button"
        className={form.secondButton}
        disabled={loading}
        onClick={() => connect('/api/auth/guest')}
      >
        Enter without an account
      </button>
    </>
  )
}

export default Login
