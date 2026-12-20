import { Award, Diamond, Star } from 'lucide-react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { useApp } from '../context/AppContext';
import { useAsync } from '../hooks/useAsync';

const BADGE_GROUPS = [
  { category: 'IDEAS_SHARED', title: 'For the ideas you share' },
  { category: 'SUPPORT_GIVEN', title: 'For the support you give' },
];

function BadgeCard({ badge }) {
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
        {badge.progress} / {badge.target} · {isEarned ? 'Earned' : 'In progress'}
      </p>
    </article>
  );
}

function BadgeProgress() {
  const { data: badges, error, isLoading } = useAsync(api.getMyBadges);

  if (isLoading) return <LoadingSpinner label="Loading your badges…" />;
  if (error) return <p className="alert alert--error" role="alert">{error.message}</p>;

  const earnedCount = badges.filter(({ earned }) => earned).length;
  const growingCount = badges.length - earnedCount;

  return (
    <>
      <p className="reputation-page__summary">
        <Award size={18} aria-hidden="true" />
        <span>{earnedCount} badges earned · {growingCount} growing · A whole community ahead</span>
      </p>

      {BADGE_GROUPS.map(({ category, title }) => (
        <section className="reputation-section" key={category} aria-labelledby={`heading-${category}`}>
          <h2 className="reputation-section__title" id={`heading-${category}`}>{title}</h2>
          <div className="reputation-grid">
            {badges
              .filter((badge) => badge.category === category)
              .map((badge) => <BadgeCard badge={badge} key={badge.id} />)}
          </div>
        </section>
      ))}

      <section className="reputation-nomination" aria-labelledby="nomination-title">
        <h2 className="reputation-nomination__title" id="nomination-title">
          Notice someone making a difference?
        </h2>
        <p className="reputation-nomination__note">
          Badge nominations are coming soon.
        </p>
        <div className="reputation-nomination__fields" aria-disabled="true">
          <label htmlFor="nomination-member">
            Member handle
            <input id="nomination-member" type="text" placeholder="@member" disabled />
          </label>
          <label htmlFor="nomination-badge">
            Badge
            <select id="nomination-badge" defaultValue="" disabled>
              <option value="" disabled>Select a badge</option>
              {badges.map(({ id, name }) => <option value={id} key={id}>{name}</option>)}
            </select>
          </label>
        </div>
      </section>
    </>
  );
}

export default function ReputationPage() {
  const { currentUser, navigate } = useApp();

  return (
    <div className="page reputation-page">
      <header className="page__header reputation-page__header">
        <p className="reputation-page__eyebrow">Reputation &amp; badges</p>
        <h1 className="page__title">Good contributions leave a mark.</h1>
        <p className="page__subtitle">
          Recognition for sharing generously, showing up, and helping others grow.
        </p>
      </header>
      {currentUser ? (
        <BadgeProgress />
      ) : (
        <EmptyState
          title="Sign in to track your badges"
          message="Your progress is earned through ideas you share and support you give."
          actionLabel="Sign in"
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}
