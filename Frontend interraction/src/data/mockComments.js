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

// Each entry is a SAMPLE of an idea's most recent replies. The idea's
// "replyCount" holds the full total, as a paginated API would report it.
const minutesAgo = (minutes) => new Date(Date.now() - minutes * 60 * 1000).toISOString();

/** Raw comment shape: { id, ideaId, authorId, body, createdAt (ISO string) } */
const thread = (ideaId, replies) =>
  replies.map(([authorId, ageMinutes, body], index) => ({
    id: `${ideaId}-reply-${index + 1}`,
    ideaId,
    authorId,
    body,
    createdAt: minutesAgo(ageMinutes),
  }));

export const mockComments = [
  ...thread('park-bench', [
    ['maya-chen', 95, 'I love the story-sharing part. Could older neighbours record memories of the street?'],
    ['sam-rivera', 70, 'The shape could change from park to park. Local artists might design each shell.'],
    ['jordan-lee', 42, 'Shared playlists are great, as long as there is a volume limit after dark.'],
    ['priya-nair', 12, 'A small solar panel on top could keep it running without new cabling.'],
  ]),
  ...thread('skill-library', [
    ['theo-martin', 180, 'I could teach how to warm up properly before a run.'],
    ['nora-feld', 90, 'How would you handle someone who cancels at the last minute?'],
    ['lina-costa', 25, 'Please include first-aid basics. One hour goes a long way.'],
  ]),
  ...thread('street-gallery', [
    ['alex-morgan', 300, 'Builders might welcome this if the panels are easy to remove.'],
    ['maya-chen', 110, 'Could one panel be reserved for school projects?'],
  ]),
  ...thread('pocket-orchestra', [
    ['priya-nair', 400, 'Latency will be the tricky part. Try a shared click track first.'],
    ['sam-rivera', 200, 'I would join this at a community evening.'],
  ]),
  ...thread('air-sensors', [
    ['omar-haddad', 600, 'Shop owners may host sensors if they can see the results.'],
    ['lina-costa', 320, 'This would help people with sensitive lungs plan their walks.'],
  ]),
  ...thread('repair-pass', [
    ['nora-feld', 900, 'Count me in. A fair split between shops needs thought.'],
    ['alex-morgan', 500, 'Start with three shops and a three-month trial.'],
  ]),
  ...thread('readable-labels', [
    ['maya-chen', 1500, 'Translations matter here too.'],
    ['theo-martin', 700, 'The day-and-night symbol is a clear idea.'],
  ]),
  ...thread('pickup-games', [
    ['jordan-lee', 2000, 'The mixed teams make all the difference.'],
    ['priya-nair', 1100, 'Is there a plan for rainy weeks?'],
  ]),
  ...thread('walking-maps', [
    ['sam-rivera', 5000, 'Add benches and water points to the map.'],
    ['nora-feld', 2600, 'Offline support is the right call.'],
  ]),
  ...thread('market-maths', [
    ['omar-haddad', 9000, 'Real stakes make the lesson stick.'],
    ['maya-chen', 6000, 'I am trying a small version next term.'],
  ]),
  ...thread('window-theatre', [['jordan-lee', 12000, 'I can provide live music from the pavement.']]),
  ...thread('rain-choir', [['alex-morgan', 20000, 'Test the tuning with a hose before installing anything.']]),
  ...thread('soil-club', [['lina-costa', 30000, 'A shared testing kit would keep results comparable.']]),
  ...thread('quiet-hour-run', [['theo-martin', 50000, 'Our group already notes broken lamps. Happy to share.']]),
  ...thread('shared-counter', [['nora-feld', 100000, 'Who looks after the keys and the stock?']]),
  ...thread('waiting-room', [['priya-nair', 200000, 'A text message option would reach more people.']]),
  ...thread('seed-post', [['sam-rivera', 400000, 'I would illustrate the envelopes.']]),
];
