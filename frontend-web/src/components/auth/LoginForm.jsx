// Bright Ideas — Composant React (LoginForm) du domaine auth.
import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import { checkEmail } from '../../utils/validation';
import Field from '../common/Field';
import { useTranslation } from 'react-i18next';

// Fonction / Composant LoginForm.
export default function LoginForm({ notice }) {
  const { t } = useTranslation();
  const { signIn, enterAsGuest, navigate } = useApp();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const { errors, serverError, isSending, submit } = useSubmit();

  const handleSubmit = submit(
    { email: checkEmail(email), password: password ? '' : t('Enter your password.') },
    async () => signIn(await api.login({ email: email.trim(), password })),
  );

  return (
    <>
      <form className="form" onSubmit={handleSubmit} noValidate>
        {notice && !serverError && <p className="alert alert--success" role="status">{notice}</p>}
        {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
        <Field label={t('Email')} type="email" autoComplete="email" value={email} onChange={setEmail} placeholder={t('you@example.com')} error={errors.email} />
        <Field label={t('Password')} type="password" autoComplete="current-password" value={password} onChange={setPassword} placeholder={t('Enter your password')} error={errors.password} />
        <button type="button" className="link-button" onClick={() => navigate('forgot')}>
          {t('Forgot password?')}
        </button>
        <button type="submit" className="button button--primary" disabled={isSending}>
          {isSending ? t('Please wait…') : t('Sign in')}
        </button>
      </form>

      <p className="auth-card__separator">{t('or keep exploring')}</p>
      <button type="button" className="button button--secondary auth-card__guest" onClick={enterAsGuest}>
        {t('Enter without an account')}
      </button>
    </>
  );
}
