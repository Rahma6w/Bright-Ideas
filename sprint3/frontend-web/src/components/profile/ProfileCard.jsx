import { useState } from 'react';
import { Flag } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { pluralise } from '../../utils/format';
import Avatar from '../common/Avatar';
import ReportDialog from '../post/ReportDialog';

const joined = (date) => new Date(date).toLocaleDateString('en-US', { month: 'long', year: 'numeric' });

export default function ProfileCard({ profile, onEdit }) {
  const { currentUser, requireSignIn } = useApp();
  const [isReporting, setIsReporting] = useState(false);
  const canReport = currentUser?.userId !== profile.userId;

  const reportProfile = () => {
    if (requireSignIn('report a profile')) setIsReporting(true);
  };

  return (
    <section className="card profile-card">
      <div className="profile-card__tools">
        {canReport && (
          <button type="button" className="button button--secondary profile-card__report" onClick={reportProfile}>
            <Flag size={14} aria-hidden="true" />
            Report profile
          </button>
        )}
        {onEdit && (
          <button type="button" className="button button--secondary profile-card__edit" onClick={onEdit}>
            Edit profile
          </button>
        )}
      </div>
      <div className="profile-card__header">
        <Avatar user={profile} size={64} />
        <div>
          <h2 className="profile-card__name">{profile.name}</h2>
          <p className="muted">@{profile.username} · {pluralise(profile.reputation, 'reputation point')}</p>
        </div>
      </div>
      {profile.bio && <p>{profile.bio}</p>}
      {profile.badges.length > 0 && (
        <ul className="profile-card__badges">
          {profile.badges.map((badge) => <li key={badge} className="badge">✦ {badge}</li>)}
        </ul>
      )}
      <p className="muted">
        {profile.location && `${profile.location} · `}
        Joined {joined(profile.createdAt)} · {pluralise(profile.postCount, 'idea')} shared
      </p>
      {isReporting && (
        <ReportDialog
          targetType="PROFILE"
          targetId={profile.userId}
          targetLabel={`@${profile.username}`}
          onClose={() => setIsReporting(false)}
        />
      )}
    </section>
  );
}
