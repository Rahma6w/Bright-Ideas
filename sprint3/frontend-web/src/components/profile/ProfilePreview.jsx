import { useCallback, useRef, useState } from 'react';
import { Flag, X } from 'lucide-react';
import { api } from '../../api';
import { ALL_CATEGORIES } from '../../config/categories';
import { HOME_ROUTE, PROFILE_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { useDialog } from '../../hooks/useDialog';
import { formatNumber } from '../../utils/format';
import Avatar from '../common/Avatar';
import LoadingSpinner from '../common/LoadingSpinner';
import ReportDialog from '../post/ReportDialog';

function ProfileDialog({ userId, onClose }) {
  const { currentUser, updateFilters, navigate, closeComments, requireSignIn } = useApp();
  const ref = useRef(null);
  const [isReporting, setIsReporting] = useState(false);
  useDialog(ref, onClose);
  const load = useCallback(() => api.getProfile(userId), [userId]);
  const { data: user, error } = useAsync(load);

  const leaveTo = (route) => {
    closeComments();
    onClose();
    navigate(route);
    window.scrollTo(0, 0);
  };

  const showIdeas = () => {
    updateFilters({ search: user.name, category: ALL_CATEGORIES, timeRange: 'ALL' });
    leaveTo(HOME_ROUTE);
  };

  const reportProfile = () => {
    if (requireSignIn('report a profile')) setIsReporting(true);
  };

  return (
    <div className="modal">
      <div className="backdrop" onClick={onClose} />
      <div
        ref={ref}
        className="modal__panel"
        role="dialog"
        aria-modal="true"
        aria-label={user ? `${user.name}’s profile` : 'Profile'}
        tabIndex={-1}
      >
        <button type="button" className="icon-button modal__close" onClick={onClose} aria-label="Close profile">
          <X size={18} aria-hidden="true" />
        </button>
        {error && <p role="alert">This profile could not be loaded.</p>}
        {!user && !error && <LoadingSpinner label="Loading profile…" />}
        {user && (
          <div className="profile">
            <Avatar user={user} size={72} />
            <h2 className="profile__name">{user.name}</h2>
            <p className="profile__points">{formatNumber(user.reputation)} reputation points</p>
            <p className="profile__bio">{user.bio}</p>
            {currentUser?.userId !== user.userId && (
              <button type="button" className="button button--secondary profile-card__report" onClick={reportProfile}>
                <Flag size={14} aria-hidden="true" />
                Report profile
              </button>
            )}
            <button type="button" className="button button--primary" onClick={showIdeas}>
              See their ideas
            </button>
            <button
              type="button"
              className="button button--secondary"
              onClick={() => leaveTo(`${PROFILE_ROUTE}/${user.userId}`)}
            >
              View full profile
            </button>
          </div>
        )}
      </div>
      {isReporting && user && (
        <ReportDialog
          targetType="PROFILE"
          targetId={user.userId}
          targetLabel={`@${user.username}`}
          onClose={() => setIsReporting(false)}
        />
      )}
    </div>
  );
}

export default function ProfilePreview() {
  const { profileUserId, closeProfile } = useApp();
  if (!profileUserId) return null;
  return <ProfileDialog key={profileUserId} userId={profileUserId} onClose={closeProfile} />;
}
