// Bright Ideas — Composant React (ProfilePreview) du domaine profile.
import { useCallback, useRef } from 'react';
import { Flag, X } from 'lucide-react';
import { useState } from 'react';
import ReportDialog from '../post/ReportDialog';
import { api } from '../../api';
import { ALL_CATEGORIES } from '../../config/categories';
import { HOME_ROUTE, PROFILE_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { useDialog } from '../../hooks/useDialog';
import { formatNumber } from '../../utils/format';
import Avatar from '../common/Avatar';
import LoadingSpinner from '../common/LoadingSpinner';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ProfileDialog.
function ProfileDialog({ userId, onClose }) {
  const { t } = useTranslation();
  const { currentUser, updateFilters, navigate, closeComments, requireSignIn } = useApp();
  const [isReporting, setIsReporting] = useState(false);
  const ref = useRef(null);
  useDialog(ref, onClose);
  const load = useCallback(() => api.getProfile(userId), [userId]);
  const { data: user, error } = useAsync(load);

  // Gestionnaire leaveTo.
  const leaveTo = (route) => {
    closeComments();
    onClose();
    navigate(route);
    window.scrollTo(0, 0);
  };

  // Gestionnaire showIdeas.
  const showIdeas = () => {
    updateFilters({ search: user.name, category: ALL_CATEGORIES, timeRange: 'ALL' });
    leaveTo(HOME_ROUTE);
  };

  return (
    <>
    <div className="modal">
      <div className="backdrop" onClick={onClose} />
      <div
        ref={ref}
        className="modal__panel"
        role="dialog"
        aria-modal="true"
        aria-label={user ? `${user.name}’s profile` : t('Profile')}
        tabIndex={-1}
      >
        <button type="button" className="icon-button modal__close" onClick={onClose} aria-label={t('Close profile')}>
          <X size={18} aria-hidden="true" />
        </button>
        {error && <p role="alert">{t('This profile could not be loaded.')}</p>}
        {!user && !error && <LoadingSpinner label={t('Loading profile…')} />}
        {user && (
          <div className="profile">
            <Avatar user={user} size={72} />
            <h2 className="profile__name">{user.name}</h2>
            <p className="profile__points">{formatNumber(user.reputation)} reputation points</p>
            <p className="profile__bio">{user.bio}</p>
            {currentUser?.userId !== user.userId && (
              <button type="button" className="button button--secondary profile-card__report"
                onClick={() => requireSignIn('report a profile') && setIsReporting(true)}>
                <Flag size={14} aria-hidden="true" /> {t('Report profile')}
              </button>
            )}
            <button type="button" className="button button--primary" onClick={showIdeas}>
              {t('See their ideas')}
            </button>
            <button
              type="button"
              className="button button--secondary"
              onClick={() => leaveTo(`${PROFILE_ROUTE}/${user.userId}`)}
            >
              {t('View full profile')}
            </button>
          </div>
        )}
      </div>
    </div>
    {isReporting && user && (
      <ReportDialog targetType="PROFILE" targetId={user.userId} targetLabel={user.username ? `@${user.username}` : user.name} onClose={() => setIsReporting(false)} />
    )}
    </>
  );
}

// Fonction / Composant ProfilePreview.
export default function ProfilePreview() {
  const { profileUserId, closeProfile } = useApp();
  if (!profileUserId) return null;
  return <ProfileDialog key={profileUserId} userId={profileUserId} onClose={closeProfile} />;
}
