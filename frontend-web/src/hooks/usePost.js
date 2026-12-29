// Bright Ideas — Hook React personnalisé (usePost) mutualisant la logique d'état ou d'appel API.
import i18n from '../i18n';
import { useState } from 'react';
import { api } from '../api';
import { useApp } from '../context/AppContext';

/** A post as it is now: what was loaded, plus what the member changed since. */
export function usePost(post) {
  const { postChanges } = useApp();
  return { ...post, ...postChanges[post.postId] };
}

// Fonction / Composant useReactions.
export function useReactions(post) {
  const { changePost, requireSignIn, showToast } = useApp();
  const current = usePost(post);
  const [isSending, setIsSending] = useState(false);

  // Same button again removes the reaction; the other button replaces it.
  const toggleReaction = async (type) => {
    if (isSending || !requireSignIn('react to ideas')) return;
    setIsSending(true);
    try {
      const updated = current.viewerReaction === type
        ? await api.removeReaction(post.postId)
        : await api.react(post.postId, type);
      changePost(post.postId, { reactions: updated.reactions, viewerReaction: updated.viewerReaction });
    } catch (error) {
      showToast(error.message);
    } finally {
      setIsSending(false);
    }
  };

  return {
    activeReaction: current.viewerReaction,
    counts: current.reactions,
    isDisabled: !current.communityReactionEnabled,
    toggleReaction,
  };
}

// Fonction / Composant useSavePost.
export function useSavePost(post) {
  const { markSaved, requireSignIn, showToast } = useApp();
  const isSaved = Boolean(usePost(post).saved);
  const [isSending, setIsSending] = useState(false);

  // Gestionnaire toggleSave.
  const toggleSave = async () => {
    if (isSending || !requireSignIn('save ideas')) return;
    setIsSending(true);
    try {
      await (isSaved ? api.unsavePost(post.postId) : api.savePost(post.postId));
      markSaved(post.postId, !isSaved);
      showToast(isSaved ? i18n.t('Removed from Saved') : i18n.t('Saved to Saved'));
    } catch (error) {
      showToast(error.message);
    } finally {
      setIsSending(false);
    }
  };

  return { isSaved, toggleSave };
}
