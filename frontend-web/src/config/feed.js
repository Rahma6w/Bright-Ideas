// Bright Ideas — Configuration front-end (feed) (routes, catégories, constantes).
export const PAGE_SIZE = 4;

/** Ids match the backend enums FeedSort and TimeRange. Ranking happens on the server. */
export const SORT_OPTIONS = [
  { id: 'HOT', label: 'Hot' },
  { id: 'NEW', label: 'New' },
  { id: 'TOP', label: 'Top' },
];

export const TIME_RANGES = [
  { id: 'TODAY', label: 'Today' },
  { id: 'WEEK', label: 'This week' },
  { id: 'MONTH', label: 'This month' },
  { id: 'ALL', label: 'All time' },
];

export const DEFAULT_FILTERS = {
  sort: 'HOT',
  timeRange: 'WEEK',
  category: 'ALL',
  search: '',
};
