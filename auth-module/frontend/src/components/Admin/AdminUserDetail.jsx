import { useEffect, useRef, useState } from 'react'
import { getUser, reactivateUser, suspendUser } from '../../Data/admin.js'
import ConfirmDialog from '../ConfirmDialog/ConfirmDialog.jsx'
import form from '../Form.module.css'
import styles from './Admin.module.css'
import { StatusBadge, formatDate } from './AdminShared.jsx'

// Détail d'un compte et actions de suspension / réactivation, chacune avec une confirmation.
// Seuls les comptes membres se suspendent : le serveur refuse aussi les comptes administrateur.
function AdminUserDetail({ id, onBack, onChanged, onSignedOut }) {
  const [user, setUser] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [confirming, setConfirming] = useState(null) // null, 'suspend' ou 'reactivate'
  const [busy, setBusy] = useState(false)
  const signedOut = useRef(onSignedOut)
  signedOut.current = onSignedOut

  useEffect(() => {
    let cancelled = false
    getUser(id)
      .then((data) => !cancelled && setUser(data))
      .catch((err) => {
        if (cancelled) return
        if (err.status === 401 || err.status === 403) signedOut.current()
        else setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [id])

  async function change(action, message) {
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      setUser(await action(id))
      setSuccess(message)
      onChanged()
    } catch (err) {
      if (err.status === 401 || err.status === 403) {
        signedOut.current()
        return
      }
      setError(err.message)
    } finally {
      setBusy(false)
      setConfirming(null)
    }
  }

  return (
    <section className={styles.detail}>
      <button type="button" className={`${styles.small} ${styles.backButton}`} onClick={onBack}>
        Back to users
      </button>

      {error && <p className={form.error} role="alert">{error}</p>}
      {success && <p className={form.success} role="status">{success}</p>}
      {!user && !error && <p className={styles.muted}>Loading...</p>}

      {user && (
        <>
          <dl className={styles.facts}>
            <dt>Name</dt>
            <dd>{user.fullName}</dd>
            <dt>Email</dt>
            <dd>{user.email}</dd>
            <dt>Role</dt>
            <dd>{user.role === 'ADMIN' ? 'Administrator' : 'Member'}</dd>
            <dt>Status</dt>
            <dd><StatusBadge status={user.status} /></dd>
            <dt>Joined</dt>
            <dd>{formatDate(user.createdAt)}</dd>
            <dt>Last updated</dt>
            <dd>{formatDate(user.updatedAt)}</dd>
            {user.suspendedAt && (
              <>
                <dt>Suspended on</dt>
                <dd>{formatDate(user.suspendedAt)}</dd>
              </>
            )}
          </dl>

          {user.role !== 'MEMBER' && (
            <p className={styles.muted}>Administrator accounts can’t be suspended here.</p>
          )}
          {user.role === 'MEMBER' && user.status === 'ACTIVE' && (
            <button type="button" className={styles.dangerButton} disabled={busy} onClick={() => setConfirming('suspend')}>
              Suspend account
            </button>
          )}
          {user.role === 'MEMBER' && user.status === 'SUSPENDED' && (
            <button type="button" className={styles.primaryButton} disabled={busy} onClick={() => setConfirming('reactivate')}>
              Reactivate account
            </button>
          )}
        </>
      )}

      {confirming === 'suspend' && user && (
        <ConfirmDialog
          title={`Suspend ${user.fullName}?`}
          confirmLabel="Suspend account"
          danger
          busy={busy}
          onConfirm={() => change(suspendUser, 'Account suspended.')}
          onCancel={() => setConfirming(null)}
        >
          They will be signed out right away and won’t be able to sign in until you reactivate the account.
        </ConfirmDialog>
      )}
      {confirming === 'reactivate' && user && (
        <ConfirmDialog
          title={`Reactivate ${user.fullName}?`}
          confirmLabel="Reactivate account"
          busy={busy}
          onConfirm={() => change(reactivateUser, 'Account reactivated.')}
          onCancel={() => setConfirming(null)}
        >
          They will be able to sign in again.
        </ConfirmDialog>
      )}
    </section>
  )
}

export default AdminUserDetail
