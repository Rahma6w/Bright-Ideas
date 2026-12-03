import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import { checkEmail } from '../../utils/validation';
import Field from '../common/Field';

export default function LoginForm({ notice }) {
  const { signIn, enterAsGuest, navigate } = useApp();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const { errors, serverError, isSending, submit } = useSubmit();

  const handleSubmit = submit(
    { email: checkEmail(email), password: password ? '' : 'Enter your password.' },
    async () => signIn(await api.login({ email: email.trim(), password })),
  );

  return (
    <>
      <form className="form" onSubmit={handleSubmit} noValidate>
        {notice && !serverError && <p className="alert alert--success" role="status">{notice}</p>}
        {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
        <Field label="Email" type="email" autoComplete="email" value={email} onChange={setEmail} placeholder="you@example.com" error={errors.email} />
        <Field label="Password" type="password" autoComplete="current-password" value={password} onChange={setPassword} placeholder="Enter your password" error={errors.password} />
        <button type="button" className="link-button" onClick={() => navigate('forgot')}>
          Forgot password?
        </button>
        <button type="submit" className="button button--primary" disabled={isSending}>
          {isSending ? 'Please wait…' : 'Sign in'}
        </button>
      </form>

      <p className="auth-card__separator">or keep exploring</p>
      <button type="button" className="button button--secondary auth-card__guest" onClick={enterAsGuest}>
        Enter without an account
      </button>
    </>
  );
}
