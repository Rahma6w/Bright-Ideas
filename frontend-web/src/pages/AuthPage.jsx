// Bright Ideas — Page React (AuthPage) représentant un écran principal de l'interface Web.
import { useState } from 'react';
import AuthCard from '../components/auth/AuthCard';
import ForgotPasswordForm from '../components/auth/ForgotPasswordForm';
import LoginForm from '../components/auth/LoginForm';
import Presentation from '../components/auth/Presentation';
import RegisterForm from '../components/auth/RegisterForm';
import ResetPasswordForm from '../components/auth/ResetPasswordForm';
import { useApp } from '../context/AppContext';
import { useTranslation } from 'react-i18next';

/** Sign in, registration and password reset. */
export default function AuthPage() {
  const { t } = useTranslation();
  const { route, query, navigate, signOut } = useApp();
  const [notice, setNotice] = useState('');

  if (route === 'terms') {
    return (
      <main className="auth-legal">
        <h1>{t('Terms of Service and Community Guidelines')}</h1>
        <p>{t('This text has not been published yet.')}</p>
        <button type="button" className="button button--secondary" onClick={() => navigate('signin')}>
          Back
        </button>
      </main>
    );
  }

  // Gestionnaire finishReset.
  const finishReset = (message) => {
    setNotice(message);
    // Old tokens stop working after a password change. This also removes the link's token from the address bar.
    signOut();
  };

  return (
    <main className="auth-page">
      <Presentation />
      <AuthCard>
        {route === 'register' && <RegisterForm />}
        {route === 'forgot' && <ForgotPasswordForm />}
        {route === 'reset-password' && <ResetPasswordForm token={query.get('token')} onDone={finishReset} />}
        {!['register', 'forgot', 'reset-password'].includes(route) && <LoginForm notice={notice} />}
      </AuthCard>
    </main>
  );
}
