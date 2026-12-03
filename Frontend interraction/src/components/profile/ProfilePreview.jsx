import { X } from 'lucide-react';
import { useCallback, useRef } from 'react';
import { HOME_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { useDialog } from '../../hooks/useDialog';
import { getUserProfile } from '../../services/userService';
import { formatNumber } from '../../utils/format';
import Avatar from '../common/Avatar';
import LoadingSpinner from '../common/LoadingSpinner';

function ProfileDialog({ userId, onClose }) {
  const { updateFilters, navigate, closeComments } = useApp();
  const ref = useRef(null);
  useDialog(ref, onClose);
  const load = useCallback(() => getUserProfile(userId), [userId]);
  const { data: user, error } = useAsync(load);

  const showIdeas = () => {
    updateFilters({ search: user.name, category: 'All', timeRange: 'all' });
    closeComments();
    onClose();
    navigate(HOME_ROUTE);
    window.scrollTo(0, 0);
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
            <button type="button" className="button button--primary" onClick={showIdeas}>
              See their ideas
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default function ProfilePreview() {
  const { profileUserId, closeProfile } = useApp();
  if (!profileUserId) return null;
  return <ProfileDialog key={profileUserId} userId={profileUserId} onClose={closeProfile} />;
}
