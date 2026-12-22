import { useState } from 'react'
import { deleteAccount, isDeleteWord, DELETE_WORD } from '../../Data/account.js'
import PasswordInput from '../PasswordInput/PasswordInput.jsx'
import ConfirmDialog from '../ConfirmDialog/ConfirmDialog.jsx'
import form from '../Form.module.css'
import styles from './DeleteAccount.module.css'

// Suppression de son propre compte, en trois garde-fous :
// 1. le mot de passe, 2. le mot DELETE à saisir, 3. une boîte de confirmation finale.
function DeleteAccount({ onCancel, onDeleted }) {
  const [password, setPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [confirming, setConfirming] = useState(false)
  const [busy, setBusy] = useState(false)

  function handleSubmit(e) {
    e.preventDefault()
    const newErrors = {
      password: password ? '' : 'Enter your password.',
      confirmation: isDeleteWord(confirmation) ? '' : `Type ${DELETE_WORD} to confirm.`,
    }
    setErrors(newErrors)
    setServerError('')
    if (newErrors.password || newErrors.confirmation) return
    setConfirming(true)
  }

  async function confirmDeletion() {
    setBusy(true)
    try {
      await deleteAccount(password, confirmation)
      // Le serveur a supprimé le compte et fermé la session.
      onDeleted('Your account has been deleted.')
    } catch (error) {
      setConfirming(false)
      setBusy(false)
      setErrors(error.fieldErrors || {})
      // Une erreur de champ (mot de passe faux) s'affiche sous le champ, les autres en haut.
      setServerError(Object.keys(error.fieldErrors || {}).length ? '' : error.message)
    }
  }

  return (
    <main className={styles.page}>
      <h1 className={styles.title}>Delete your account</h1>
      <p className={styles.lead}>
        Deleting your account is permanent. Please read what happens before you continue.
      </p>
      <ul className={styles.effects}>
        <li>You won’t be able to sign in with this account again.</li>
        <li>You’ll be signed out on all your devices.</li>
        <li>This can’t be undone.</li>
      </ul>

      <form className={form.form} onSubmit={handleSubmit} noValidate>
        {serverError && <p className={form.error} role="alert">{serverError}</p>}

        <PasswordInput
          id="delete-password"
          label="Your password"
          value={password}
          onChange={setPassword}
          error={errors.password}
          placeholder="Enter your password"
          autoComplete="current-password"
        />

        <div className={form.field}>
          <label htmlFor="delete-confirmation">{`Type ${DELETE_WORD} to confirm`}</label>
          <input
            id="delete-confirmation"
            type="text"
            value={confirmation}
            placeholder={DELETE_WORD}
            autoComplete="off"
            onChange={(e) => setConfirmation(e.target.value)}
          />
          {errors.confirmation && <p className={form.fieldError}>{errors.confirmation}</p>}
        </div>

        <button type="submit" className={styles.danger} disabled={busy}>
          Delete my account
        </button>
        <button type="button" className={form.secondButton} disabled={busy} onClick={onCancel}>
          Keep my account
        </button>
      </form>

      {confirming && (
        <ConfirmDialog
          title="Delete your account for good?"
          confirmLabel="Delete account"
          danger
          busy={busy}
          onConfirm={confirmDeletion}
          onCancel={() => setConfirming(false)}
        >
          This is your last chance to change your mind. Your account will be deleted right away.
        </ConfirmDialog>
      )}
    </main>
  )
}

export default DeleteAccount
