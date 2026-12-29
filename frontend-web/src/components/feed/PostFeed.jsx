// Bright Ideas — Composant React (PostFeed) du domaine feed.
import { useApp } from '../../context/AppContext';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import { useFeed } from '../../hooks/useFeed';
import { pluralise } from '../../utils/format';
import EmptyState from '../common/EmptyState';
import LoadingSpinner from '../common/LoadingSpinner';
import FeedPagination from './FeedPagination';
import PostList from './PostList';
import { useTranslation } from 'react-i18next';

// Fonction / Composant PostFeed.
export default function PostFeed({ filters, onReset }) {
  const { t } = useTranslation();
  const { currentUser } = useApp();
  const search = useDebouncedValue(filters.search);
  const feed = useFeed({ ...filters, search }, currentUser?.userId ?? null);

  if (feed.isInitialLoading) return <LoadingSpinner label={t('Gathering ideas…')} />;

  if (feed.error && feed.posts.length === 0) {
    return (
      <EmptyState
        title={t('Ideas could not be loaded')}
        message={feed.error.message}
        actionLabel={t('Try again')}
        onAction={feed.retry}
      />
    );
  }

  if (feed.posts.length === 0) {
    return feed.isRefreshing ? (
      <LoadingSpinner label={t('Gathering ideas…')} />
    ) : (
      <EmptyState
        title={t('No ideas match these filters')}
        message={t('Try another category, a longer time range or different search words.')}
        actionLabel={t('Show all ideas')}
        onAction={onReset}
      />
    );
  }

  return (
    <section aria-label={t('Ideas')}>
      <p className="visually-hidden" role="status">
        {feed.isRefreshing ? t('Updating ideas') : t('{{count}} found', { count: pluralise(feed.total, 'idea') })}
      </p>
      <PostList posts={feed.posts} isRefreshing={feed.isRefreshing} />
      {!feed.isRefreshing && <FeedPagination feed={feed} />}
    </section>
  );
}
