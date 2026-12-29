// Bright Ideas — Composant React (ProfileCard) du domaine profile.
import MuralArt from '../common/MuralArt';
import { Flag } from 'lucide-react';
import { useState } from 'react';
import { useApp } from '../../context/AppContext';
import ReportDialog from '../post/ReportDialog';
import { pluralise } from '../../utils/format';
import Avatar from '../common/Avatar';
import { useTranslation } from 'react-i18next';

const joined = (date) => new Date(date).toLocaleDateString('en-US', { month: 'long', year: 'numeric' });

// Fonction / Composant ProfileCard.
export default function ProfileCard({ profile, onEdit }) {
  const { t } = useTranslation();
  const { currentUser, requireSignIn } = useApp();
  const [isReporting, setIsReporting] = useState(false);
  const canReport = currentUser?.userId !== profile.userId;
  return (
    <section className="card profile-card">
      <MuralArt />
      <div className="profile-card__tools">
      {canReport && (
        <button type="button" className="button button--secondary profile-card__report"
          onClick={() => requireSignIn('report a profile') && setIsReporting(true)}>
          <Flag size={14} aria-hidden="true" /> {t('Report profile')}
        </button>
      )}
      {onEdit && (
        <button type="button" className="button button--secondary profile-card__edit" onClick={onEdit}>
          {t('Edit profile')}
        </button>
      )}
      </div>
      <div className="profile-card__header">
        <Avatar user={profile} size={64} />
        <div>
          <h2 className="profile-card__name">{profile.name}</h2>
          <p className="muted">@{profile.username} · {pluralise(profile.reputation, 'reputation point')}</p>
          {currentUser?.userId === profile.userId && currentUser.email && <p className="muted">{currentUser.email}</p>}
        </div>
      </div>
      {profile.bio && <p>{profile.bio}</p>}
      {profile.badges.length > 0 && (
        <ul className="profile-card__badges">
          {profile.badges.map((badge) => <li key={badge} className="badge">✦ {badge}</li>)}
        </ul>
      )}
      <ul className="profile-stats">
        <li><strong>{profile.postCount}</strong><span>{t('Ideas')}</span></li>
        <li><strong>{profile.likesReceived ?? 0}</strong><span>{t('Likes received')}</span></li>
        <li><strong>{profile.supportingCount}</strong><span>{t('Supporting')}</span></li>
        <li><strong>{profile.commentCount}</strong><span>{t('Replies')}</span></li>
      </ul>
      <p className="muted">
        {profile.location && `${profile.location} · `}
        Joined {joined(profile.createdAt)} · {pluralise(profile.postCount, 'idea')} shared
      </p>
      {isReporting && (
        <ReportDialog targetType="PROFILE" targetId={profile.userId} targetLabel={`@${profile.username}`} onClose={() => setIsReporting(false)} />
      )}
    </section>
  );
}
