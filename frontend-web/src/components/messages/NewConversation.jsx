import { useEffect, useState } from 'react';
import { api } from '../../api';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import Avatar from '../common/Avatar';
import Field from '../common/Field';

/** Search members by name or username, then open (or create) the conversation with one of them. */
export default function NewConversation({ onClose, onOpened, onError }) {
  const [search, setSearch] = useState('');
  const [people, setPeople] = useState(null);
  const text = useDebouncedValue(search, 300);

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

  const choose = async (userId) => {
    try {
      onOpened(await api.openConversation(userId));
    } catch (problem) {
      onError(problem.message);
    }
  };

  return (
    <section className="new-conversation" aria-label="New message">
      <Field label="Write to" value={search} onChange={setSearch} placeholder="Search by name or username" autoFocus />
      {people?.length === 0 && <p className="messages__empty">No member found.</p>}
      <ul className="new-conversation__list">
        {people?.map((person) => (
          <li key={person.userId}>
            <button type="button" className="conversation" onClick={() => choose(person.userId)}>
              <Avatar user={person} size={36} />
              <span className="conversation__text">
                <span className="conversation__name">{person.name}</span>
                <span className="conversation__preview">@{person.username}</span>
              </span>
            </button>
          </li>
        ))}
      </ul>
      <button type="button" className="button button--secondary" onClick={onClose}>Cancel</button>
    </section>
  );
}
