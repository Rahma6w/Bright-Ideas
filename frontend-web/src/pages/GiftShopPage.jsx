// Bright Ideas — Page React (GiftShopPage) représentant un écran principal de l'interface Web.
import { useState } from 'react';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import GiftTiers from '../components/credits/GiftTiers';
import SendToMemberModal from '../components/credits/SendToMemberModal';
import { useApp } from '../context/AppContext';
import { useCatalog } from '../hooks/useCredits';
import { formatNumber } from '../utils/format';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ShopContent.
function ShopContent() {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();
  const catalog = useCatalog();
  const [selected, setSelected] = useState(null);
  const [isChoosingRecipient, setIsChoosingRecipient] = useState(false);

  if (!catalog) return <LoadingSpinner label={t('Opening the gift shop…')} />;
  const gift = catalog.gifts.find((item) => item.id === selected);

  return (
    <>
      <section className="credits-balance" aria-label={t('Balance')}>
        <p className="credits-balance__label">{t('You have')}</p>
        <p className="credits-balance__amount">{formatNumber(currentUser.credits)} Sparks</p>
        <button type="button" className="button button--secondary" onClick={() => navigate('credits')}>
          {t('Get more Sparks')}
        </button>
      </section>

      <GiftTiers gifts={catalog.gifts} selected={selected} onSelect={setSelected} />

      <div className="gift-shop__actions">
        <button type="button" className="button button--primary" disabled={!gift} onClick={() => setIsChoosingRecipient(true)}>
          {gift ? `Choose recipient for ${gift.name}` : t('Choose a gift')}
        </button>
        <p className="credits-note">
          {t('Support, not investment — gifts have no cash value. To gift an idea, press “Gift” under it in the feed.')}
        </p>
      </div>

      {isChoosingRecipient && gift && <SendToMemberModal gift={gift} onClose={() => setIsChoosingRecipient(false)} />}
    </>
  );
}

// Fonction / Composant GiftShopPage.
export default function GiftShopPage() {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();
  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{t('Gift shop')}</h1>
        <p className="page__subtitle">{t('A small light for the people behind the ideas.')}</p>
      </header>
      {currentUser ? (
        <ShopContent />
      ) : (
        <EmptyState title={t('Sign in to send gifts')} message={t('Gifts are sent from your account.')} actionLabel={t('Sign in')} onAction={() => navigate('signin')} />
      )}
    </div>
  );
}
