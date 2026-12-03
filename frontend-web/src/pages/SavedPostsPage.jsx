import PostList from '../components/feed/PostList';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { api } from '../api';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { useAsync } from '../hooks/useAsync';

function SavedContent() {
  const { navigate, postChanges } = useApp();
  const { data, error, isLoading } = useAsync(api.getSavedPosts);

  if (isLoading) return <LoadingSpinner label="Loading saved ideas…" />;
  if (error) return <p role="alert">Saved ideas could not be loaded.</p>;
  // A card disappears as soon as it is unsaved, without reloading.
  const posts = data.filter((post) => postChanges[post.postId]?.saved !== false);
  if (posts.length === 0) {
    return (
      <EmptyState
        title="Nothing saved yet"
        message="Select “Save” on any idea and it will wait for you here."
        actionLabel="Browse the home feed"
        onAction={() => navigate(HOME_ROUTE)}
      />
    );
  }
  return <PostList posts={posts} />;
}

export default function SavedPostsPage() {
  const { currentUser, navigate } = useApp();

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">Saved &amp; favourites</h1>
        <p className="page__subtitle">Ideas you keep close.</p>
      </header>
      {currentUser ? (
        <SavedContent />
      ) : (
        <EmptyState
          title="Sign in to keep ideas"
          message="Saved ideas belong to your account."
          actionLabel="Sign in"
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}
