import { useApp } from '../context/AppContext';

/**
 * Reaction state of one idea. Mock counts exclude the current user, so the
 * displayed count is the base count plus one for the active reaction.
 */
export function useReactions(idea) {
  const { reactions, dispatch } = useApp();
  const activeReaction = reactions[idea.id] ?? null;
  const countFor = (type) => idea.reactions[type] + (activeReaction === type ? 1 : 0);

  return {
    activeReaction,
    counts: { fire: countFor('fire'), ice: countFor('ice') },
    toggleReaction: (reaction) =>
      dispatch({ type: 'reaction/toggled', ideaId: idea.id, reaction }),
  };
}
