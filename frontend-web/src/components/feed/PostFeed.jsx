import { useApp } from '../../context/AppContext';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import { useFeed } from '../../hooks/useFeed';
import { pluralise } from '../../utils/format';
import EmptyState from '../common/EmptyState';
import LoadingSpinner from '../common/LoadingSpinner';
import FeedPagination from './FeedPagination';
import PostList from './PostList';

export default function PostFeed({ filters, onReset }) {
  const { currentUser } = useApp();
  const search = useDebouncedValue(filters.search);
  const feed = useFeed({ ...filters, search }, currentUser?.userId ?? null);

  if (feed.isInitialLoading) return <LoadingSpinner label="Gathering ideas…" />;

  if (feed.error && feed.posts.length === 0) {
    return (
      <EmptyState
        title="Ideas could not be loaded"
        message={feed.error.message}
        actionLabel="Try again"
        onAction={feed.retry}
      />
    );
  }

  if (feed.posts.length === 0) {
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
      <PostList posts={feed.posts} isRefreshing={feed.isRefreshing} />
      {!feed.isRefreshing && <FeedPagination feed={feed} />}
    </section>
  );
}
