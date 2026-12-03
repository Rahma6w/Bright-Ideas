/** Local application state for everything the user does in this session. */
export const initialState = {
  reactions: {}, //       { [ideaId]: 'fire' | 'ice' }  -> at most one per idea
  savedIds: [], //        most recently saved first
  addedComments: {}, //   { [ideaId]: Comment[] }
};

export function appReducer(state, action) {
  switch (action.type) {
    case 'reaction/toggled': {
      const { ideaId, reaction } = action;
      const { [ideaId]: current, ...others } = state.reactions;
      // Same button again removes it; the other button replaces it.
      const reactions = current === reaction ? others : { ...others, [ideaId]: reaction };
      return { ...state, reactions };
    }
    case 'save/toggled': {
      const { ideaId } = action;
      const savedIds = state.savedIds.includes(ideaId)
        ? state.savedIds.filter((id) => id !== ideaId)
        : [ideaId, ...state.savedIds];
      return { ...state, savedIds };
    }
    case 'comment/added': {
      const { comment } = action;
      const existing = state.addedComments[comment.ideaId] ?? [];
      return {
        ...state,
        addedComments: { ...state.addedComments, [comment.ideaId]: [...existing, comment] },
      };
    }
    default:
      return state;
  }
}
