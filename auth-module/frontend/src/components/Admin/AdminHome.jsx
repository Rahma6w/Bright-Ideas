import styles from './Admin.module.css'

// Page d'accueil de l'administration : deux accès. Les statistiques et le tableau de bord
// appartiennent à un autre module (Rahma) et se brancheront ici.
function AdminHome({ onSection }) {
  return (
    <div className={styles.homeGrid}>
      <button type="button" className={styles.homeCard} onClick={() => onSection('users')}>
        <strong>Users</strong>
        <span>Search accounts, see their details, suspend or reactivate them.</span>
      </button>
      <button type="button" className={styles.homeCard} onClick={() => onSection('publications')}>
        <strong>Publications</strong>
        <span>Review ideas, hide the ones that break the rules, restore them later.</span>
      </button>
    </div>
  )
}

export default AdminHome
