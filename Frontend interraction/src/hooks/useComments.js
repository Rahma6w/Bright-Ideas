import { useCallback } from 'react';
import { useApp } from '../context/AppContext';
import { createComment, getComments } from '../services/commentService';
import { useAsync } from './useAsync';

/** Replies of one idea: service data plus replies written in this session. */
export function useComments(idea) {
  const { addedComments, currentUser, dispatch, showToast } = useApp();
  const load = useCallback(() => getComments(idea.id), [idea.id]);
  const { data, error, isLoading } = useAsync(load);
  const added = addedComments[idea.id] ?? [];
  const loaded = data ?? [];

  /** Returns true when the reply was added. Blank text is rejected. */
  const addComment = async (body) => {
    if (!body.trim() || !currentUser) return false;
    try {
      const comment = await createComment({ ideaId: idea.id, author: currentUser, body });
      dispatch({ type: 'comment/added', comment });
      showToast('Your reply was added');
      return true;
    } catch {
      showToast('Your reply could not be sent. Please try again.');
      return false;
    }
  };

  const totalCount = idea.replyCount + added.length;

  return {
    comments: [...loaded, ...added],
    totalCount,
    olderCount: data ? Math.max(0, idea.replyCount - loaded.length) : 0,
    isLoading,
    error,
    addComment,
  };
}

/** Reply total for a card, without loading the replies themselves. */
export function useReplyCount(idea) {
  const { addedComments } = useApp();
  return idea.replyCount + (addedComments[idea.id]?.length ?? 0);
}
