/**
 * Idea service: the only door between the UI and idea data.
 * Keep these function signatures and return shapes when connecting a real API.
 *
 * Idea shape returned to the UI:
 * { id, author: User, category, createdAt, title, description, media,
 *   reactions: { fire, ice }, replyCount }
 */

// TEMPORARY MOCK IMPLEMENTATION
// Replace this data source when real data is available.
import { mockIdeas, mockTopics } from '../data/mockIdeas';
import { mockUsers } from '../data/mockUsers';
import { queryIdeas } from '../utils/ranking';
import { mockLatency } from './mockLatency';

// A real API would normally embed the author in each idea; do the same here.
const withAuthor = ({ authorId, ...idea }) => ({
  ...idea,
  author: mockUsers.find((user) => user.id === authorId),
});

export async function getIdeas() {
  return mockIdeas.map(withAuthor);
}

/**
 * One page of the feed. A real backend would do the filtering and ranking
 * described in utils/ranking.js and return the same { items, total, hasMore }.
 */
export async function getFeedPage({ sort, timeRange, category, search, offset = 0, limit }) {
  await mockLatency();
  const matches = queryIdeas(await getIdeas(), { sort, timeRange, category, search });
  const items = matches.slice(offset, offset + limit);
  return { items, total: matches.length, hasMore: offset + items.length < matches.length };
}

/** Returns ideas in the same order as the ids given. */
export async function getIdeasByIds(ids) {
  const ideas = await getIdeas();
  return ids.map((id) => ideas.find((idea) => idea.id === id)).filter(Boolean);
}

export async function getTopics() {
  return mockTopics;
}
