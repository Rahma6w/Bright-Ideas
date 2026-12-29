// Bright Ideas — Utilitaire front-end (validation) (formatage, validation, helpers).
/** Same rules as the backend, so mistakes show up before a request is sent. The Field component translates the messages. */
export function checkName(name) {
  return name.trim().length < 2 ? 'Enter your full name.' : '';
}

// Fonction / Composant checkUsername.
export function checkUsername(username) {
  return /^[A-Za-z0-9_.-]{3,30}$/.test(username) ? '' : 'Use 3 to 30 letters, numbers, dots, dashes or underscores.';
}

// Fonction / Composant checkEmail.
export function checkEmail(email) {
  if (!email.trim()) return 'Enter your email.';
  return /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email.trim()) ? '' : 'Enter a valid email address.';
}

// Fonction / Composant checkPassword.
export function checkPassword(password) {
  const tooLong = new TextEncoder().encode(password).length > 72;
  if (password.length < 8 || tooLong || !/\p{L}/u.test(password) || !/\d/.test(password)) {
    return 'Use at least 8 characters, with a letter and a number (72 bytes maximum).';
  }
  return '';
}

/** Files accepted by /api/media. */
export const FILE_PATTERN = /\.(png|jpe?g|gif|webp|pdf|docx?|pptx?|mp4|webm|mov)$/i;
export const MAX_FILE_SIZE = 20 * 1024 * 1024;
export const MAX_VIDEO_SIZE = 50 * 1024 * 1024;
export const isVideo = (name) => /\.(mp4|webm|mov)$/i.test(name);
export const sizeLimitFor = (name) => (isVideo(name) ? MAX_VIDEO_SIZE : MAX_FILE_SIZE);
