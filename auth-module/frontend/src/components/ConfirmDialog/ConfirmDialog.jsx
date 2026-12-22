import { useEffect, useRef } from 'react'
import styles from './ConfirmDialog.module.css'

// Boîte de confirmation réutilisable (suspension d'un compte, suppression de son compte).
// Le focus démarre sur « Cancel » : une validation accidentelle avec Entrée n'a pas d'effet.
function ConfirmDialog({ title, children, confirmLabel, danger = false, busy = false, onConfirm, onCancel }) {
  const cancelRef = useRef(null)
  const confirmRef = useRef(null)

  useEffect(() => {
    cancelRef.current?.focus()
  }, [])

  useEffect(() => {
    function onKeyDown(event) {
      if (event.key === 'Escape' && !busy) {
        onCancel()
      }
      // Le focus reste dans la boîte : Tab alterne entre les deux boutons.
      if (event.key === 'Tab') {
        const first = cancelRef.current
        const last = confirmRef.current
        if (event.shiftKey && document.activeElement === first) {
          event.preventDefault()
          last.focus()
        } else if (!event.shiftKey && document.activeElement === last) {
          event.preventDefault()
          first.focus()
        }
      }
    }
    document.addEventListener('keydown', onKeyDown)
    return () => document.removeEventListener('keydown', onKeyDown)
  }, [busy, onCancel])

  return (
    <div
      className={styles.overlay}
      onMouseDown={(event) => {
        if (event.target === event.currentTarget && !busy) onCancel()
      }}
    >
      <div
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="confirm-title"
        aria-describedby="confirm-text"
        className={styles.dialog}
      >
        <h2 id="confirm-title" className={styles.title}>{title}</h2>
        <div id="confirm-text" className={styles.text}>{children}</div>
        <div className={styles.actions}>
          <button type="button" ref={cancelRef} disabled={busy} onClick={onCancel}>
            Cancel
          </button>
          <button
            type="button"
            ref={confirmRef}
            className={danger ? styles.danger : styles.confirm}
            disabled={busy}
            onClick={onConfirm}
          >
            {busy ? 'Please wait...' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  )
}

export default ConfirmDialog
