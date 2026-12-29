// Bright Ideas — Composant React (SendToMemberModal) du domaine credits.
import { useState } from 'react';
import { useSendGift } from '../../hooks/useCredits';
import Field from '../common/Field';
import Modal from '../common/Modal';
import { useTranslation } from 'react-i18next';

/** "Choose recipient" from the Gift shop: sends the chosen gift to a member instead of to an idea. */
export default function SendToMemberModal({ gift, onClose }) {
  const { t } = useTranslation();
  const { sendGift, isSending } = useSendGift();
  const [username, setUsername] = useState('');
  const [note, setNote] = useState('');

  // Gestionnaire submit.
  const submit = (event) => {
    event.preventDefault();
    sendGift({ gift: gift.id, recipientUsername: username, note }, onClose);
  };

  return (
    <Modal title={`Send ${gift.name}`} onClose={onClose}>
      <form className="gift-picker" onSubmit={submit}>
        <Field label={t('Username')} value={username} onChange={setUsername} placeholder={t('@mayachen')} autoComplete="off" data-autofocus />
        <Field label={t('Note (optional)')} value={note} onChange={setNote} maxLength={140} placeholder={t('Thank you for the idea!')} />
        <button type="submit" className="button button--primary" disabled={!username.trim() || isSending}>
          {t('Send selected gift')}
        </button>
      </form>
    </Modal>
  );
}
