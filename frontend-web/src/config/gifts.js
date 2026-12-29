// Bright Ideas — Configuration front-end (gifts) (routes, catégories, constantes).
/** One picture per gift (flat artwork in public/assets/gifts). To change a picture, replace the file. */
export const GIFT_IMAGES = {
  FLICKER: '/assets/gifts/flicker.png',
  CAMPFIRE: '/assets/gifts/campfire.png',
  SUNRISE: '/assets/gifts/sunrise.png',
  AURORA: '/assets/gifts/aurora.png',
  STAR: '/assets/gifts/star.png',
  METEOR_SHOWER: '/assets/gifts/meteor-shower.png',
  GALAXY: '/assets/gifts/galaxy.png',
};

/** Cheapest first: the order gifts are shown in under an idea. */
export const GIFT_ORDER = Object.keys(GIFT_IMAGES);

export const GIFT_LABELS = {
  FLICKER: 'Flicker',
  CAMPFIRE: 'Campfire',
  SUNRISE: 'Sunrise',
  AURORA: 'Aurora',
  STAR: 'Star',
  METEOR_SHOWER: 'Meteor shower',
  GALAXY: 'Galaxy',
};

/** An idea with at least this much gift boost gets the "Trending" badge (an Aurora is worth 20). */
export const TRENDING_BOOST = 20;

/** Prices of packs are in millimes: 4990 -> "4.990 DT". */
export const formatDinars = (millimes) => `${(millimes / 1000).toFixed(3)} DT`;
