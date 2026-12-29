// Bright Ideas — Module principal Web (api) de l'application Bright Ideas.
/** The only door between the UI and the Spring Boot API. */
export const API_URL = process.env.API_URL || 'http://localhost:8080/api';
const API_ORIGIN = API_URL.replace(/\/api\/?$/, '');
const TOKEN_KEY = 'brightIdeasToken';

/** Dispatched on window when the server no longer accepts the stored token. */
export const SIGNED_OUT_EVENT = 'brightideas:signed-out';

let memoryToken = null; // used when the browser blocks storage

// Fonction / Composant getToken.
export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return memoryToken;
  }
}

// Fonction / Composant setToken.
export function setToken(token) {
  memoryToken = token;
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  } catch {
    // Storage is blocked: the session lasts until the page is closed.
  }
}

/** Uploaded files live on the API server; demo files are bundled with this app. */
export const mediaSrc = (url) => (url?.startsWith('/uploads/') ? `${API_ORIGIN}${url}` : url);

async function request(path, options = {}) {
  const token = getToken();
  const headers = { ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (!(options.body instanceof FormData) && options.body !== undefined) headers['Content-Type'] = 'application/json';

  let response;
  try {
    response = await fetch(`${API_URL}${path}`, { ...options, headers });
  } catch {
    throw new Error('We can’t reach the server. Please check that the backend is running.');
  }

  if (response.status === 401 && token) {
    // Expired token, or the password was changed.
    if (getToken() === token) {
      setToken(null);
      window.dispatchEvent(new Event(SIGNED_OUT_EVENT));
    }
    // Reading public content still works as a guest.
    if (!options.method || options.method === 'GET') return request(path, options);
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    let errors = {};
    try {
      const body = await response.json();
      message = body.message || message;
      errors = body.errors || {};
    } catch {
      // The response had no JSON body.
    }
    const error = new Error(message);
    error.status = response.status;
    error.errors = errors;
    throw error;
  }
  // Some endpoints (like sending a report) answer 201 with no body.
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

/** Opens the real-time message channel (Server-Sent Events). Sent with fetch so the sign-in token can go in a header. */
export const openMessageStream = (signal) =>
  fetch(`${API_URL}/conversations/stream`, { headers: { Authorization: `Bearer ${getToken()}`, Accept: 'text/event-stream' }, signal });

const send = (method, path, body) =>
  request(path, { method, ...(body !== undefined && { body: JSON.stringify(body) }) });
const id = encodeURIComponent;

export const api = {
  // Authentication
  register: (account) => send('POST', '/auth/register', account),
  login: (credentials) => send('POST', '/auth/login', credentials),
  forgotPassword: (email) => send('POST', '/auth/forgot-password', { email }),
  resetPassword: (token, password) => send('POST', '/auth/reset-password', { token, password }),
  getMe: () => request('/auth/me'),

  // Posts
  upload: (file) => {
    const form = new FormData();
    form.append('file', file);
    return request('/media', { method: 'POST', body: form });
  },
  createPost: (post) => send('POST', '/posts', post),
  updatePost: (postId, post) => send('PUT', `/posts/${id(postId)}`, post),
  publishPost: (postId) => send('POST', `/posts/${id(postId)}/publish`),
  deletePost: (postId) => send('DELETE', `/posts/${id(postId)}`),
  getPost: (postId) => request(`/posts/${id(postId)}`),
  getMyPosts: () => request('/posts/mine'),

  // Home feed
  getFeed: ({ sort, timeRange, category, search, offset = 0, limit }) => {
    const query = new URLSearchParams({ sort, timeRange, search: search.trim(), offset, limit });
    if (category !== 'ALL') query.set('category', category);
    return request(`/feed?${query}`);
  },
  getTopics: () => request('/topics'),
  getContributors: () => request('/contributors'),

  // Replies, reactions and saved ideas
  getComments: (postId) => request(`/posts/${id(postId)}/comments`),
  createComment: (postId, body) => send('POST', `/posts/${id(postId)}/comments`, { body }),
  react: (postId, type) => send('PUT', `/posts/${id(postId)}/reaction`, { type }),
  removeReaction: (postId) => send('DELETE', `/posts/${id(postId)}/reaction`),
  getSavedPosts: () => request('/saved'),
  savePost: (postId) => send('PUT', `/posts/${id(postId)}/save`),
  unsavePost: (postId) => send('DELETE', `/posts/${id(postId)}/save`),

  // Sparks (credits and gifts)
  getCreditsCatalog: () => request('/credits/catalog'),
  getCreditsSummary: () => request('/credits/summary'),
  buySparks: (packId) => send('POST', '/credits/purchase', { packId }),
  sendGift: (gift) => send('POST', '/credits/gifts', gift),
  getPostGifts: (postId) => request(`/credits/posts/${id(postId)}/gifts`),

  // Profiles
  getProfile: (userId) => request(`/users/${id(userId)}`),
  updateProfile: (profile) => send('PUT', '/users/me', profile),
  getUserPosts: (userId) => request(`/users/${id(userId)}/posts`),
  getUserComments: (userId) => request(`/users/${id(userId)}/comments`),
  getUserSupporting: (userId) => request(`/users/${id(userId)}/supporting`),
  getUserProjects: (userId) => request(`/users/${id(userId)}/projects`),
  getMyBadges: () => request('/users/me/badges'),
  setDisplayedBadges: (badges) => send('PUT', '/users/me/badges/display', { badges }),
  createProject: (project) => send('POST', '/projects', project),
  deleteProject: (projectId) => send('DELETE', `/projects/${id(projectId)}`),

  // Messages (private conversations between members)
  getConversations: () => request('/conversations'),
  openConversation: (userId) => send('POST', '/conversations', { userId }),
  getMessages: (conversationId, { since, before } = {}) => {
    const query = new URLSearchParams();
    if (since) query.set('since', since);
    if (before) query.set('before', before);
    const text = query.toString();
    return request(`/conversations/${id(conversationId)}/messages${text ? `?${text}` : ''}`);
  },
  sendMessage: (conversationId, body) => send('POST', `/conversations/${id(conversationId)}/messages`, { body }),
  markConversationRead: (conversationId) => send('POST', `/conversations/${id(conversationId)}/read`),
  getRealisation: (postId) => request(`/posts/${id(postId)}/realisation`),
  startRealisation: (postId, memberIds) => send('POST', `/posts/${id(postId)}/realisation`, { memberIds }),
  reopenTeam: (postId) => send('POST', `/teams/${id(postId)}/reopen`),
  deleteTeam: (postId) => send('DELETE', `/teams/${id(postId)}`),
  completeRealisation: (postId) => send('POST', `/posts/${id(postId)}/realisation/complete`),

  // Team space
  getTeams: () => request('/teams'),
  getTeamSpace: (postId) => request(`/teams/${id(postId)}`),
  addTeamItem: (postId, item) => send('POST', `/teams/${id(postId)}/items`, item),
  editTeamItem: (postId, itemId, changes) => send('PATCH', `/teams/${id(postId)}/items/${id(itemId)}`, changes),
  deleteTeamItem: (postId, itemId) => send('DELETE', `/teams/${id(postId)}/items/${id(itemId)}`),
  saveTeamNote: (postId, content) => send('PUT', `/teams/${id(postId)}/note`, { content }),
  changePassword: (currentPassword, newPassword) => send('POST', '/account/password', { currentPassword, newPassword }),
  createGroup: (title, memberIds) => send('POST', '/conversations/groups', { title, memberIds }),
  getReactors: (postId) => request(`/posts/${id(postId)}/reactions`),
  getGiftGivers: (postId) => request(`/posts/${id(postId)}/gift-givers`),
  getNotifications: () => request('/notifications'),
  getNotificationCount: () => request('/notifications/unread-count'),
  markBadgeNotificationsRead: () => send('POST', '/notifications/read-badges'),
  markAllNotificationsRead: () => send('POST', '/notifications/read-all'),
  markNotificationRead: (notificationId) => send('POST', `/notifications/${id(notificationId)}/read`),
  getUnreadCount: () => request('/conversations/unread-count'),
  searchContacts: (search) => request(`/conversations/contacts?${new URLSearchParams({ search })}`),
  // Staff dashboard (members with the ADMIN role only)
  getAdminOverview: (range) => request(`/admin/overview?range=${id(range)}`),
  getBadgeRequests: () => request('/admin/badge-requests'),
  decideBadgeRequest: (requestId, status) => send('PUT', `/admin/badge-requests/${id(requestId)}`, { status }),
  reportPost: (postId, report) => send('POST', `/posts/${id(postId)}/reports`, report),
  reportProfile: (userId, report) => send('POST', `/users/${id(userId)}/reports`, report),
  getReports: ({ status, search, page, size }) => {
    const query = new URLSearchParams({ status, search: search.trim(), page, size });
    return request(`/admin/reports?${query}`);
  },
  getAdminUsers: ({ query = '', status = '', page = 0, size = 8 } = {}) =>
    request(`/admin/users?${new URLSearchParams({ query, ...(status && { status }), page, size })}`),
  getAdminHistory: ({ status = '', page = 0, size = 8 } = {}) =>
    request(`/admin/history?${new URLSearchParams({ ...(status && { status }), page, size })}`),
  suspendUser: (userId) => send('POST', `/admin/users/${id(userId)}/suspend`),
  reactivateUser: (userId) => send('POST', `/admin/users/${id(userId)}/reactivate`),
  getAdminPosts: ({ query = '', status = '', page = 0, size = 8 } = {}) =>
    request(`/admin/posts?${new URLSearchParams({ query, ...(status && { status }), page, size })}`),
  hidePost: (postId) => send('POST', `/admin/posts/${id(postId)}/hide`),
  restorePost: (postId) => send('POST', `/admin/posts/${id(postId)}/restore`),
  deleteAccount: (password, confirmation) => send('POST', '/account/delete', { password, confirmation }),
  decideReport: (reportId, status) => send('PUT', `/admin/reports/${id(reportId)}`, { status }),
};
