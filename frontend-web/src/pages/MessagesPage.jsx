// Bright Ideas — Page React (MessagesPage) représentant un écran principal de l'interface Web.
import { PenSquare, Users } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import ConversationList from '../components/messages/ConversationList';
import MessageThread from '../components/messages/MessageThread';
import NewConversation from '../components/messages/NewConversation';
import { useApp } from '../context/AppContext';
import { useMessageStream } from '../hooks/useMessageStream';
import { usePolling } from '../hooks/usePolling';
import { useTranslation } from 'react-i18next';

const LIST_REFRESH_MS = 30000; // only a safety net now: new messages arrive instantly through the stream
export const MESSAGE_EVENT = 'brightideas:message';

/** Inbox on the left, the open conversation on the right. The address is #/messages/<conversationId>. */
export default function MessagesPage() {
  const { t } = useTranslation();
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

  // Real time: a pushed message updates the inbox at once and is handed to the open thread.
  useMessageStream((message) => {
    const mine = message.senderId === currentUser.userId;
    let known = true;
    setConversations((list) => {
      if (!list) return list;
      known = list.some((item) => item.conversationId === message.conversationId);
      const updated = list.map((item) => (item.conversationId === message.conversationId
        ? {
          ...item,
          lastMessage: message.body,
          lastSenderId: message.senderId,
          lastMessageAt: message.createdAt,
          unreadCount: mine || param === message.conversationId ? item.unreadCount : item.unreadCount + 1,
        } : item));
      return [...updated].sort((a, b) => new Date(b.lastMessageAt) - new Date(a.lastMessageAt));
    });
    if (!known) load(); // a conversation someone just started with you
    window.dispatchEvent(new CustomEvent(MESSAGE_EVENT, { detail: message }));
    refreshUnread();
  }, Boolean(currentUser));

  if (!currentUser) {
    return (
      <div className="page">
        <header className="page__header"><h1 className="page__title">{t('Messages')}</h1></header>
        <EmptyState
          title={t('Sign in to read your messages')}
          message={t('Private conversations are for members only.')}
          actionLabel={t('Sign in')}
          onAction={() => navigate('signin')}
        />
      </div>
    );
  }

  const selected = conversations?.find((item) => item.conversationId === param) ?? null;

  // Gestionnaire handleOpened.
  const handleOpened = (conversation) => {
    setIsComposing(false);
    setConversations((list) => (list?.some((item) => item.conversationId === conversation.conversationId)
      ? list : [conversation, ...(list ?? [])]));
    navigate(`messages/${conversation.conversationId}`);
  };

  // Gestionnaire handleRead.
  const handleRead = (conversationId) => {
    setConversations((list) => list?.map((item) => (item.conversationId === conversationId ? { ...item, unreadCount: 0 } : item)));
    refreshUnread();
  };

  // Gestionnaire handleSent.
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
          <h1 className="page__title">{t('Messages')}</h1>
          <p className="page__subtitle">{t('Private conversations with other members.')}</p>
        </div>
        <div className="messages__actions">
          <button type="button" className="button button--secondary" onClick={() => setIsComposing('group')}>
            <Users size={16} aria-hidden="true" /> {t('New group')}
          </button>
          <button type="button" className="button button--primary" onClick={() => setIsComposing('direct')}>
            <PenSquare size={16} aria-hidden="true" /> {t('New message')}
          </button>
        </div>
      </header>

      {isComposing && (
        <NewConversation mode={isComposing} onClose={() => setIsComposing(false)} onOpened={handleOpened} onError={showToast} />
      )}

      {error && !conversations && (
        <EmptyState title={t('Messages could not be loaded')} message={error} actionLabel={t('Try again')} onAction={load} />
      )}
      {!error && !conversations && <LoadingSpinner label={t('Opening your inbox…')} />}

      {conversations && (
        <div className={`messages ${param ? 'messages--thread-open' : ''}`}>
          <ConversationList conversations={conversations} activeId={param} onSelect={(id) => navigate(`messages/${id}`)} />
          <section className="messages__thread" aria-label={t('Conversation')}>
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
                {param ? t('This conversation could not be found.') : t('Choose a conversation, or start a new one.')}
              </p>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
