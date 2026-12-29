// Bright Ideas — Composant React (GiftPicker) du domaine credits.
import { useCallback, useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { useCatalog, useSendGift } from '../../hooks/useCredits';
import { formatNumber } from '../../utils/format';
import LoadingSpinner from '../common/LoadingSpinner';
import Modal from '../common/Modal';
import GiftTiers from './GiftTiers';
import { useTranslation } from 'react-i18next';

/**
 * Opens on top of the feed when "Gift" is pressed on an idea: no page change.
 * The member only goes to the Credits page when a gift costs more than their Sparks (see useSendGift).
 */
export default function GiftPicker({ post, onClose }) {
  const { t } = useTranslation();
  const { currentUser, changePost } = useApp();
  const catalog = useCatalog();
  const load = useCallback(() => api.getPostGifts(post.postId), [post.postId]);
  const { data: state, error, isLoading } = useAsync(load);
  const { sendGift, isSending } = useSendGift();
  const [selected, setSelected] = useState(null);

  const balance = currentUser?.credits ?? 0;
  const gift = catalog?.gifts.find((item) => item.id === selected);

  const freeBlocked = state && (state.freeGiftUsed || state.freeGiftsLeftToday <= 0);
  const isDisabled = (item) => item.price === 0 && freeBlocked;
  // Gestionnaire hint.
  const hint = (item) => {
    if (item.price !== 0 || !state) return '';
    if (state.freeGiftUsed) return 'Already sent';
    if (state.freeGiftsLeftToday <= 0) return 'Back tomorrow';
    return '';
  };

  return (
    <Modal title={t('Send a gift')} onClose={onClose}>
      <div className="gift-picker">
        <p className="gift-picker__title">“{post.title}”</p>
        {!catalog || isLoading ? (
          <LoadingSpinner label={t('Loading gifts…')} />
        ) : error ? (
          <p role="alert">{error.message}</p>
        ) : (
          <>
            <p className="gift-picker__balance">
              You have <strong>{formatNumber(balance)} Sparks</strong>
              {state.boostTotal > 0 && <> · this idea has +{formatNumber(state.boostTotal)} boost</>}
            </p>
            <GiftTiers
              gifts={catalog.gifts}
              selected={selected}
              onSelect={setSelected}
              isDisabled={isDisabled}
              hint={hint}
            />
            <button
              type="button"
              className="button button--primary gift-picker__send"
              disabled={!gift || isSending}
              onClick={() => sendGift({ gift: gift.id, postId: post.postId }, (result) => {
                // The idea shows its new gifts at once, without reloading the feed.
                changePost(post.postId, { gifts: result.postGifts, boost: result.postBoost });
                onClose();
              })}
            >
              {gift ? `Send ${gift.name}` : t('Choose a gift')}
            </button>
            <p className="gift-picker__note">{t('Support, not investment — gifts have no cash value.')}</p>
          </>
        )}
      </div>
    </Modal>
  );
}
