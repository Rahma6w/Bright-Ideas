// Bright Ideas — Composant React (GiftTiers) du domaine credits.
import GiftIcon from './GiftIcon';
import { formatNumber } from '../../utils/format';
import { useTranslation } from 'react-i18next';

/** The seven gifts as selectable cards. `isDisabled(gift)` greys a gift out, `hint(gift)` explains why. */
export default function GiftTiers({ gifts, selected, onSelect, isDisabled = () => false, hint = () => '' }) {
  const { t } = useTranslation();
  return (
    <ul className="gift-tiers" role="radiogroup" aria-label={t('Choose a gift')}>
      {gifts.map((gift) => {
        const disabled = isDisabled(gift);
        return (
          <li key={gift.id}>
            <button
              type="button"
              role="radio"
              aria-checked={selected === gift.id}
              className={`gift-tier ${selected === gift.id ? 'is-selected' : ''}`}
              disabled={disabled}
              onClick={() => onSelect(gift.id)}
            >
              <span className="gift-tier__icon"><GiftIcon id={gift.id} size={48} /></span>
              <span className="gift-tier__name">{gift.name}</span>
              <span className="gift-tier__price">{gift.price === 0 ? t('Free') : `${formatNumber(gift.price)} Sparks`}</span>
              <span className="gift-tier__hint">{hint(gift) || `+${gift.boostPoints} boost`}</span>
            </button>
          </li>
        );
      })}
    </ul>
  );
}
