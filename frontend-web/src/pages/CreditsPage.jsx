// Bright Ideas — Page React (CreditsPage) représentant un écran principal de l'interface Web.
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import GiftIcon from '../components/credits/GiftIcon';
import CardPaymentModal from '../components/credits/CardPaymentModal';
import { formatDinars } from '../config/gifts';
import { useApp } from '../context/AppContext';
import { useAsync } from '../hooks/useAsync';
import { useCatalog } from '../hooks/useCredits';
import { formatNumber, formatRelativeTime } from '../utils/format';
import { useTranslation } from 'react-i18next';

// Fonction / Composant HistoryRow.
function HistoryRow({ item }) {
  return (
    <li className="history__row">
      <span className="history__main">
        {item.gift && <GiftIcon id={item.gift} size={28} />}
        <span>
          {item.description}
          <small className="history__time">{formatRelativeTime(item.createdAt)}</small>
        </span>
      </span>
      <span className={`history__amount ${item.amount < 0 ? 'is-spent' : ''}`}>
        {item.amount > 0 ? '+' : item.amount < 0 ? '−' : ''}{item.amount === 0 ? '' : formatNumber(Math.abs(item.amount))}
      </span>
    </li>
  );
}

// Fonction / Composant CreditsContent.
function CreditsContent() {
  const { t } = useTranslation();
  const { setCurrentUser, showToast } = useApp();
  const catalog = useCatalog();
  const load = useCallback(() => api.getCreditsSummary(), []);
  const { data, error, isLoading } = useAsync(load);
  const [summary, setSummary] = useState(null);
  const [buying, setBuying] = useState(null);
  const [paying, setPaying] = useState(null);

  useEffect(() => {
    if (data) setSummary(data);
  }, [data]);

  // Gestionnaire buy.
  const buy = async (pack) => {
    setBuying(pack.id);
        try {
          const updated = await api.buySparks(pack.id);
          setSummary(updated);
          setCurrentUser((user) => (user ? { ...user, credits: updated.balance } : user));
          showToast(`${formatNumber(pack.sparks)} demo Sparks added`);
          setPaying(null);
        } catch (problem) {
      showToast(problem.message);
    } finally {
      setBuying(null);
    }
  };

  if (isLoading || !catalog) return <LoadingSpinner label={t('Loading your Sparks…')} />;
  if (error) return <p role="alert">{error.message}</p>;
  const current = summary ?? data;
  const purchases = current.history.filter((item) => item.kind === 'PURCHASE');
  const gifts = current.history.filter((item) => item.kind !== 'PURCHASE');

  return (
    <>
      <section className="credits-balance" aria-label={t('Balance')}>
        <p className="credits-balance__label">{t('Your balance')}</p>
        <p className="credits-balance__amount">{formatNumber(current.balance)} Sparks</p>
      </section>

      <section aria-labelledby="packs-title">
        <h2 id="packs-title" className="credits-heading">{t('Get Sparks')}</h2>
        <ul className="pack-grid">
          {catalog.packs.map((pack) => (
            <li key={pack.id} className="pack">
              <p className="pack__tagline">{pack.tagline}</p>
              <p className="pack__sparks">{formatNumber(pack.sparks)} Sparks</p>
              <p className="pack__price">{formatDinars(pack.priceMillimes)}</p>
              <button
                type="button"
                className="button button--secondary"
                disabled={buying !== null}
                onClick={() => setPaying(pack)}
              >
                {buying === pack.id ? t('Adding…') : t('Simulate purchase')}
              </button>
            </li>
          ))}
        </ul>
        <p className="credits-note">{t('Demo only · No payment collected')}</p>
      </section>

      <section aria-labelledby="purchases-title">
        <h2 id="purchases-title" className="credits-heading">{t('Recent purchases')}</h2>
        {purchases.length === 0 ? (
          <p className="credits-note">{t('No top-ups yet.')}</p>
        ) : (
          <ul className="history">
            {purchases.map((item) => (
              <HistoryRow key={item.id} item={item} />
            ))}
          </ul>
        )}
      </section>

      <section aria-labelledby="gifts-title">
        <h2 id="gifts-title" className="credits-heading">{t('Gifts sent & received')}</h2>
        {gifts.length === 0 ? (
          <p className="credits-note">{t('No gifts yet. Press “Gift” under an idea to send your first one.')}</p>
        ) : (
          <ul className="history">
            {gifts.map((item) => (
              <HistoryRow key={item.id} item={item} />
            ))}
          </ul>
        )}
        <p className="credits-note">{t('Sparks are simulated, non-transferable and have no cash value.')}</p>
      </section>
      {paying && (
        <CardPaymentModal
          pack={paying}
          isPaying={buying !== null}
          onPay={() => buy(paying)}
          onClose={() => setPaying(null)}
        />
      )}
    </>
  );
}

// Fonction / Composant CreditsPage.
export default function CreditsPage() {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();
  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{t('Sparks')}</h1>
        <p className="page__subtitle">{t('Community credits to support ideas you love.')}</p>
      </header>
      {currentUser ? (
        <CreditsContent key={currentUser.userId} />
      ) : (
        <EmptyState
          title={t('Sign in to see your Sparks')}
          message={t('Sparks belong to your account.')}
          actionLabel={t('Sign in')}
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}
