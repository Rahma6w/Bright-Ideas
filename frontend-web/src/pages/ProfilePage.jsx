import MuralArt from '../components/common/MuralArt';
import { useCallback, useState } from 'react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import ActivityFeed from '../components/profile/ActivityFeed';
import EditProfileModal from '../components/profile/EditProfileModal';
import ProfileCard from '../components/profile/ProfileCard';
import Workbench from '../components/profile/Workbench';
import { useApp } from '../context/AppContext';
import { useAsync } from '../hooks/useAsync';
import { useTranslation } from 'react-i18next';

/**
 * Sprint 1 - Page Profil : affiche la carte d'identité (ProfileCard), le portfolio (Workbench)
 * et le fil d'activité (ActivityFeed). Seul le propriétaire voit le bouton d'édition.
 */
function Profile({ userId, onChanged }) {
  const { t } = useTranslation();
  const { currentUser } = useApp();
  const isOwner = currentUser?.userId === userId;
  const load = useCallback(() => api.getProfile(userId), [userId]);
  const { data: profile, error, isLoading } = useAsync(load);
  const [isEditing, setIsEditing] = useState(false);

  if (isLoading) return <LoadingSpinner label={t('Loading profile…')} />;
  if (error) return <p className="alert alert--error" role="alert">{error.message}</p>;

  return (
    <>
      <ProfileCard profile={profile} onEdit={isOwner ? () => setIsEditing(true) : null} />
      <Workbench userId={userId} isOwner={isOwner} />
      <ActivityFeed profile={profile} />
      {isEditing && (
        <EditProfileModal
          onClose={() => setIsEditing(false)}
          onSaved={() => {
            setIsEditing(false);
            onChanged();
          }}
        />
      )}
    </>
  );
}

// Fonction / Composant ProfilePage.
export default function ProfilePage({ userId }) {
  const { t } = useTranslation();
  const { navigate } = useApp();
  // A new version reloads the profile after an edit.
  const [version, setVersion] = useState(0);

  return (
    <div className="page">
      <header className="hero">
        <MuralArt />
        <p className="hero__eyebrow">{t('A work in progress. Always.')}</p>
        <h1 className="hero__title">{t('Making room for better things.')}</h1>
      </header>
      {userId ? (
        <Profile key={version} userId={userId} onChanged={() => setVersion((value) => value + 1)} />
      ) : (
        <EmptyState
          title={t('Sign in to see your profile')}
          message={t('Guests can browse ideas and visit other members.')}
          actionLabel={t('Sign in')}
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}
