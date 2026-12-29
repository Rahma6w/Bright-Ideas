// Bright Ideas — Hook React personnalisé (useFeed) mutualisant la logique d'état ou d'appel API.
import { useCallback, useEffect, useRef, useState } from 'react';
import { api } from '../api';
import { PAGE_SIZE } from '../config/feed';

const EMPTY = { key: null, items: [], total: 0, hasMore: false, error: null };

/** Paginated feed for the given filters. viewerId reloads it after sign-in or sign-out. */
export function useFeed({ sort, timeRange, category, search }, viewerId) {
  const [feed, setFeed] = useState(EMPTY);
  const [isLoadingMore, setIsLoadingMore] = useState(false);
  const [attempt, setAttempt] = useState(0);
  // Identifies the latest query so slow, outdated responses are ignored.
  const latestKey = useRef(null);
  const key = JSON.stringify([sort, timeRange, category, search.trim(), viewerId, attempt]);

  useEffect(() => {
    latestKey.current = key;
    setIsLoadingMore(false);
    api.getFeed({ sort, timeRange, category, search, offset: 0, limit: PAGE_SIZE }).then(
      (page) => latestKey.current === key && setFeed({ ...page, key, error: null }),
      (error) => latestKey.current === key && setFeed({ ...EMPTY, key, error }),
    );
    return () => {
      latestKey.current = null;
    };
    // `key` already captures every query value.
  }, [key]);

  const loadMore = useCallback(async () => {
    const requestKey = latestKey.current;
    setIsLoadingMore(true);
    try {
      const page = await api.getFeed({
        sort, timeRange, category, search, offset: feed.items.length, limit: PAGE_SIZE,
      });
      if (latestKey.current !== requestKey) return;
      setFeed((previous) => {
        // The ranking can shift between two pages: never show an idea twice.
        const shown = new Set(previous.items.map((post) => post.postId));
        const added = page.items.filter((post) => !shown.has(post.postId));
        return { ...previous, ...page, items: [...previous.items, ...added], error: null };
      });
    } catch (error) {
      if (latestKey.current === requestKey) setFeed((previous) => ({ ...previous, error }));
    } finally {
      if (latestKey.current === requestKey) setIsLoadingMore(false);
    }
  }, [sort, timeRange, category, search, feed.items.length]);

  const retry = useCallback(() => setAttempt((value) => value + 1), []);

  return {
    posts: feed.items,
    total: feed.total,
    hasMore: feed.hasMore,
    error: feed.key === key ? feed.error : null,
    isInitialLoading: feed.key === null,
    isRefreshing: feed.key !== null && feed.key !== key,
    isLoadingMore,
    loadMore,
    retry,
  };
}
