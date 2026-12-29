// Bright Ideas — Composant React (EngagementModal) du domaine credits.
import { useEffect, useState } from 'react';
import { api } from '../../api';
import { GIFT_LABELS } from '../../config/gifts';
import Avatar from '../common/Avatar';
import Modal from '../common/Modal';
import GiftIcon from './GiftIcon';
import { useTranslation } from 'react-i18next';

const REACTION_LABELS = { FIRE: '🔥 Fire', ICE: '🧊 Ice' };

/** Who reacted to an idea, and who sent it gifts. */
export default function EngagementModal({ postId, onClose }) {
  const { t } = useTranslation();
  const [tab, setTab] = useState('reactions');
  const [reactors, setReactors] = useState(null);
  const [givers, setGivers] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.getReactors(postId).then(setReactors, (problem) => setError(problem.message));
    api.getGiftGivers(postId).then(setGivers, (problem) => setError(problem.message));
  }, [postId]);

  const rows = tab === 'reactions' ? reactors : givers;
  return (
    <Modal title="Who is behind the numbers" onClose={onClose}>
      <div className="engagement-tabs" role="tablist">
        <button type="button" role="tab" aria-selected={tab === 'reactions'} className={`button ${tab === 'reactions' ? 'button--primary' : 'button--secondary'}`} onClick={() => setTab('reactions')}>
          {t('Reactions')} {reactors ? `(${reactors.length})` : ''}
        </button>
        <button type="button" role="tab" aria-selected={tab === 'gifts'} className={`button ${tab === 'gifts' ? 'button--primary' : 'button--secondary'}`} onClick={() => setTab('gifts')}>
          {t('Gift givers')} {givers ? `(${givers.length})` : ''}
        </button>
      </div>
      {error && <p className="field__error" role="alert">{error}</p>}
      {!error && rows === null && <p className="muted">{t('Loading…')}</p>}
      {rows?.length === 0 && <p className="muted">{tab === 'reactions' ? t('No reactions yet.') : t('No gifts yet.')}</p>}
      <ul className="engagement-list">
        {rows?.map((row, index) => (
          <li key={`${row.user.userId}-${index}`} className="engagement-row">
            <Avatar user={row.user} size={36} />
            <span className="engagement-row__who">
              <strong>{row.user.name}</strong>
              <span className="muted">@{row.user.username}{row.note ? ` · “${row.note}”` : ''}</span>
            </span>
            <span className="engagement-row__what">
              {tab === 'reactions' ? t(REACTION_LABELS[row.label] ?? row.label) : (<><GiftIcon id={row.label} size={20} /> {GIFT_LABELS[row.label] ?? row.label}</>)}
            </span>
          </li>
        ))}
      </ul>
    </Modal>
  );
}
