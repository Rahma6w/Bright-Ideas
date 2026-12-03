/**
 * MOCK DATA - TEMPORARY DEVELOPMENT DATA
 *
 * These records are used to populate the frontend
 * while real application data is unavailable.
 *
 * When real data becomes available, replace the
 * mock implementation in the corresponding service.
 *
 * Keep the data structure consistent with the
 * objects expected by the React components.
 */

/**
 * User shape:
 * { id, name, avatar, bio, reputation }
 */
const user = (id, name, reputation, bio, extension = 'svg') => ({
  id,
  name,
  avatar: `/assets/avatars/${id}.${extension}`,
  reputation,
  bio,
});

export const mockUsers = [
  user('alex-morgan', 'Alex Morgan', 1720, 'Designs public spaces that invite people to stay a while.', 'jpg'),
  user('maya-chen', 'Maya Chen', 2840, 'Teacher and community organiser. Believes every street has a library in it.'),
  user('sam-rivera', 'Sam Rivera', 2210, 'Illustrator turning blank walls into shared canvases.'),
  user('jordan-lee', 'Jordan Lee', 1950, 'Musician building instruments for absolute beginners.'),
  user('priya-nair', 'Priya Nair', 1480, 'Citizen-science enthusiast with too many sensors.'),
  user('omar-haddad', 'Omar Haddad', 1315, 'Helps small shops try new ways of working together.'),
  user('lina-costa', 'Lina Costa', 1190, 'Nurse interested in health information everyone can understand.'),
  user('theo-martin', 'Theo Martin', 860, 'Weekend coach for whoever shows up.'),
  user('nora-feld', 'Nora Feld', 640, 'Fixes things and lends tools.'),
];

/** The signed-in user. Authentication will provide this later. */
export const mockCurrentUser = {
  ...user('jamie-park', 'Jamie Park', 420, 'New to the workshop and full of questions.'),
  credits: 1240,
};

/** Ids shown in "People who lift us up", in display order. */
export const mockTopContributorIds = ['maya-chen', 'sam-rivera', 'jordan-lee'];
