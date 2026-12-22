import { PenSquare } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import ConversationList from '../components/messages/ConversationList';
import MessageThread from '../components/messages/MessageThread';
import NewConversation from '../components/messages/NewConversation';
import { useApp } from '../context/AppContext';
import { usePolling } from '../hooks/usePolling';

const LIST_REFRESH_MS = 8000;

/** Inbox on the left, the open conversation on the right. The address is #/messages/<conversationId>. */
export default function MessagesPage() {
  const { currentUser, param, navigate, refreshUnread, showToast } = useApp();
  const [conversations, setConversations] = useState(null);
  const [error, setError] = useState('');
  const [isComposing, setIsComposing] = useState(false);

  const load = useCallback(() => {
    api.getConversations().then(
      (list) => {
        setConversations(list);
        setError('');
      },
      (problem) => setError(problem.message),
    );
  }, []);

  useEffect(() => {
    if (currentUser) load();
  }, [currentUser, load]);
  usePolling(load, LIST_REFRESH_MS, Boolean(currentUser));

  if (!currentUser) {
    return (
      <div className="page">
        <header className="page__header"><h1 className="page__title">Messages</h1></header>
        <EmptyState
          title="Sign in to read your messages"
          message="Private conversations are for members only."
          actionLabel="Sign in"
          onAction={() => navigate('signin')}
        />
      </div>
    );
  }

  const selected = conversations?.find((item) => item.conversationId === param) ?? null;

  const handleOpened = (conversation) => {
    setIsComposing(false);
    setConversations((list) => (list?.some((item) => item.conversationId === conversation.conversationId)
      ? list : [conversation, ...(list ?? [])]));
    navigate(`messages/${conversation.conversationId}`);
  };

  const handleRead = (conversationId) => {
    setConversations((list) => list?.map((item) => (item.conversationId === conversationId ? { ...item, unreadCount: 0 } : item)));
    refreshUnread();
  };

  const handleSent = (message) => {
    setConversations((list) => {
      if (!list) return list;
      const updated = list.map((item) => (item.conversationId === message.conversationId
        ? { ...item, lastMessage: message.body, lastSenderId: message.senderId, lastMessageAt: message.createdAt } : item));
      return [...updated].sort((a, b) => new Date(b.lastMessageAt) - new Date(a.lastMessageAt));
    });
  };

  return (
    <div className="page">
      <header className="page__header messages__header">
        <div>
          <h1 className="page__title">Messages</h1>
          <p className="page__subtitle">Private conversations with other members.</p>
        </div>
        <button type="button" className="button button--primary" onClick={() => setIsComposing(true)}>
          <PenSquare size={16} aria-hidden="true" /> New message
        </button>
      </header>

      {isComposing && (
        <NewConversation onClose={() => setIsComposing(false)} onOpened={handleOpened} onError={showToast} />
      )}

      {error && !conversations && (
        <EmptyState title="Messages could not be loaded" message={error} actionLabel="Try again" onAction={load} />
      )}
      {!error && !conversations && <LoadingSpinner label="Opening your inbox…" />}

      {conversations && (
        <div className={`messages ${param ? 'messages--thread-open' : ''}`}>
          <ConversationList conversations={conversations} activeId={param} onSelect={(id) => navigate(`messages/${id}`)} />
          <section className="messages__thread" aria-label="Conversation">
            {selected ? (
              <MessageThread
                key={selected.conversationId}
                conversation={selected}
                currentUser={currentUser}
                onBack={() => navigate('messages')}
                onRead={handleRead}
                onSent={handleSent}
              />
            ) : (
              <p className="messages__placeholder">
                {param ? 'This conversation could not be found.' : 'Choose a conversation, or start a new one.'}
              </p>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
