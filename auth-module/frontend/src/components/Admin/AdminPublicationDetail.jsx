import { useEffect, useRef, useState } from 'react'
import { getPublication, hidePublication, restorePublication } from '../../Data/admin.js'
import ConfirmDialog from '../ConfirmDialog/ConfirmDialog.jsx'
import form from '../Form.module.css'
import styles from './Admin.module.css'
import { VisibilityBadge, formatDate } from './AdminShared.jsx'

// Détail d'une publication et modération : masquer / rétablir, chacune avec une confirmation.
// La modération ne modifie ni le contenu ni le propriétaire de la publication.
function AdminPublicationDetail({ id, onBack, onChanged, onSignedOut }) {
  const [item, setItem] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [confirming, setConfirming] = useState(null) // null, 'hide' ou 'restore'
  const [busy, setBusy] = useState(false)
  const signedOut = useRef(onSignedOut)
  signedOut.current = onSignedOut

  useEffect(() => {
    let cancelled = false
    getPublication(id)
      .then((data) => !cancelled && setItem(data))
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
      setItem(await action(id))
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
        Back to publications
      </button>

      {error && <p className={form.error} role="alert">{error}</p>}
      {success && <p className={form.success} role="status">{success}</p>}
      {!item && !error && <p className={styles.muted}>Loading...</p>}

      {item && (
        <>
          <dl className={styles.facts}>
            <dt>Title</dt>
            <dd>{item.title}</dd>
            <dt>Author</dt>
            <dd>{item.authorName || 'Unknown author (the account no longer exists)'}</dd>
            <dt>Category</dt>
            <dd>{item.category || '-'}</dd>
            <dt>Visibility</dt>
            <dd>{item.visibility || '-'}</dd>
            <dt>Created</dt>
            <dd>{formatDate(item.createdAt)}</dd>
            <dt>Last updated</dt>
            <dd>{formatDate(item.updatedAt)}</dd>
            <dt>Moderation</dt>
            <dd><VisibilityBadge hidden={item.hidden} /></dd>
            {item.hidden && (
              <>
                <dt>Hidden on</dt>
                <dd>{formatDate(item.hiddenAt)}</dd>
              </>
            )}
          </dl>

          <p className={styles.description}>{item.description || 'No description.'}</p>

          {!item.hidden && (
            <button type="button" className={styles.dangerButton} disabled={busy} onClick={() => setConfirming('hide')}>
              Hide publication
            </button>
          )}
          {item.hidden && (
            <button type="button" className={styles.primaryButton} disabled={busy} onClick={() => setConfirming('restore')}>
              Restore publication
            </button>
          )}
        </>
      )}

      {confirming === 'hide' && item && (
        <ConfirmDialog
          title={`Hide “${item.title}”?`}
          confirmLabel="Hide publication"
          danger
          busy={busy}
          onConfirm={() => change(hidePublication, 'Publication hidden.')}
          onCancel={() => setConfirming(null)}
        >
          It will no longer be shown to members. The author keeps ownership and you can restore it at any time.
        </ConfirmDialog>
      )}
      {confirming === 'restore' && item && (
        <ConfirmDialog
          title={`Restore “${item.title}”?`}
          confirmLabel="Restore publication"
          busy={busy}
          onConfirm={() => change(restorePublication, 'Publication restored.')}
          onCancel={() => setConfirming(null)}
        >
          It will be shown to members again.
        </ConfirmDialog>
      )}
    </section>
  )
}

export default AdminPublicationDetail
