import { useApp } from '../../context/AppContext';
import { useReplyCount } from '../../hooks/useComments';
import { pluralise } from '../../utils/format';
import ReactionButtons from './ReactionButtons';
import SaveButton from './SaveButton';

export default function IdeaActions({ idea }) {
  const { openComments } = useApp();
  const replyCount = useReplyCount(idea);

  return (
    <footer className="idea-actions">
      <ReactionButtons idea={idea} />
      <button
        type="button"
        className="reply-button"
        onClick={() => openComments(idea)}
        aria-haspopup="dialog"
      >
        {pluralise(replyCount, 'reply', 'replies')}
      </button>
      <SaveButton ideaId={idea.id} />
    </footer>
  );
}
