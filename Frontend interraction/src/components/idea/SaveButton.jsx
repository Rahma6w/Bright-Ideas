import { Star } from 'lucide-react';
import { useSaveIdea } from '../../hooks/useSaveIdea';

export default function SaveButton({ ideaId }) {
  const { isSaved, toggleSave } = useSaveIdea(ideaId);

  return (
    <button
      type="button"
      className={`save-button ${isSaved ? 'is-saved' : ''}`}
      aria-pressed={isSaved}
      onClick={toggleSave}
    >
      <Star size={14} strokeWidth={2.4} fill={isSaved ? 'currentColor' : 'none'} aria-hidden="true" />
      {isSaved ? 'Saved' : 'Save'}
    </button>
  );
}
