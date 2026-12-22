import styles from './AuthCard.module.css'

function AuthCard({ page, goTo, children }) {
  return (
    <section className={styles.card}>
      {/* Deux titres, un seul visible : le CSS choisit selon la largeur de l'écran */}
      <h2 className={styles.title}>
        <span className={styles.desktopTitle}>Your next chapter starts here.</span>
        <span className={styles.mobileTitle}>Good ideas start here.</span>
      </h2>
      <p className={styles.description}>Join a workshop full of possibilities.</p>

      <nav className={styles.tabs}>
        <button
          type="button"
          className={page === 'login' ? styles.active : ''}
          onClick={() => goTo('login')}
        >
          Sign in
        </button>
        <button
          type="button"
          className={page === 'register' ? styles.active : ''}
          onClick={() => goTo('register')}
        >
          Create account
        </button>
      </nav>

      {children}

      <p className={styles.terms}>
        By continuing, you agree to our{' '}
        <button type="button" onClick={() => goTo('terms')}>Terms of Service</button> and{' '}
        <button type="button" onClick={() => goTo('guidelines')}>Community Guidelines</button>.
      </p>
    </section>
  )
}

export default AuthCard
