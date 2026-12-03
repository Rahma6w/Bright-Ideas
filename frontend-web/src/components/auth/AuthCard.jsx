import { useApp } from '../../context/AppContext';

export default function AuthCard({ children }) {
  const { route, navigate } = useApp();
  const tab = route === 'register' ? 'register' : route === 'forgot' || route === 'reset-password' ? null : 'signin';

  return (
    <section className="auth-card">
      <h2 className="auth-card__title">Your next chapter starts here.</h2>
      <p className="auth-card__description">Join a workshop full of possibilities.</p>

      <nav className="auth-card__tabs" aria-label="Account">
        {[['signin', 'Sign in'], ['register', 'Create account']].map(([id, label]) => (
          <button
            key={id}
            type="button"
            className={`pill ${tab === id ? 'is-active' : ''}`}
            aria-current={tab === id ? 'page' : undefined}
            onClick={() => navigate(id)}
          >
            {label}
          </button>
        ))}
      </nav>

      {children}

      <p className="auth-card__terms">
        By continuing, you agree to our{' '}
        <button type="button" className="link-button" onClick={() => navigate('terms')}>
          Terms of Service and Community Guidelines
        </button>
        .
      </p>
    </section>
  );
}
