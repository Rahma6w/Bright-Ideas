import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useSubmit } from '../../hooks/useSubmit';
import Field from '../common/Field';
import Modal from '../common/Modal';

const REASONS = [
  ['SPAM', 'Spam or misleading promotion'],
  ['HARASSMENT', 'Harassment or hate'],
  ['INAPPROPRIATE', 'Inappropriate content'],
  ['MISLEADING', 'False or misleading information'],
  ['OTHER', 'Something else'],
];

export default function ReportDialog({ targetType, targetId, targetLabel, onClose }) {
  const { t } = useTranslation();
  const { showToast } = useApp();
  const [reason, setReason] = useState('SPAM');
  const [details, setDetails] = useState('');
  const { errors, serverError, isSending, submit } = useSubmit();
  const sendReport = submit(
    { details: details.length <= 1000 ? '' : t('Keep details under 1000 characters.') },
    async () => {
      const report = { reason, details: details.trim() || null };
      if (targetType === 'POST') await api.reportPost(targetId, report);
      else await api.reportProfile(targetId, report);
      onClose();
      showToast(t('Thanks. Your report has been sent to the team.'));
    },
  );

  return (
    <Modal title={targetType === 'POST' ? 'Report idea' : 'Report profile'} onClose={onClose}>
      <p className="muted">
        {targetType === 'POST' ? t('Help the team review this idea') : t('Help the team review this profile')}
        {targetLabel ? ` · ${targetLabel}` : ''}. {t('Reports are private.')}
      </p>
      {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
      <form className="form" onSubmit={sendReport} noValidate>
        <Field label="Reason" as="select" value={reason} onChange={setReason}>
          {REASONS.map(([value, label]) => <option key={value} value={value}>{t(label)}</option>)}
        </Field>
        <Field
          label={`${t('Details')} · ${details.length} / 1000`}
          as="textarea"
          rows={4}
          maxLength={1000}
          value={details}
          onChange={setDetails}
          placeholder="Add context to help our team review this report (optional)"
          error={errors.details}
        />
        <div className="form__actions">
          <button type="submit" className="button button--primary" disabled={isSending}>
            {isSending ? t('Sending…') : t('Send report')}
          </button>
          <button type="button" className="button button--secondary" disabled={isSending} onClick={onClose}>
            {t('Cancel')}
          </button>
        </div>
      </form>
    </Modal>
  );
}
