// TEMPORARY MOCK IMPLEMENTATION
// Replace this data source when real data is available.
import { mockCurrentUser, mockTopContributorIds, mockUsers } from '../data/mockUsers';

export async function getCurrentUser() {
  return mockCurrentUser;
}

export async function getUserProfile(userId) {
  const user = [mockCurrentUser, ...mockUsers].find(({ id }) => id === userId);
  if (!user) throw new Error(`Unknown user: ${userId}`);
  return user;
}

export async function getTopContributors() {
  return Promise.all(mockTopContributorIds.map(getUserProfile));
}
