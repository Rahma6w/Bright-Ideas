import { X } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { useApp } from '../../context/AppContext';
import { useComments } from '../../hooks/useComments';
import { useDialog } from '../../hooks/useDialog';
import { pluralise } from '../../utils/format';
import LoadingSpinner from '../common/LoadingSpinner';
import AuthorInfo from '../idea/AuthorInfo';
import CommentForm from './CommentForm';
import CommentItem from './CommentItem';

function DrawerPanel({ idea, onClosed }) {
  const [isClosing, setIsClosing] = useState(false);
  const panelRef = useRef(null);
  const bodyRef = useRef(null);
  const sentRef = useRef(false);
  const { comments, totalCount, olderCount, isLoading, error, addComment } = useComments(idea);
  const close = () => setIsClosing(true);
  useDialog(panelRef, close);

  // Bring a freshly sent reply into view (inside the drawer only).
  useEffect(() => {
    if (!sentRef.current) return;
    sentRef.current = false;
    bodyRef.current.scrollTo({ top: bodyRef.current.scrollHeight, behavior: 'smooth' });
  }, [comments.length]);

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
          <button type="button" className="icon-button" onClick={close} aria-label="Close replies">
            <X size={18} aria-hidden="true" />
          </button>
        </header>

        <div className="drawer__body" ref={bodyRef}>
          <section className="drawer__idea">
            <div className="drawer__idea-meta">
              <AuthorInfo author={idea.author} createdAt={idea.createdAt} />
              <span className="badge">{idea.category}</span>
            </div>
            <h3 className="drawer__idea-title">{idea.title}</h3>
            <p className="drawer__idea-text">{idea.description}</p>
          </section>

          {isLoading && <LoadingSpinner label="Loading replies…" />}
          {error && <p className="drawer__note" role="alert">Replies could not be loaded.</p>}
          {olderCount > 0 && (
            <p className="drawer__note">
              Showing the most recent replies. {pluralise(olderCount, 'earlier reply', 'earlier replies')} not
              included in this preview.
            </p>
          )}
          {!isLoading && !error && totalCount === 0 && (
            <p className="drawer__note">No replies yet. Start the conversation.</p>
          )}
          {!isLoading && (
            <ul className="comment-list">
              {comments.map((comment) => (
                <CommentItem key={comment.id} comment={comment} />
              ))}
            </ul>
          )}
        </div>

        <CommentForm onSend={handleSend} disabled={isLoading} />
      </div>
    </div>
  );
}

export default function CommentsDrawer() {
  const { commentsIdea, closeComments } = useApp();
  if (!commentsIdea) return null;
  return <DrawerPanel key={commentsIdea.id} idea={commentsIdea} onClosed={closeComments} />;
}
