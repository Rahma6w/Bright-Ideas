// Bright Ideas — Configuration front-end (categories) (routes, catégories, constantes).
import i18n from '../i18n';
/** Values match the backend enum com.brightideas.entity.Category. */
export const CATEGORIES = [
  { id: 'TECH', label: 'Tech' },
  { id: 'COMMUNITY', label: 'Community' },
  { id: 'EDUCATION', label: 'Education' },
  { id: 'ENVIRONMENT', label: 'Environment' },
  { id: 'HEALTH', label: 'Health' },
  { id: 'ART_CULTURE', label: 'Art & culture' },
  { id: 'BUSINESS', label: 'Business' },
  { id: 'OTHER', label: 'Other' },
];

/** "All" is a filter option only; every idea belongs to one of the categories above. */
export const ALL_CATEGORIES = 'ALL';
export const CATEGORY_FILTERS = [{ id: ALL_CATEGORIES, label: 'All' }, ...CATEGORIES];

export const categoryLabel = (id) => i18n.t(CATEGORIES.find((category) => category.id === id)?.label ?? id);
