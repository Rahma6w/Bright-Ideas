import { useApp } from '../../context/AppContext';
import { formatNumber } from '../../utils/format';

export default function CreditsCard() {
  const { currentUser } = useApp();

  return (
    <section className="credits-card" aria-label="Available credits">
      <h2 className="credits-card__title">A little support goes far.</h2>
      <p className="credits-card__amount">
        {currentUser ? formatNumber(currentUser.credits) : '—'} credits
      </p>
      <p className="credits-card__note">Give a spark. Keep ideas moving.</p>
    </section>
  );
}
