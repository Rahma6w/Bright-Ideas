// Bright Ideas — Composant React (MessageThread) du domaine messages.
import { ArrowLeft, Send } from 'lucide-react';
import { useCallback, useEffect, useRef, useState } from 'react';
import { api } from '../../api';
import { usePolling } from '../../hooks/usePolling';
import Avatar from '../common/Avatar';
import LoadingSpinner from '../common/LoadingSpinner';
import { useTranslation } from 'react-i18next';

const REFRESH_MS = 30000; // safety net: messages normally arrive instantly through the real-time stream
const MESSAGE_EVENT = 'brightideas:message';
const MAX_LENGTH = 2000;

/** Adds new messages to the list; a message already shown is never added twice. */
const merge = (current, incoming) => {
  const known = new Set(current.map((message) => message.messageId));
  const fresh = incoming.filter((message) => !known.has(message.messageId));
  return fresh.length === 0 ? current : [...current, ...fresh];
};

const timeOf = (iso) => new Date(iso).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

// Fonction / Composant MessageThread.
export default function MessageThread({ conversation, currentUser, onBack, onRead, onSent }) {
  const { t } = useTranslation();
  const { conversationId, other, group, title, members = [] } = conversation;
  const nameOf = (userId) => members.find((member) => member.userId === userId)?.name ?? '';
  const [messages, setMessages] = useState(null);
  const [error, setError] = useState('');
  const [draft, setDraft] = useState('');
  const [isSending, setIsSending] = useState(false);
  const bottomRef = useRef(null);
  const lastSeenRef = useRef(null);

  const markRead = useCallback(() => {
    api.markConversationRead(conversationId).then(() => onRead(conversationId), () => {});
  }, [conversationId, onRead]);

  // First load: the latest messages.
  useEffect(() => {
    let cancelled = false;
    api.getMessages(conversationId).then(
      (list) => {
        if (cancelled) return;
        setMessages(list);
        markRead();
      },
      (problem) => !cancelled && setError(problem.message),
    );
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [conversationId]);

  // Refresh: everything from the last message we have (the server includes that one again, it is dropped here).
  const refresh = useCallback(() => {
    const since = lastSeenRef.current;
    if (!since) return;
    api.getMessages(conversationId, { since }).then((incoming) => {
      if (incoming.length === 0) return;
      setMessages((current) => merge(current ?? [], incoming));
      if (incoming.some((message) => message.senderId !== currentUser.userId)) markRead();
    }, () => {});
  }, [conversationId, currentUser.userId, markRead]);
  usePolling(refresh, REFRESH_MS, messages !== null);

  // Real time: MessagesPage receives the pushed messages and passes them on as a window event.
  useEffect(() => {
    // Gestionnaire handle.
    const handle = (event) => {
      const message = event.detail;
      if (message.conversationId !== conversationId) return;
      setMessages((current) => (current === null ? current : merge(current, [message])));
      if (message.senderId !== currentUser.userId) markRead();
    };
    window.addEventListener(MESSAGE_EVENT, handle);
    return () => window.removeEventListener(MESSAGE_EVENT, handle);
  }, [conversationId, currentUser.userId, markRead]);

  useEffect(() => {
    if (messages?.length) lastSeenRef.current = messages[messages.length - 1].createdAt;
    bottomRef.current?.scrollIntoView({ block: 'end' });
  }, [messages]);

  // Gestionnaire send.
  const send = async (event) => {
    event.preventDefault();
    const body = draft.trim();
    if (!body || isSending) return;
    setIsSending(true);
    setError('');
    try {
      const message = await api.sendMessage(conversationId, body);
      setMessages((current) => merge(current ?? [], [message]));
      setDraft('');
      onSent(message);
    } catch (problem) {
      setError(problem.errors?.body || problem.message);
    } finally {
      setIsSending(false);
    }
  };

  // Gestionnaire handleKeyDown.
  const handleKeyDown = (event) => {
    if (event.key === 'Enter' && !event.shiftKey) send(event);
  };

  return (
    <div className="thread">
      <header className="thread__header">
        <button type="button" className="icon-button thread__back" onClick={onBack} aria-label={t('Back to conversations')}>
          <ArrowLeft size={18} aria-hidden="true" />
        </button>
        <Avatar user={group ? { name: title } : other} size={36} />
        <div>
          <p className="thread__name">{group ? title : other.name}</p>
          <p className="thread__handle">
            {group ? t('{{count}} members', { count: members.length }) : `@${other.username}`}
          </p>
        </div>
      </header>

      <div className="thread__messages" aria-live="polite">
        {messages === null && !error && <LoadingSpinner label={t('Loading messages…')} />}
        {messages?.length === 0 && <p className="messages__placeholder">{t('Say hello to {{name}}.', { name: group ? title : other.name })}</p>}
        {messages?.map((message) => {
          const mine = message.senderId === currentUser.userId;
          return (
            <div key={message.messageId} className={`bubble ${mine ? 'bubble--mine' : ''}`}>
              {group && !mine && <p className="bubble__author">{nameOf(message.senderId)}</p>}
              <p className="bubble__text">{message.body}</p>
              <time className="bubble__time" dateTime={message.createdAt}>{timeOf(message.createdAt)}</time>
            </div>
          );
        })}
        <div ref={bottomRef} />
      </div>

      {error && <p className="alert alert--error" role="alert">{error}</p>}
      <form className="thread__form" onSubmit={send}>
        <textarea
          value={draft}
          onChange={(event) => setDraft(event.target.value)}
          onKeyDown={handleKeyDown}
          maxLength={MAX_LENGTH}
          rows={1}
          placeholder={t('Write a message…')}
          aria-label={t('Message to {{name}}', { name: group ? title : other.name })}
        />
        <button type="submit" className="button button--primary" disabled={isSending || !draft.trim()}>
          <Send size={16} aria-hidden="true" /> {t('Send')}
        </button>
      </form>
    </div>
  );
}
