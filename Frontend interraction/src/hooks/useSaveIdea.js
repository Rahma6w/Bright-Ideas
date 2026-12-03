import { useApp } from '../context/AppContext';

export function useSaveIdea(ideaId) {
  const { savedIds, dispatch, showToast } = useApp();
  const isSaved = savedIds.includes(ideaId);

  const toggleSave = () => {
    dispatch({ type: 'save/toggled', ideaId });
    showToast(isSaved ? 'Removed from Saved & favourites' : 'Saved to Saved & favourites');
  };

  return { isSaved, toggleSave };
}
