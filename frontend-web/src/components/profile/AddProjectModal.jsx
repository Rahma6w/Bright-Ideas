// Bright Ideas — Composant React (AddProjectModal) du domaine profile.
import { useState } from 'react';
import { api } from '../../api';
import { useSubmit } from '../../hooks/useSubmit';
import Field from '../common/Field';
import Modal from '../common/Modal';
import { useTranslation } from 'react-i18next';

/** Types match the backend enum ProjectType. */
export default function AddProjectModal({ onSaved, onClose }) {
  const { t } = useTranslation();
  const [form, setForm] = useState({ title: '', description: '', type: 'PROTOTYPE', fieldNotesLabel: '', fileInfo: '' });
  const [image, setImage] = useState(null);
  const { errors, serverError, isSending, submit } = useSubmit();
  const change = (field) => (value) => setForm((previous) => ({ ...previous, [field]: value }));
  const isPrototype = form.type === 'PROTOTYPE';

  const handleSubmit = submit(
    {
      title: form.title.trim() ? '' : t('Give it a title.'),
      description: form.description.trim() ? '' : t('Add a short description.'),
    },
    async () => {
      const imageUrl = isPrototype && image ? (await api.upload(image)).url : null;
      await api.createProject({
        ...form,
        imageUrl,
        fieldNotesLabel: isPrototype ? null : form.fieldNotesLabel,
        fileInfo: isPrototype ? null : form.fileInfo,
      });
      onSaved();
    },
  );

  return (
    <Modal title={t('Add to the workbench')} onClose={onClose}>
      <form className="form" onSubmit={handleSubmit} noValidate>
        {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
        <Field label={t('Type')} as="select" value={form.type} onChange={change('type')}>
          <option value="PROTOTYPE">{t('Prototype')}</option>
          <option value="FIELD_NOTES">{t('Field notes')}</option>
        </Field>
        <Field label={t('Title')} maxLength={120} value={form.title} onChange={change('title')} error={errors.title} data-autofocus />
        <Field label={t('Short description')} maxLength={300} value={form.description} onChange={change('description')} error={errors.description} />
        {isPrototype ? (
          <label className="field">
            <span>{t('Picture (optional)')}</span>
            <input type="file" accept="image/png,image/jpeg,image/gif,image/webp" onChange={(event) => setImage(event.target.files[0] ?? null)} />
          </label>
        ) : (
          <>
            <Field label={t('Label (optional)')} maxLength={60} value={form.fieldNotesLabel} onChange={change('fieldNotesLabel')} placeholder={t('FIELD NOTES / 002')} />
            <Field label={t('File details (optional)')} maxLength={80} value={form.fileInfo} onChange={change('fileInfo')} placeholder={t('PDF · 12 pages')} />
          </>
        )}
        <div className="form__actions">
          <button type="button" className="button button--secondary" onClick={onClose}>{t('Cancel')}</button>
          <button type="submit" className="button button--primary" disabled={isSending}>
            {isSending ? t('Adding…') : t('Add')}
          </button>
        </div>
      </form>
    </Modal>
  );
}
