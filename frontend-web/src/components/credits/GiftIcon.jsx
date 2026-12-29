// Bright Ideas — Composant React (GiftIcon) du domaine credits.
import { GIFT_IMAGES } from '../../config/gifts';

/** The picture of one gift. Decorative: the name is always written next to it. */
export default function GiftIcon({ id, size = 40 }) {
  const src = GIFT_IMAGES[id];
  if (!src) return null;
  return <img className="gift-icon" src={src} width={size} height={size} alt="" draggable="false" />;
}
