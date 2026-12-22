import Avatar from '../common/Avatar';
import { formatRelativeTime } from '../../utils/format';

export default function ConversationList({ conversations, activeId, onSelect }) {
  if (conversations.length === 0) {
    return <p className="messages__empty">No conversations yet. Use “New message” to say hello.</p>;
  }
  return (
    <ul className="conversation-list" aria-label="Conversations">
      {conversations.map(({ conversationId, other, lastMessage, lastMessageAt, unreadCount }) => (
        <li key={conversationId}>
          <button
            type="button"
            className={`conversation ${conversationId === activeId ? 'is-active' : ''}`}
            aria-current={conversationId === activeId ? 'true' : undefined}
            onClick={() => onSelect(conversationId)}
          >
            <Avatar user={other} size={40} />
            <span className="conversation__text">
              <span className="conversation__top">
                <span className="conversation__name">{other.name}</span>
                {lastMessage && <time className="conversation__time" dateTime={lastMessageAt}>{formatRelativeTime(lastMessageAt)}</time>}
              </span>
              <span className={`conversation__preview ${unreadCount > 0 ? 'is-unread' : ''}`}>
                {lastMessage || 'No messages yet'}
              </span>
            </span>
            {unreadCount > 0 && <span className="nav-item__count" aria-label={`${unreadCount} unread`}>{unreadCount}</span>}
          </button>
        </li>
      ))}
    </ul>
  );
}
