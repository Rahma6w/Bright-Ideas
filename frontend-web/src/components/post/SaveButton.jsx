import { Star } from 'lucide-react';
import { useSavePost } from '../../hooks/usePost';

export default function SaveButton({ post }) {
  const { isSaved, toggleSave } = useSavePost(post);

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
