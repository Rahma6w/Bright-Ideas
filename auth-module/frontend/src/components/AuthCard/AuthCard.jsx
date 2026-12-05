import styles from './AuthCard.module.css'

function AuthCard({ page, goTo, children }) {
  return (
    <section className={styles.card}>
      <h2 className={styles.title}>Your next chapter starts here.</h2>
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
