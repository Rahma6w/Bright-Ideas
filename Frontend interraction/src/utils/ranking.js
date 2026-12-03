/**
 * Feed ranking and filtering rules (pure functions, no React, no data source).
 *
 *   engagement = fire + ice + 2 x replies
 *       A reply takes more effort than a reaction, so it counts double.
 *       Ice counts positively: it is an invitation to rethink, not a downvote.
 *
 *   hot score  = engagement / (age in hours + 2) ^ 1.5
 *       Recent engagement wins; older ideas fade. The "+ 2" stops brand-new
 *       ideas from getting an enormous score.
 *
 *   Hot: highest hot score    New: latest publication    Top: highest engagement
 *   Ties are broken by publication date, newest first.
 */
import { ALL_CATEGORIES } from '../config/categories';
import { TIME_RANGES } from '../config/feed';

const HOUR_IN_MS = 60 * 60 * 1000;
const REPLY_WEIGHT = 2;
const HOT_AGE_OFFSET = 2;
const HOT_GRAVITY = 1.5;

export function getAgeInHours(isoDate, now = Date.now()) {
  return Math.max(0, (now - new Date(isoDate).getTime()) / HOUR_IN_MS);
}

export function getEngagement({ reactions, replyCount }) {
  return reactions.fire + reactions.ice + REPLY_WEIGHT * replyCount;
}

export function getHotScore(idea, now = Date.now()) {
  const age = getAgeInHours(idea.createdAt, now);
  return getEngagement(idea) / (age + HOT_AGE_OFFSET) ** HOT_GRAVITY;
}

const byNewest = (a, b) => new Date(b.createdAt) - new Date(a.createdAt);

export function sortIdeas(ideas, sort, now = Date.now()) {
  const comparators = {
    hot: (a, b) => getHotScore(b, now) - getHotScore(a, now) || byNewest(a, b),
    new: byNewest,
    top: (a, b) => getEngagement(b) - getEngagement(a) || byNewest(a, b),
  };
  return [...ideas].sort(comparators[sort] ?? comparators.hot);
}

export function matchesTimeRange(idea, timeRange, now = Date.now()) {
  const hours = TIME_RANGES.find(({ id }) => id === timeRange)?.hours ?? null;
  return hours === null || getAgeInHours(idea.createdAt, now) <= hours;
}

export function matchesCategory(idea, category) {
  return category === ALL_CATEGORIES || idea.category === category;
}

// Lower-cases and strips accents, so "cafe" also finds "café".
const normalise = (text) =>
  text.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase();

/** Every word typed must appear in the title, description, author or category. */
export function matchesSearch(idea, search) {
  const words = normalise(search).split(/\s+/).filter(Boolean);
  if (words.length === 0) return true;

  const haystack = normalise(
    [idea.title, idea.description, idea.author.name, idea.category].join(' '),
  );
  return words.every((word) => haystack.includes(word));
}

export function queryIdeas(ideas, { sort, timeRange, category, search }, now = Date.now()) {
  const matches = ideas.filter(
    (idea) =>
      matchesCategory(idea, category) &&
      matchesTimeRange(idea, timeRange, now) &&
      matchesSearch(idea, search),
  );
  return sortIdeas(matches, sort, now);
}
