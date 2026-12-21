import LoadingSpinner from '../common/LoadingSpinner';

/** Load More button, loading indicator and end-of-feed message. */
export default function FeedPagination({ feed }) {
  const { hasMore, isLoadingMore, error, loadMore } = feed;

  if (isLoadingMore) {
    return (
      <div className="pagination">
        <LoadingSpinner label="Loading more ideas…" />
      </div>
    );
  }

  if (!hasMore) {
    return (
      <p className="pagination pagination--end">
        You’re all caught up. That’s every idea for these filters.
      </p>
    );
  }

  return (
    <div className="pagination">
      {error && <p role="alert">More ideas could not be loaded.</p>}
      <button type="button" className="button button--secondary" onClick={loadMore}>
        {error ? 'Try again' : 'Load more'}
      </button>
    </div>
  );
}
