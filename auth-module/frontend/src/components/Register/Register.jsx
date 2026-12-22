import { useState } from 'react'
import { post } from '../../Data/api.js'
import { checkEmail, checkPassword } from '../../Data/validation.js'
import PasswordInput from '../PasswordInput/PasswordInput.jsx'
import form from '../Form.module.css'

function Register({ goTo }) {
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    const newErrors = {
      fullName: fullName.trim().length < 2 ? 'Enter your full name.' : '',
      email: checkEmail(email),
      password: checkPassword(password),
      confirmation: password !== confirmation ? "The passwords don't match." : '',
    }
    setErrors(newErrors)
    setServerError('')
    if (Object.values(newErrors).some(Boolean)) return

    setLoading(true)
    try {
      const data = await post('/api/auth/register', { fullName, email, password })
      goTo('login', data.message, email.trim())
    } catch (error) {
      const fieldErrors = error.fieldErrors || {}
      setErrors(fieldErrors)
      if (Object.keys(fieldErrors).length === 0) setServerError(error.message)
      setLoading(false)
    }
  }

  return (
    <form className={form.form} onSubmit={handleSubmit} noValidate>
      {serverError && <p className={form.error}>{serverError}</p>}

      <div className={form.field}>
        <label htmlFor="fullName">Full name</label>
        <input
          id="fullName"
          type="text"
          maxLength="100"
          value={fullName}
          placeholder="Your full name"
          autoComplete="name"
          onChange={(e) => setFullName(e.target.value)}
        />
        {errors.fullName && <p className={form.fieldError}>{errors.fullName}</p>}
      </div>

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
        placeholder="At least 8 characters"
        autoComplete="new-password"
      />

      <PasswordInput
        id="confirmation"
        label="Confirm password"
        value={confirmation}
        onChange={setConfirmation}
        error={errors.confirmation}
        placeholder="Repeat your password"
        autoComplete="new-password"
      />

      <button type="submit" className={form.button} disabled={loading}>
        {loading ? 'Please wait...' : 'Create account'}
      </button>
    </form>
  )
}

export default Register
