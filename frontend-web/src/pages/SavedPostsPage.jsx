// Bright Ideas — Page React (SavedPostsPage) représentant un écran principal de l'interface Web.
import PostList from '../components/feed/PostList';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { api } from '../api';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { useAsync } from '../hooks/useAsync';
import { useTranslation } from 'react-i18next';

// Fonction / Composant SavedContent.
function SavedContent() {
  const { t } = useTranslation();
  const { navigate, postChanges } = useApp();
  const { data, error, isLoading } = useAsync(api.getSavedPosts);

  if (isLoading) return <LoadingSpinner label={t('Loading saved ideas…')} />;
  if (error) return <p role="alert">{t('Saved ideas could not be loaded.')}</p>;
  // A card disappears as soon as it is unsaved, without reloading.
  const posts = data.filter((post) => postChanges[post.postId]?.saved !== false);
  if (posts.length === 0) {
    return (
      <EmptyState
        title={t('Nothing saved yet')}
        message={t('Select “Save” on any idea and it will wait for you here.')}
        actionLabel={t('Browse the home feed')}
        onAction={() => navigate(HOME_ROUTE)}
      />
    );
  }
  return <PostList posts={posts} />;
}

// Fonction / Composant SavedPostsPage.
export default function SavedPostsPage() {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{t('Saved')}</h1>
        <p className="page__subtitle">{t('Ideas you keep close.')}</p>
      </header>
      {currentUser ? (
        <SavedContent />
      ) : (
        <EmptyState
          title={t('Sign in to keep ideas')}
          message={t('Saved ideas belong to your account.')}
          actionLabel={t('Sign in')}
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}
