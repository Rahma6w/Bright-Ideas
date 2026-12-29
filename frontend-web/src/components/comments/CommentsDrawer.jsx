// Bright Ideas — Composant React (CommentsDrawer) du domaine comments.
import { X } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { useApp } from '../../context/AppContext';
import { useComments } from '../../hooks/useComments';
import { useDialog } from '../../hooks/useDialog';
import { pluralise } from '../../utils/format';
import LoadingSpinner from '../common/LoadingSpinner';
import AuthorInfo from '../post/AuthorInfo';
import CommentForm from './CommentForm';
import CommentItem from './CommentItem';
import { categoryLabel } from '../../config/categories';
import { useTranslation } from 'react-i18next';

// Fonction / Composant DrawerPanel.
function DrawerPanel({ post, onClosed }) {
  const { t } = useTranslation();
  const [isClosing, setIsClosing] = useState(false);
  const panelRef = useRef(null);
  const bodyRef = useRef(null);
  const sentRef = useRef(false);
  const { comments, totalCount, isLoading, error, addComment } = useComments(post);
  const close = () => setIsClosing(true);
  useDialog(panelRef, close);

  // Bring a freshly sent reply into view (inside the drawer only).
  useEffect(() => {
    if (!sentRef.current) return;
    sentRef.current = false;
    bodyRef.current.scrollTo({ top: bodyRef.current.scrollHeight, behavior: 'smooth' });
  }, [comments.length]);

  // Gestionnaire handleSend.
  const handleSend = async (text) => {
    sentRef.current = await addComment(text);
    return sentRef.current;
  };

  return (
    <div className={`drawer ${isClosing ? 'is-closing' : ''}`}>
      <div className="backdrop" onClick={close} />
      <div
        ref={panelRef}
        className="drawer__panel"
        role="dialog"
        aria-modal="true"
        aria-labelledby="drawer-title"
        tabIndex={-1}
        onAnimationEnd={(event) => {
          if (isClosing && event.target === event.currentTarget) onClosed();
        }}
      >
        <header className="drawer__header">
          <h2 className="drawer__title" id="drawer-title">
            {pluralise(totalCount, 'reply', 'replies')}
          </h2>
          <button type="button" className="icon-button" onClick={close} aria-label={t('Close replies')}>
            <X size={18} aria-hidden="true" />
          </button>
        </header>

        <div className="drawer__body" ref={bodyRef}>
          <section className="drawer__idea">
            <div className="drawer__idea-meta">
              <AuthorInfo author={post.author} createdAt={post.publishedAt ?? post.createdAt} />
              <span className="badge">{categoryLabel(post.category)}</span>
            </div>
            <h3 className="drawer__idea-title">{post.title}</h3>
            <p className="drawer__idea-text">{post.description}</p>
          </section>

          {isLoading && <LoadingSpinner label={t('Loading replies…')} />}
          {error && <p className="drawer__note" role="alert">{t('Replies could not be loaded.')}</p>}
          {!isLoading && !error && totalCount === 0 && (
            <p className="drawer__note">{t('No replies yet. Start the conversation.')}</p>
          )}
          {!isLoading && (
            <ul className="comment-list">
              {comments.map((comment) => (
                <CommentItem key={comment.commentId} comment={comment} />
              ))}
            </ul>
          )}
        </div>

        <CommentForm onSend={handleSend} disabled={isLoading} />
      </div>
    </div>
  );
}

// Fonction / Composant CommentsDrawer.
export default function CommentsDrawer() {
  const { commentsPost, closeComments } = useApp();
  if (!commentsPost) return null;
  return <DrawerPanel key={commentsPost.postId} post={commentsPost} onClosed={closeComments} />;
}
