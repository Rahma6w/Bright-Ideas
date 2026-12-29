// Bright Ideas — Composant React (RegisterForm) du domaine auth.
import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import { checkEmail, checkName, checkPassword, checkUsername } from '../../utils/validation';
import Field from '../common/Field';
import { useTranslation } from 'react-i18next';

// Fonction / Composant RegisterForm.
export default function RegisterForm() {
  const { t } = useTranslation();
  const { signIn, showToast } = useApp();
  const [form, setForm] = useState({ name: '', username: '', email: '', password: '', confirmation: '' });
  const { errors, serverError, isSending, submit } = useSubmit();
  const change = (field) => (value) => setForm((previous) => ({ ...previous, [field]: value }));

  const handleSubmit = submit(
    {
      name: checkName(form.name),
      username: checkUsername(form.username),
      email: checkEmail(form.email),
      password: checkPassword(form.password),
      confirmation: form.password !== form.confirmation ? t('The passwords don’t match.') : '',
    },
    async () => {
      const { confirmation, ...account } = form;
      // Registration signs the new member in straight away.
      signIn(await api.register({ ...account, email: account.email.trim() }));
      showToast('Welcome to the workshop');
    },
  );

  return (
    <form className="form" onSubmit={handleSubmit} noValidate>
      {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
      <Field label={t('Full name')} autoComplete="name" maxLength={80} value={form.name} onChange={change('name')} placeholder={t('Your full name')} error={errors.name} />
      <Field label={t('Username')} autoComplete="username" maxLength={30} value={form.username} onChange={change('username')} placeholder={t('alexmakes')} error={errors.username} />
      <Field label={t('Email')} type="email" autoComplete="email" maxLength={120} value={form.email} onChange={change('email')} placeholder={t('you@example.com')} error={errors.email} />
      <Field label={t('Password')} type="password" autoComplete="new-password" value={form.password} onChange={change('password')} placeholder={t('At least 8 characters')} error={errors.password} />
      <Field label={t('Confirm password')} type="password" autoComplete="new-password" value={form.confirmation} onChange={change('confirmation')} placeholder={t('Repeat your password')} error={errors.confirmation} />
      <button type="submit" className="button button--primary" disabled={isSending}>
        {isSending ? t('Please wait…') : t('Create account')}
      </button>
    </form>
  );
}
