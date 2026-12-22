import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import Field from '../components/common/Field';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';

/** Settings: for now the language and "Delete my account" (Elaa's feature). */
export default function SettingsPage() {
  const { t } = useTranslation();
  const { currentUser, navigate, signOut, showToast } = useApp();
  const [password, setPassword] = useState('');
  const [confirmation, setConfirmation] = useState('');
  const [errors, setErrors] = useState({});
  const [isSending, setIsSending] = useState(false);

  if (!currentUser) {
    return (
      <div className="page">
        <EmptyState title={t('Sign in to open your settings')} message={t('Settings belong to your account.')}
          actionLabel={t('Sign in')} onAction={() => navigate('signin')} />
      </div>
    );
  }

  const submit = async (event) => {
    event.preventDefault();
    const next = {};
    if (!password) next.password = 'Enter your password.';
    if (confirmation.trim().toUpperCase() !== 'DELETE') next.confirmation = 'Type DELETE to confirm.';
    setErrors(next);
    if (Object.keys(next).length) return;
    setIsSending(true);
    try {
      await api.deleteAccount(password, confirmation.trim());
      showToast('Your account was deleted.');
      signOut();
      navigate(HOME_ROUTE);
    } catch (problem) {
      setErrors({ form: problem.errors?.password || problem.errors?.confirmation || problem.message });
      setIsSending(false);
    }
  };

  return (
    <div className="page">
      <header className="page__header"><h1 className="page__title">{t('Settings')}</h1></header>
      {currentUser.role === 'ADMIN' ? (
        <p className="muted">{t('Administrator accounts can’t be deleted here.')}</p>
      ) : (
        <section className="danger-zone" aria-labelledby="delete-title">
          <h2 id="delete-title">{t('Delete my account')}</h2>
          <p className="muted">{t('This erases your profile and removes your ideas. It cannot be undone.')}</p>
          <form className="form" onSubmit={submit} noValidate>
            {errors.form && <p className="alert alert--error" role="alert">{errors.form}</p>}
            <Field label="Password" type="password" autoComplete="current-password" value={password} onChange={setPassword} error={errors.password} />
            <Field label="Type DELETE to confirm" value={confirmation} onChange={setConfirmation} error={errors.confirmation} />
            <button type="submit" className="button button--danger" disabled={isSending}>{isSending ? t('Please wait…') : t('Delete my account')}</button>
          </form>
        </section>
      )}
    </div>
  );
}
