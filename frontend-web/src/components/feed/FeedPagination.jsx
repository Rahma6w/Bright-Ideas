// Bright Ideas — Composant React (FeedPagination) du domaine feed.
import LoadingSpinner from '../common/LoadingSpinner';
import { useTranslation } from 'react-i18next';

/** Load More button, loading indicator and end-of-feed message. */
export default function FeedPagination({ feed }) {
  const { t } = useTranslation();
  const { hasMore, isLoadingMore, error, loadMore } = feed;

  if (isLoadingMore) {
    return (
      <div className="pagination">
        <LoadingSpinner label={t('Loading more ideas…')} />
      </div>
    );
  }

  if (!hasMore) {
    return (
      <p className="pagination pagination--end">
        {t('You’re all caught up. That’s every idea for these filters.')}
      </p>
    );
  }

  return (
    <div className="pagination">
      {error && <p role="alert">{t('More ideas could not be loaded.')}</p>}
      <button type="button" className="button button--secondary" onClick={loadMore}>
        {error ? t('Try again') : t('Load more')}
      </button>
    </div>
  );
}
