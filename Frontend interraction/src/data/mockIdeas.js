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

// Publication dates are generated relative to the moment the app loads, so the
// "Today / This week / This month" filters stay meaningful on any day.
const hoursAgo = (hours) => new Date(Date.now() - hours * 60 * 60 * 1000).toISOString();

/**
 * Raw idea shape:
 * {
 *   id, authorId, category, createdAt (ISO string), title, description,
 *   media: null
 *        | { type: 'image', src, alt }
 *        | { type: 'video', src, poster, alt },
 *   reactions: { fire, ice },   // counts WITHOUT the current user's reaction
 *   replyCount                  // total replies, without replies added locally
 * }
 */
const idea = (id, authorId, category, ageHours, [fire, ice, replyCount], title, description, media = null) => ({
  id,
  authorId,
  category,
  createdAt: hoursAgo(ageHours),
  title,
  description,
  media,
  reactions: { fire, ice },
  replyCount,
});

const image = (file, alt) => ({ type: 'image', src: `/assets/images/${file}`, alt });

export const mockIdeas = [
  idea('park-bench', 'alex-morgan', 'Tech', 2, [128, 18, 24],
    'A park bench that brings people together.',
    'What if public seating could become a place to share local stories, swap playlists, and meet your neighbours?',
    image('park-bench.jpg', 'A curved wooden bench with a built-in speaker in a community garden')),
  idea('skill-library', 'maya-chen', 'Education', 4, [74, 9, 15],
    'A library where you borrow skills, not just books.',
    'Neighbours list one thing they can teach in an hour. You book a slot, learn it, and offer something back when you are ready.'),
  idea('street-gallery', 'sam-rivera', 'Art', 7, [52, 6, 11],
    'Turn construction walls into rotating street galleries.',
    'Temporary hoardings stay blank for months. Local artists could claim a panel and show new work until the building opens.',
    image('street-gallery.svg', 'Illustration of five colourful panels along a pavement')),
  idea('pocket-orchestra', 'jordan-lee', 'Music', 11, [41, 12, 8],
    'A pocket orchestra for people who have never played.',
    'Each phone becomes one part of a simple piece. A room of strangers can play something together in ten minutes.',
    {
      type: 'video',
      src: '/assets/videos/pocket-orchestra.mp4',
      poster: '/assets/videos/pocket-orchestra-poster.jpg',
      alt: 'Animated sound bars illustrating many instruments playing together',
    }),
  idea('air-sensors', 'priya-nair', 'Science', 20, [63, 7, 13],
    'Backyard air sensors that tell a neighbourhood story.',
    'Low-cost sensors on balconies could show which streets are cleanest to walk and when to open the windows.'),
  idea('repair-pass', 'omar-haddad', 'Business', 30, [88, 31, 19],
    'One repair pass for every small shop on the street.',
    'A shared monthly pass covering the cobbler, the tailor and the bike mechanic, so fixing beats replacing.'),
  idea('readable-labels', 'lina-costa', 'Medicine', 48, [156, 14, 37],
    'Medication labels you can actually read.',
    'Large type, plain language and a simple day-and-night symbol, designed together with patients and pharmacists.'),
  idea('pickup-games', 'theo-martin', 'Sport', 70, [97, 22, 21],
    'Pickup games that welcome first-timers.',
    'A weekly slot where teams are mixed on arrival and one volunteer explains the rules without any pressure.',
    image('pickup-games.svg', 'Illustration of players spread across a sports pitch')),
  idea('tool-shelf', 'nora-feld', 'Other', 96, [33, 5, 0],
    'A neighbourhood tool shelf in every stairwell.',
    'One locked shelf with a drill, a ladder and a sewing kit, plus a paper sign-out sheet.'),
  idea('walking-maps', 'maya-chen', 'Tech', 130, [210, 40, 52],
    'Offline walking maps made by the people who walk them.',
    'Mark shaded routes, quiet corners and broken kerbs, then share them without needing a data connection.'),
  idea('market-maths', 'sam-rivera', 'Education', 240, [301, 25, 64],
    'Teach budgeting with a real classroom market.',
    'Students run stalls for a term, set prices and decide together what to do with the profits.'),
  idea('window-theatre', 'alex-morgan', 'Art', 360, [120, 11, 18],
    'Window theatre for winter evenings.',
    'Residents stage short shadow plays in lit windows along one street, announced on a hand-drawn map.'),
  idea('rain-choir', 'priya-nair', 'Music', 528, [87, 8, 12],
    'Gutters that play music when it rains.',
    'Tuned metal drainpipes could turn a grey afternoon into something people stop to hear.'),
  idea('soil-club', 'jordan-lee', 'Science', 650, [175, 19, 29],
    'A school soil club that compares notes across cities.',
    'Classes test the ground nearby and swap results with a partner school to see what changes and why.'),
  idea('quiet-hour-run', 'omar-haddad', 'Sport', 1080, [402, 51, 88],
    'A quiet-hour running route with working lights.',
    'Map the best lit loop in each district and report dark spots so runners feel safe after work.'),
  idea('shared-counter', 'lina-costa', 'Business', 2160, [266, 33, 47],
    'Share one shop counter between three makers.',
    'Rotating days let new businesses test a storefront without carrying the rent alone.'),
  idea('waiting-room', 'theo-martin', 'Medicine', 4800, [143, 17, 26],
    'Waiting rooms that tell you how long you will wait.',
    'A clear, honest queue estimate on a screen or by text, so people can step outside without losing their place.'),
  idea('seed-post', 'nora-feld', 'Other', 9600, [92, 4, 9],
    'A seed swap that travels by post.',
    'Send one envelope of seeds, receive another, and share a photo when something grows.'),
];

/** Workshop topics shown in "Around the workshop". Each opens a feed category. */
export const mockTopics = [
  { id: 'tech', label: 'Tech & tomorrow', category: 'Tech' },
  { id: 'design', label: 'Everyday design', category: 'Art' },
  { id: 'learning', label: 'Learning together', category: 'Education' },
  { id: 'creative', label: 'Creative corners', category: 'Music' },
];
