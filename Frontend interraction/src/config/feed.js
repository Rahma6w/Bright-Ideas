export const PAGE_SIZE = 4;

export const SORT_OPTIONS = [
  { id: 'hot', label: 'Hot' },
  { id: 'new', label: 'New' },
  { id: 'top', label: 'Top' },
];

/** Rolling windows measured back from "now". null means no limit. */
export const TIME_RANGES = [
  { id: 'today', label: 'Today', hours: 24 },
  { id: 'week', label: 'This week', hours: 24 * 7 },
  { id: 'month', label: 'This month', hours: 24 * 30 },
  { id: 'all', label: 'All time', hours: null },
];

export const DEFAULT_FILTERS = {
  sort: 'hot',
  timeRange: 'week',
  category: 'All',
  search: '',
};
