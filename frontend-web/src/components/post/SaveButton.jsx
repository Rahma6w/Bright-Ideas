// Bright Ideas — Composant React (SaveButton) du domaine post.
import { Star } from 'lucide-react';
import { useSavePost } from '../../hooks/usePost';
import { useTranslation } from 'react-i18next';

// Fonction / Composant SaveButton.
export default function SaveButton({ post }) {
  const { t } = useTranslation();
  const { isSaved, toggleSave } = useSavePost(post);

  return (
    <button
      type="button"
      className={`save-button ${isSaved ? 'is-saved' : ''}`}
      aria-pressed={isSaved}
      onClick={toggleSave}
    >
      <Star size={14} strokeWidth={2.4} fill={isSaved ? 'currentColor' : 'none'} aria-hidden="true" />
      {isSaved ? t('Saved') : t('Save')}
    </button>
  );
}
