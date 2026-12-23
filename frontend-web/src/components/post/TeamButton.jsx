import { Hammer } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import Avatar from '../common/Avatar';
import Field from '../common/Field';
import Modal from '../common/Modal';

/** "Realise an idea": the author picks a team, which gets a group conversation. Shown on the author's own ideas. */
export default function TeamButton({ post }) {
  const { t } = useTranslation();
  const { navigate, showToast } = useApp();
  const [team, setTeam] = useState(undefined); // undefined = loading, null = no team yet
  const [isOpen, setIsOpen] = useState(false);

  useEffect(() => {
    let cancelled = false;
    api.getRealisation(post.postId).then((found) => !cancelled && setTeam(found), () => !cancelled && setTeam(null));
    return () => {
      cancelled = true;
    };
  }, [post.postId]);

  if (team === undefined) return null;

  if (team) {
    const done = team.status === 'REALISED';
    return (
      <>
        <button type="button" className="gift-button" onClick={() => navigate(`team/${post.postId}`)}>
          <Hammer size={14} strokeWidth={2.4} aria-hidden="true" /> {done ? t('Realised') : t('Team space')}
        </button>
        <button type="button" className="gift-button" onClick={() => navigate(`messages/${team.conversationId}`)}>
          {t('Team chat')}
        </button>
        {!done && (
          <button
            type="button"
            className="gift-button"
            onClick={() => api.completeRealisation(post.postId).then(setTeam, (problem) => showToast(problem.message))}
          >
            {t('Mark as realised')}
          </button>
        )}
      </>
    );
  }

  return (
    <>
      <button type="button" className="gift-button" onClick={() => setIsOpen(true)} aria-haspopup="dialog">
        <Hammer size={14} strokeWidth={2.4} aria-hidden="true" /> {t('Build with a team')}
      </button>
      {isOpen && (
        <TeamPicker
          post={post}
          onClose={() => setIsOpen(false)}
          onStarted={(started) => {
            setTeam(started);
            setIsOpen(false);
            navigate(`team/${post.postId}`);
          }}
        />
      )}
    </>
  );
}

function TeamPicker({ post, onClose, onStarted }) {
  const { t } = useTranslation();
  const { showToast } = useApp();
  const [search, setSearch] = useState('');
  const [people, setPeople] = useState([]);
  const [chosen, setChosen] = useState([]);
  const [isSending, setIsSending] = useState(false);
  const text = useDebouncedValue(search, 300);

  useEffect(() => {
    let cancelled = false;
    api.searchContacts(text).then((list) => !cancelled && setPeople(list), () => {});
    return () => {
      cancelled = true;
    };
  }, [text]);

  const toggle = (person) => setChosen((list) => (list.some((p) => p.userId === person.userId)
    ? list.filter((p) => p.userId !== person.userId) : [...list, person]));

  const start = async () => {
    setIsSending(true);
    try {
      onStarted(await api.startRealisation(post.postId, chosen.map((person) => person.userId)));
    } catch (problem) {
      showToast(problem.errors?.memberIds || problem.message);
      setIsSending(false);
    }
  };

  return (
    <Modal title={t('Build this idea with a team')} onClose={onClose}>
      <p className="muted">{t('Invite members. They get a group conversation to plan it together.')}</p>
      <Field label={t('Invite members')} value={search} onChange={setSearch} placeholder={t('Search by name or username')} autoFocus />
      <ul className="new-conversation__list">
        {people.map((person) => (
          <li key={person.userId}>
            <button type="button" className={`conversation ${chosen.some((p) => p.userId === person.userId) ? 'is-active' : ''}`}
              aria-pressed={chosen.some((p) => p.userId === person.userId)} onClick={() => toggle(person)}>
              <Avatar user={person} size={36} />
              <span className="conversation__text">
                <span className="conversation__name">{person.name}</span>
                <span className="conversation__preview">@{person.username}</span>
              </span>
            </button>
          </li>
        ))}
      </ul>
      <button type="button" className="button button--primary" disabled={isSending || chosen.length === 0} onClick={start}>
        {t('Start the team')}
      </button>
    </Modal>
  );
}
