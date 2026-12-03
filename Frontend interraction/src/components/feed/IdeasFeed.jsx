import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import { useIdeas } from '../../hooks/useIdeas';
import { pluralise } from '../../utils/format';
import EmptyState from '../common/EmptyState';
import LoadingSpinner from '../common/LoadingSpinner';
import FeedPagination from './FeedPagination';
import IdeaList from './IdeaList';

export default function IdeasFeed({ filters, onReset }) {
  const search = useDebouncedValue(filters.search);
  const feed = useIdeas({ ...filters, search });

  if (feed.isInitialLoading) return <LoadingSpinner label="Gathering ideas…" />;

  if (feed.error && feed.ideas.length === 0) {
    return (
      <EmptyState
        title="Ideas could not be loaded"
        message="Something went wrong on the way. Please try again."
        actionLabel="Try again"
        onAction={feed.retry}
      />
    );
  }

  if (feed.ideas.length === 0) {
    return feed.isRefreshing ? (
      <LoadingSpinner label="Gathering ideas…" />
    ) : (
      <EmptyState
        title="No ideas match these filters"
        message="Try another category, a longer time range or different search words."
        actionLabel="Show all ideas"
        onAction={onReset}
      />
    );
  }

  return (
    <section aria-label="Ideas">
      <p className="visually-hidden" role="status">
        {feed.isRefreshing ? 'Updating ideas' : `${pluralise(feed.total, 'idea')} found`}
      </p>
      <IdeaList ideas={feed.ideas} isRefreshing={feed.isRefreshing} />
      {!feed.isRefreshing && <FeedPagination feed={feed} />}
    </section>
  );
}
