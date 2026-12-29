// Bright Ideas — Composant React (ResetPasswordForm) du domaine auth.
import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import { checkPassword } from '../../utils/validation';
import Field from '../common/Field';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ResetPasswordForm.
export default function ResetPasswordForm({ token, onDone }) {
  const { t } = useTranslation();
  const { navigate } = useApp();
  const [password, setPassword] = useState('');
  const [confirmation, setConfirmation] = useState('');
  const { errors, serverError, isSending, submit } = useSubmit();

  const handleSubmit = submit(
    {
      password: checkPassword(password),
      confirmation: password !== confirmation ? t('The passwords don’t match.') : '',
    },
    async () => {
      const { message } = await api.resetPassword(token, password);
      onDone(message);
    },
  );

  return (
    <>
      {!token ? (
        <p className="alert alert--error" role="alert">{t('This reset link is incomplete. Please request a new one.')}</p>
      ) : (
        <form className="form" onSubmit={handleSubmit} noValidate>
          {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
          <Field label={t('New password')} type="password" autoComplete="new-password" value={password} onChange={setPassword} placeholder={t('At least 8 characters')} error={errors.password} />
          <Field label={t('Confirm new password')} type="password" autoComplete="new-password" value={confirmation} onChange={setConfirmation} placeholder={t('Repeat your password')} error={errors.confirmation} />
          <button type="submit" className="button button--primary" disabled={isSending}>
            {isSending ? t('Please wait…') : t('Update password')}
          </button>
        </form>
      )}
      <button type="button" className="link-button" onClick={() => navigate('forgot')}>
        {t('Request a new link')}
      </button>
    </>
  );
}
