// Bright Ideas — Composant React (PostActions) du domaine post.
import { Gift, Pencil } from 'lucide-react';
import { useState } from 'react';
import { createPortal } from 'react-dom';
import { SHARE_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { usePost } from '../../hooks/usePost';
import { pluralise } from '../../utils/format';
import GiftPicker from '../credits/GiftPicker';
import PostGifts from '../credits/PostGifts';
import ReactionButtons from './ReactionButtons';
import SaveButton from './SaveButton';
import TeamButton from './TeamButton';
import { useTranslation } from 'react-i18next';

// Fonction / Composant PostActions.
export default function PostActions({ post }) {
  const { t } = useTranslation();
  const { openComments, currentUser, requireSignIn, navigate } = useApp();
  const [isGifting, setIsGifting] = useState(false);
  const { replyCount } = usePost(post);

  return (
    <footer className="idea-actions">
      <ReactionButtons post={post} />
      <button
        type="button"
        className="reply-button"
        onClick={() => openComments(post)}
        aria-haspopup="dialog"
      >
        {pluralise(replyCount, 'reply', 'replies')}
      </button>
      <PostGifts post={post} />
      {post.author.userId !== currentUser?.userId && (
        <button
          type="button"
          className="gift-button"
          onClick={() => requireSignIn('send gifts') && setIsGifting(true)}
          aria-haspopup="dialog"
        >
          <Gift size={14} strokeWidth={2.4} aria-hidden="true" />
          {t('Gift')}
        </button>
      )}
      {post.author.userId === currentUser?.userId && (
        <button type="button" className="gift-button" onClick={() => navigate(`${SHARE_ROUTE}/${post.postId}`)}>
          <Pencil size={14} strokeWidth={2.4} aria-hidden="true" /> {t('Edit')}
        </button>
      )}
      {post.author.userId === currentUser?.userId && post.status === 'ACTIVE' && <TeamButton post={post} />}
      <SaveButton post={post} />
      {/* In document.body: a card that moves on hover would otherwise move the dialog with it. */}
      {isGifting && createPortal(<GiftPicker post={post} onClose={() => setIsGifting(false)} />, document.body)}
    </footer>
  );
}
