import { useApp } from '../../context/AppContext';
import { usePost } from '../../hooks/usePost';
import { pluralise } from '../../utils/format';
import ReactionButtons from './ReactionButtons';
import SaveButton from './SaveButton';

export default function PostActions({ post }) {
  const { openComments } = useApp();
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
      <SaveButton post={post} />
    </footer>
  );
}
