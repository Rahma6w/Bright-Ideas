import EmptyState from '../components/common/EmptyState';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';

export default function PlaceholderPage({ title }) {
  const { navigate } = useApp();

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{title}</h1>
      </header>
      <EmptyState
        title="This space is still being built"
        message="This destination is a placeholder while the Home Feed is developed."
        actionLabel="Back to home feed"
        onAction={() => navigate(HOME_ROUTE)}
      />
    </div>
  );
}
