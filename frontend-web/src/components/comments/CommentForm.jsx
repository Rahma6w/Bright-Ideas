// Bright Ideas — Composant React (CommentForm) du domaine comments.
import { Send } from 'lucide-react';
import { useState } from 'react';
import { useTranslation } from 'react-i18next';

const MAX_LENGTH = 1000;

// Fonction / Composant CommentForm.
export default function CommentForm({ onSend, disabled = false }) {
  const { t } = useTranslation();
  const [text, setText] = useState('');
  const [isSending, setIsSending] = useState(false);
  const canSend = text.trim().length > 0 && !disabled && !isSending;

  // Gestionnaire submit.
  const submit = async (event) => {
    event.preventDefault();
    if (!canSend) return;
    setIsSending(true);
    if (await onSend(text)) setText('');
    setIsSending(false);
  };

  // Enter adds a new line; Ctrl+Enter or Cmd+Enter sends.
  const handleKeyDown = (event) => {
    if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) submit(event);
  };

  return (
    <form className="comment-form" onSubmit={submit}>
      <label className="visually-hidden" htmlFor="reply-text">
        {t('Write a reply')}
      </label>
      <textarea
        id="reply-text"
        className="comment-form__input"
        rows={3}
        maxLength={MAX_LENGTH}
        placeholder={t('Add to the conversation…')}
        value={text}
        onChange={(event) => setText(event.target.value)}
        onKeyDown={handleKeyDown}
        data-autofocus
      />
      <div className="comment-form__footer">
        <span className="comment-form__hint">{t('Ctrl / ⌘ + Enter to send')}</span>
        <button type="submit" className="button button--primary" disabled={!canSend}>
          <Send size={14} aria-hidden="true" />
          Send
        </button>
      </div>
    </form>
  );
}
