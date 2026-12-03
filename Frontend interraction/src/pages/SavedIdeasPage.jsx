import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import IdeaList from '../components/feed/IdeaList';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { useSavedIdeas } from '../hooks/useSavedIdeas';

function SavedContent() {
  const { navigate } = useApp();
  const { ideas, error, isLoading } = useSavedIdeas();

  if (isLoading) return <LoadingSpinner label="Loading saved ideas…" />;
  if (error) return <p role="alert">Saved ideas could not be loaded.</p>;
  if (ideas.length === 0) {
    return (
      <EmptyState
        title="Nothing saved yet"
        message="Select “Save” on any idea and it will wait for you here."
        actionLabel="Browse the home feed"
        onAction={() => navigate(HOME_ROUTE)}
      />
    );
  }
  return <IdeaList ideas={ideas} />;
}

export default function SavedIdeasPage() {
  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">Saved &amp; favourites</h1>
        <p className="page__subtitle">Saved ideas stay here until the page is reloaded.</p>
      </header>
      <SavedContent />
    </div>
  );
}
