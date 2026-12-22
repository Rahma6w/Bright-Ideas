import styles from './Admin.module.css'

const STATUS_LABEL = { ACTIVE: 'Active', SUSPENDED: 'Suspended' }

export function formatDate(value) {
  return value ? new Date(value).toLocaleDateString('en-GB') : '-'
}

// Pastille d'état d'un compte : « Active » (vert) ou « Suspended » (rouge).
export function StatusBadge({ status }) {
  const style = status === 'SUSPENDED' ? styles.suspended : styles.active
  return <span className={`${styles.badge} ${style}`}>{STATUS_LABEL[status] || status}</span>
}

// Pastille d'état d'une publication : « Visible » (vert) ou « Hidden » (rouge).
export function VisibilityBadge({ hidden }) {
  return (
    <span className={`${styles.badge} ${hidden ? styles.suspended : styles.active}`}>
      {hidden ? 'Hidden' : 'Visible'}
    </span>
  )
}
