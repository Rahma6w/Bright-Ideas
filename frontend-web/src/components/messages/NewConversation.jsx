// Bright Ideas — Composant React (NewConversation) du domaine messages.
import { useEffect, useState } from 'react';
import { api } from '../../api';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import Avatar from '../common/Avatar';
import Field from '../common/Field';
import { useTranslation } from 'react-i18next';

/** Search members by name or username, then open (or create) the conversation with one of them. */
export default function NewConversation({ mode = 'direct', onClose, onOpened, onError }) {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  const [people, setPeople] = useState(null);
  const text = useDebouncedValue(search, 300);
  const isGroup = mode === 'group';
  const [title, setTitle] = useState('');
  const [chosen, setChosen] = useState([]); // members picked for a group
  const [isCreating, setIsCreating] = useState(false);

  useEffect(() => {
    let cancelled = false;
    api.searchContacts(text).then(
      (list) => !cancelled && setPeople(list),
      (problem) => !cancelled && onError(problem.message),
    );
    return () => {
      cancelled = true;
    };
  }, [text, onError]);

  // Gestionnaire choose.
  const choose = async (userId) => {
    try {
      onOpened(await api.openConversation(userId));
    } catch (problem) {
      onError(problem.message);
    }
  };

  const toggle = (person) => setChosen((list) => (list.some((p) => p.userId === person.userId)
    ? list.filter((p) => p.userId !== person.userId) : [...list, person]));

  // Gestionnaire createGroup.
  const createGroup = async () => {
    setIsCreating(true);
    try {
      onOpened(await api.createGroup(title.trim(), chosen.map((person) => person.userId)));
    } catch (problem) {
      onError(problem.errors?.title || problem.errors?.memberIds || problem.message);
    } finally {
      setIsCreating(false);
    }
  };

  return (
    <section className="new-conversation" aria-label={isGroup ? t('New group') : t('New message')}>
      {isGroup && (
        <Field label={t('Group name')} value={title} onChange={setTitle} maxLength={60} placeholder={t('Name your group')} />
      )}
      <Field label={t('Write to')} value={search} onChange={setSearch} placeholder={t('Search by name or username')} autoFocus />
      {people?.length === 0 && <p className="messages__empty">{t('No member found.')}</p>}
      <ul className="new-conversation__list">
        {people?.map((person) => (
          <li key={person.userId}>
            <button type="button" className={`conversation ${isGroup && chosen.some((p) => p.userId === person.userId) ? 'is-active' : ''}`}
              aria-pressed={isGroup ? chosen.some((p) => p.userId === person.userId) : undefined}
              onClick={() => (isGroup ? toggle(person) : choose(person.userId))}>
              <Avatar user={person} size={36} />
              <span className="conversation__text">
                <span className="conversation__name">{person.name}</span>
                <span className="conversation__preview">@{person.username}</span>
              </span>
            </button>
          </li>
        ))}
      </ul>
      {isGroup && (
        <p className="messages__empty">{chosen.length > 0 ? chosen.map((person) => person.name).join(', ') : t('Pick at least two members.')}</p>
      )}
      {isGroup && (
        <button type="button" className="button button--primary" disabled={isCreating || !title.trim() || chosen.length < 2} onClick={createGroup}>
          {t('Create group')}
        </button>
      )}
      <button type="button" className="button button--secondary" onClick={onClose}>{t('Cancel')}</button>
    </section>
  );
}
