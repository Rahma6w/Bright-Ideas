// Bright Ideas — Composant React (ConversationList) du domaine messages.
import Avatar from '../common/Avatar';
import { formatRelativeTime } from '../../utils/format';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ConversationList.
export default function ConversationList({ conversations, activeId, onSelect }) {
  const { t } = useTranslation();
  if (conversations.length === 0) {
    return <p className="messages__empty">{t('No conversations yet. Use “New message” to say hello.')}</p>;
  }
  return (
    <ul className="conversation-list" aria-label={t('Conversations')}>
      {conversations.map(({ conversationId, other, group, title, lastMessage, lastMessageAt, unreadCount }) => (
        <li key={conversationId}>
          <button
            type="button"
            className={`conversation ${conversationId === activeId ? 'is-active' : ''}`}
            aria-current={conversationId === activeId ? 'true' : undefined}
            onClick={() => onSelect(conversationId)}
          >
            <Avatar user={group ? { name: title } : other} size={40} />
            <span className="conversation__text">
              <span className="conversation__top">
                <span className="conversation__name">{group ? title : other.name}</span>
                {lastMessage && <time className="conversation__time" dateTime={lastMessageAt}>{formatRelativeTime(lastMessageAt)}</time>}
              </span>
              <span className={`conversation__preview ${unreadCount > 0 ? 'is-unread' : ''}`}>
                {lastMessage || t('No messages yet')}
              </span>
            </span>
            {unreadCount > 0 && <span className="nav-item__count" aria-label={t('{{count}} unread', { count: unreadCount })}>{unreadCount}</span>}
          </button>
        </li>
      ))}
    </ul>
  );
}
