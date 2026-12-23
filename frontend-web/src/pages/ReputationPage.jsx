import { useEffect, useState } from 'react';
import { Award, Diamond, Pin, Star } from 'lucide-react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { useApp } from '../context/AppContext';
import { useAsync } from '../hooks/useAsync';
import { useTranslation } from 'react-i18next';

const BADGE_GROUPS = [
  { category: 'IDEAS_SHARED', title: 'For the ideas you share' },
  { category: 'SUPPORT_GIVEN', title: 'For the support you give' },
  { category: 'GETTING_STARTED', title: 'For getting started' },
  { category: 'GIFTS', title: 'For the gifts you give and receive' },
];

const MAX_SHOWN = 3;

function BadgeCard({ badge, onToggleShown }) {
  const { t } = useTranslation();
  const isEarned = badge.earned;
  const progressPercent = Math.min((badge.progress / badge.target) * 100, 100);
  const Icon = isEarned ? Star : Diamond;

  return (
    <article className={`reputation-card ${isEarned ? 'is-earned' : 'is-growing'}`}>
      <Icon className="reputation-card__icon" size={20} fill={isEarned ? 'currentColor' : 'none'} aria-hidden="true" />
      <h3 className="reputation-card__name">{badge.name}</h3>
      <p className="reputation-card__description">{badge.description}</p>
      <div
        className="reputation-card__progress"
        role="progressbar"
        aria-label={`${badge.name} progress`}
        aria-valuemin={0}
        aria-valuemax={badge.target}
        aria-valuenow={badge.progress}
      >
        <span style={{ width: `${progressPercent}%` }} />
      </div>
      <p className="reputation-card__status">
        {badge.progress} / {badge.target} · {isEarned ? t('Earned') : t('In progress')}
      </p>
      {isEarned && (
        <button
          type="button"
          className={`reputation-card__pin ${badge.displayed ? 'is-on' : ''}`}
          aria-pressed={badge.displayed}
          onClick={() => onToggleShown(badge)}
        >
          <Pin size={12} aria-hidden="true" /> {badge.displayed ? t('Shown on profile') : t('Show on profile')}
        </button>
      )}
    </article>
  );
}

function BadgeProgress() {
  const { t } = useTranslation();
  const { showToast, refreshNotifications } = useApp();
  const { data: loaded, error, isLoading } = useAsync(api.getMyBadges);
  const [badges, setBadges] = useState(null);
  useEffect(() => { if (loaded) setBadges(loaded); }, [loaded]);
  // Looking at the badges clears the new-badge counter in the menu.
  useEffect(() => { if (loaded) api.markBadgeNotificationsRead().then(refreshNotifications, () => {}); }, [loaded, refreshNotifications]);

  // The member picks up to 3 earned badges for their profile. Picking none shows them all.
  const toggleShown = (badge) => {
    const shown = badges.filter(({ displayed }) => displayed).map(({ name }) => name);
    const next = badge.displayed ? shown.filter((name) => name !== badge.name) : [...shown, badge.name];
    if (next.length > MAX_SHOWN) {
      showToast(`You can show up to ${MAX_SHOWN} badges on your profile.`);
      return;
    }
    api.setDisplayedBadges(next).then(setBadges, (failure) => showToast(failure.message));
  };

  if (isLoading || (loaded && !badges)) return <LoadingSpinner label={t('Loading your badges…')} />;
  if (error) return <p className="alert alert--error" role="alert">{error.message}</p>;

  const earnedCount = badges.filter(({ earned }) => earned).length;
  const growingCount = badges.length - earnedCount;

  return (
    <>
      <p className="reputation-page__summary">
        <Award size={18} aria-hidden="true" />
        <span>{earnedCount} badges earned · {growingCount} growing · A whole community ahead</span>
      </p>

      <p className="reputation-page__note">
        Choose up to {MAX_SHOWN} earned badges to show on your profile. If you choose none, all of them are shown.
      </p>

      {BADGE_GROUPS.map(({ category, title }) => (
        <section className="reputation-section" key={category} aria-labelledby={`heading-${category}`}>
          <h2 className="reputation-section__title" id={`heading-${category}`}>{t(title)}</h2>
          <div className="reputation-grid">
            {badges
              .filter((badge) => badge.category === category)
              .map((badge) => <BadgeCard badge={badge} key={badge.id} onToggleShown={toggleShown} />)}
          </div>
        </section>
      ))}

      <section className="reputation-nomination" aria-labelledby="nomination-title">
        <h2 className="reputation-nomination__title" id="nomination-title">
          {t('Notice someone making a difference?')}
        </h2>
        <p className="reputation-nomination__note">
          {t('Badge nominations are coming soon.')}
        </p>
        <div className="reputation-nomination__fields" aria-disabled="true">
          <label htmlFor="nomination-member">
            {t('Member handle')}
            <input id="nomination-member" type="text" placeholder={t('@member')} disabled />
          </label>
          <label htmlFor="nomination-badge">
            Badge
            <select id="nomination-badge" defaultValue="" disabled>
              <option value="" disabled>{t('Select a badge')}</option>
              {badges.map(({ id, name }) => <option value={id} key={id}>{name}</option>)}
            </select>
          </label>
        </div>
      </section>
    </>
  );
}

export default function ReputationPage() {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();

  return (
    <div className="page reputation-page">
      <header className="page__header reputation-page__header">
        <p className="reputation-page__eyebrow">{t('Reputation & badges')}</p>
        <h1 className="page__title">{t('Good contributions leave a mark.')}</h1>
        <p className="page__subtitle">
          {t('Recognition for sharing generously, showing up, and helping others grow.')}
        </p>
      </header>
      {currentUser ? (
        <BadgeProgress />
      ) : (
        <EmptyState
          title={t('Sign in to track your badges')}
          message={t('Your progress is earned through ideas you share and support you give.')}
          actionLabel={t('Sign in')}
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}
