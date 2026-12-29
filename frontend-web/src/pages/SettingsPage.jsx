// Bright Ideas — Page React (SettingsPage) représentant un écran principal de l'interface Web.
import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import Field from '../components/common/Field';
import { HOME_ROUTE, PROFILE_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';

/** Settings: your account details, a new password, a copy of your data, signing out, and deleting the account. */
export default function SettingsPage() {
  const { t } = useTranslation();
  const { currentUser, navigate, signOut, showToast } = useApp();

  if (!currentUser) {
    return (
      <div className="page">
        <EmptyState title={t('Sign in to open your settings')} message={t('Settings belong to your account.')}
          actionLabel={t('Sign in')} onAction={() => navigate('signin')} />
      </div>
    );
  }

  // Gestionnaire exportData.
  const exportData = async () => {
    try {
      const ideas = await api.getMyPosts();
      const copy = { exportedAt: new Date().toISOString(), account: currentUser, ideas };
      const url = URL.createObjectURL(new Blob([JSON.stringify(copy, null, 2)], { type: 'application/json' }));
      const link = document.createElement('a');
      link.href = url;
      link.download = 'my-bright-ideas-data.json';
      link.click();
      URL.revokeObjectURL(url);
    } catch (problem) {
      showToast(problem.message);
    }
  };

  return (
    <div className="page">
      <header className="page__header"><h1 className="page__title">{t('Settings')}</h1></header>
      <div className="settings-grid">
        <section className="card settings-card" aria-labelledby="account-title">
          <h2 id="account-title">{t('Your account')}</h2>
          <dl className="settings-facts">
            <dt>{t('Name')}</dt><dd>{currentUser.name}</dd>
            <dt>{t('Username')}</dt><dd>@{currentUser.username}</dd>
            <dt>{t('Email')}</dt><dd>{currentUser.email}</dd>
          </dl>
          <div className="settings-actions">
            <button type="button" className="button button--secondary" onClick={() => navigate(PROFILE_ROUTE)}>{t('Edit profile')}</button>
          </div>
        </section>

        <PasswordForm onChanged={() => { showToast('Password changed. Please sign in again.'); signOut(); navigate('signin'); }} />

        <section className="card settings-card" aria-labelledby="data-title">
          <h2 id="data-title">{t('Your data')}</h2>
          <p className="muted">{t('Download a copy of your account details and your ideas as a file.')}</p>
          <div className="settings-actions">
            <button type="button" className="button button--secondary" onClick={exportData}>{t('Download my data')}</button>
            <button type="button" className="button button--secondary" onClick={() => { signOut(); navigate(HOME_ROUTE); }}>{t('Sign out')}</button>
          </div>
        </section>

        {currentUser.role === 'ADMIN' ? (
          <p className="muted">{t('Administrator accounts can’t be deleted here.')}</p>
        ) : (
          <DeleteForm onDeleted={() => { showToast('Your account was deleted.'); signOut(); navigate(HOME_ROUTE); }} />
        )}
      </div>
    </div>
  );
}

// Fonction / Composant PasswordForm.
function PasswordForm({ onChanged }) {
  const { t } = useTranslation();
  const [current, setCurrent] = useState('');
  const [next, setNext] = useState('');
  const [again, setAgain] = useState('');
  const [errors, setErrors] = useState({});
  const [isSending, setIsSending] = useState(false);

  // Gestionnaire submit.
  const submit = async (event) => {
    event.preventDefault();
    const found = {};
    if (!current) found.current = 'Enter your current password.';
    if (next.length < 8) found.next = 'Use at least 8 characters.';
    if (again !== next) found.again = 'The two passwords are not the same.';
    setErrors(found);
    if (Object.keys(found).length) return;
    setIsSending(true);
    try {
      await api.changePassword(current, next);
      onChanged();
    } catch (problem) {
      setErrors({ form: problem.errors?.newPassword || problem.errors?.currentPassword || problem.message });
      setIsSending(false);
    }
  };

  return (
    <section className="card settings-card" aria-labelledby="password-title">
      <h2 id="password-title">{t('Change password')}</h2>
      <form className="form" onSubmit={submit} noValidate>
        {errors.form && <p className="alert alert--error" role="alert">{errors.form}</p>}
        <Field label="Current password" type="password" autoComplete="current-password" value={current} onChange={setCurrent} error={errors.current} />
        <Field label="New password" type="password" autoComplete="new-password" value={next} onChange={setNext} error={errors.next} />
        <Field label="Confirm the new password" type="password" autoComplete="new-password" value={again} onChange={setAgain} error={errors.again} />
        <button type="submit" className="button button--primary" disabled={isSending}>{isSending ? t('Please wait…') : t('Change password')}</button>
      </form>
    </section>
  );
}

// Fonction / Composant DeleteForm.
function DeleteForm({ onDeleted }) {
  const { t } = useTranslation();
  const [password, setPassword] = useState('');
  const [confirmation, setConfirmation] = useState('');
  const [errors, setErrors] = useState({});
  const [isSending, setIsSending] = useState(false);

  // Gestionnaire submit.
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
      onDeleted();
    } catch (problem) {
      setErrors({ form: problem.errors?.password || problem.errors?.confirmation || problem.message });
      setIsSending(false);
    }
  };

  return (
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
  );
}
