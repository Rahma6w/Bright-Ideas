/**
 * Comment service.
 *
 * Comment shape returned to the UI: { id, ideaId, author: User, body, createdAt }
 */

// TEMPORARY MOCK IMPLEMENTATION
// Replace this data source when real data is available.
import { mockComments } from '../data/mockComments';
import { mockUsers } from '../data/mockUsers';
import { mockLatency } from './mockLatency';

let localSequence = 0;

/** Existing replies of one idea, oldest first. */
export async function getComments(ideaId) {
  await mockLatency(300);
  return mockComments
    .filter((comment) => comment.ideaId === ideaId)
    .map(({ authorId, ...comment }) => ({
      ...comment,
      author: mockUsers.find((user) => user.id === authorId),
    }))
    .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));
}

/**
 * TEMPORARY MOCK IMPLEMENTATION
 * Builds the comment object only. Nothing is saved: the app keeps it in React
 * state until the page is reloaded. Replace with a POST request later.
 */
export async function createComment({ ideaId, author, body }) {
  localSequence += 1;
  return {
    id: `local-reply-${localSequence}`,
    ideaId,
    author,
    body: body.trim(),
    createdAt: new Date().toISOString(),
  };
}
