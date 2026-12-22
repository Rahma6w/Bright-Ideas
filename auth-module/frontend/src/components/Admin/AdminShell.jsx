import { post } from '../../Data/api.js'
import styles from './Admin.module.css'

const SECTIONS = [
  ['home', 'Overview'],
  ['users', 'Users'],
  ['publications', 'Publications'],
]

// Cadre commun des pages d'administration : titre, navigation, retour à l'application, déconnexion.
function AdminShell({ admin, section, onSection, onExit, onSignedOut, children }) {
  async function signOut() {
    try {
      await post('/api/auth/logout')
    } catch {
      // La session sera de toute façon abandonnée côté navigateur.
    }
    onSignedOut()
  }

  return (
    <main className={styles.page}>
      <header className={styles.header}>
        <div>
          <h1>Administration</h1>
          <p className={styles.muted}>Signed in as {admin.fullName}</p>
        </div>
        <div className={styles.headerActions}>
          <button type="button" className={styles.small} onClick={onExit}>Back to the app</button>
          <button type="button" className={styles.small} onClick={signOut}>Sign out</button>
        </div>
      </header>

      <nav className={styles.tabs} aria-label="Administration sections">
        {SECTIONS.map(([key, label]) => (
          <button
            key={key}
            type="button"
            className={`${styles.tab} ${section === key ? styles.tabActive : ''}`}
            aria-current={section === key ? 'page' : undefined}
            onClick={() => onSection(key)}
          >
            {label}
          </button>
        ))}
      </nav>

      {children}
    </main>
  )
}

export default AdminShell
