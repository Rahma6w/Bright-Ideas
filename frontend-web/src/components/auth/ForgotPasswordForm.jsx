// Bright Ideas — Composant React (ForgotPasswordForm) du domaine auth.
import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import { checkEmail } from '../../utils/validation';
import Field from '../common/Field';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ForgotPasswordForm.
export default function ForgotPasswordForm() {
  const { t } = useTranslation();
  const { navigate } = useApp();
  const [email, setEmail] = useState('');
  const [success, setSuccess] = useState('');
  const { errors, serverError, isSending, submit } = useSubmit();

  const handleSubmit = submit({ email: checkEmail(email) }, async () => {
    const { message } = await api.forgotPassword(email.trim());
    setSuccess(message);
  });

  return (
    <>
      {success ? (
        <p className="alert alert--success" role="status">{success}</p>
      ) : (
        <form className="form" onSubmit={handleSubmit} noValidate>
          {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
          <Field label={t('Email')} type="email" autoComplete="email" value={email} onChange={setEmail} placeholder={t('you@example.com')} error={errors.email} />
          <button type="submit" className="button button--primary" disabled={isSending}>
            {isSending ? t('Please wait…') : t('Send reset link')}
          </button>
        </form>
      )}
      <button type="button" className="link-button" onClick={() => navigate('signin')}>
        {t('Back to sign in')}
      </button>
    </>
  );
}
