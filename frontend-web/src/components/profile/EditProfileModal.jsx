// Bright Ideas — Composant React (EditProfileModal) du domaine profile.
import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import { checkName } from '../../utils/validation';
import Field from '../common/Field';
import Modal from '../common/Modal';
import { useTranslation } from 'react-i18next';

// Fonction / Composant EditProfileModal.
export default function EditProfileModal({ onSaved, onClose }) {
  const { t } = useTranslation();
  const { currentUser, setCurrentUser, showToast } = useApp();
  const [form, setForm] = useState({
    name: currentUser.name,
    bio: currentUser.bio ?? '',
    location: currentUser.location ?? '',
    avatarUrl: currentUser.avatarUrl,
  });
  const [avatarFile, setAvatarFile] = useState(null);
  const { errors, serverError, isSending, submit } = useSubmit();
  const change = (field) => (value) => setForm((previous) => ({ ...previous, [field]: value }));

  const handleSubmit = submit({ name: checkName(form.name) }, async () => {
    const avatarUrl = avatarFile ? (await api.upload(avatarFile)).url : form.avatarUrl;
    setCurrentUser(await api.updateProfile({ ...form, avatarUrl }));
    showToast('Your profile was updated');
    onSaved();
  });

  return (
    <Modal title={t('Edit profile')} onClose={onClose}>
      <form className="form" onSubmit={handleSubmit} noValidate>
        {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
        <Field label={t('Name')} maxLength={80} value={form.name} onChange={change('name')} error={errors.name} data-autofocus />
        <Field label={t('Bio')} as="textarea" rows={3} maxLength={500} value={form.bio} onChange={change('bio')} error={errors.bio} />
        <Field label={t('Location')} maxLength={80} value={form.location} onChange={change('location')} error={errors.location} />
        <label className="field">
          <span>{t('Profile picture')}</span>
          <input type="file" accept="image/png,image/jpeg,image/gif,image/webp" onChange={(event) => setAvatarFile(event.target.files[0] ?? null)} />
        </label>
        <div className="form__actions">
          <button type="button" className="button button--secondary" onClick={onClose}>{t('Cancel')}</button>
          <button type="submit" className="button button--primary" disabled={isSending}>
            {isSending ? t('Saving…') : t('Save changes')}
          </button>
        </div>
      </form>
    </Modal>
  );
}
