import { useState } from 'react'
import { post } from '../../Data/api.js'
import { checkPassword } from '../../Data/validation.js'
import PasswordInput from '../PasswordInput/PasswordInput.jsx'
import form from '../Form.module.css'

function ResetPassword({ token, goTo, onSuccess }) {
  const [password, setPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    const newErrors = {
      password: checkPassword(password),
      confirmation: password !== confirmation ? "The passwords don't match." : '',
    }
    setErrors(newErrors)
    setServerError('')
    if (newErrors.password || newErrors.confirmation) return

    setLoading(true)
    try {
      const data = await post('/api/auth/reset-password', { token, password })
      onSuccess(data.message)
    } catch (error) {
      setServerError(error.message)
      setLoading(false)
    }
  }

  return (
    <>
      {!token ? (
        <p className={form.error}>This reset link is incomplete. Please request a new one.</p>
      ) : (
        <form className={form.form} onSubmit={handleSubmit} noValidate>
          {serverError && <p className={form.error}>{serverError}</p>}
          <PasswordInput
            id="newPassword"
            label="New password"
            value={password}
            onChange={setPassword}
            error={errors.password}
            placeholder="At least 8 characters"
            autoComplete="new-password"
          />
          <PasswordInput
            id="confirmNewPassword"
            label="Confirm new password"
            value={confirmation}
            onChange={setConfirmation}
            error={errors.confirmation}
            placeholder="Repeat your password"
            autoComplete="new-password"
          />
          <button type="submit" className={form.button} disabled={loading}>
            {loading ? 'Please wait...' : 'Update password'}
          </button>
        </form>
      )}
      <button type="button" className={`${form.link} ${form.backLink}`} onClick={() => goTo('forgot')}>
        Request a new link
      </button>
    </>
  )
}

export default ResetPassword
