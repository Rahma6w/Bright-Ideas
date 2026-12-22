import { useState } from 'react'
import { post } from '../../Data/api.js'
import { checkEmail } from '../../Data/validation.js'
import form from '../Form.module.css'

function ForgotPassword({ goTo }) {
  const [email, setEmail] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    const emailError = checkEmail(email)
    setError(emailError)
    if (emailError) return

    setLoading(true)
    try {
      const data = await post('/api/auth/forgot-password', { email: email.trim() })
      setSuccess(data.message)
    } catch (err) {
      setError(err.message)
    }
    setLoading(false)
  }

  return (
    <>
      {success ? (
        <p className={form.success}>{success}</p>
      ) : (
        <form className={form.form} onSubmit={handleSubmit} noValidate>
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
            {error && <p className={form.fieldError}>{error}</p>}
          </div>
          <button type="submit" className={form.button} disabled={loading}>
            {loading ? 'Please wait...' : 'Send reset link'}
          </button>
        </form>
      )}
      <button type="button" className={`${form.link} ${form.backLink}`} onClick={() => goTo('login')}>
        Back to sign in
      </button>
    </>
  )
}

export default ForgotPassword
