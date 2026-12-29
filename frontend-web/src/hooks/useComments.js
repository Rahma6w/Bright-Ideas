// Bright Ideas — Hook React personnalisé (useComments) mutualisant la logique d'état ou d'appel API.
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import { useApp } from '../context/AppContext';
import { useAsync } from './useAsync';
import { usePost } from './usePost';

/** Replies of one post. */
export function useComments(post) {
  const { changePost, requireSignIn, showToast } = useApp();
  const load = useCallback(() => api.getComments(post.postId), [post.postId]);
  const { data, error, isLoading } = useAsync(load);
  const [added, setAdded] = useState([]);
  const replyCount = usePost(post).replyCount;
  const comments = [...(data ?? []), ...added];

  // The server list is the truth for the number shown on the card.
  useEffect(() => {
    if (data) changePost(post.postId, { replyCount: data.length + added.length });
  }, [data, added.length, post.postId, changePost]);

  /** Returns true when the reply was added. Blank text is rejected. */
  const addComment = async (body) => {
    if (!body.trim() || !requireSignIn('join the conversation')) return false;
    try {
      const comment = await api.createComment(post.postId, body.trim());
      setAdded((list) => [...list, comment]);
      showToast('Your reply was added');
      return true;
    } catch (failure) {
      showToast(failure.message);
      return false;
    }
  };

  return {
    comments,
    totalCount: data ? comments.length : replyCount,
    isLoading,
    error,
    addComment,
  };
}
