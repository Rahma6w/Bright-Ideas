export function checkEmail(email) {
  if (!email.trim()) return 'Enter your email.'
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email.trim())) return 'Enter a valid email address.'
  return ''
}

export function checkPassword(password) {
  const tooLong = new TextEncoder().encode(password).length > 72
  if (password.length < 8 || tooLong || !/\p{L}/u.test(password) || !/\d/.test(password)) {
    return 'Use at least 8 characters, with a letter and a number (72 bytes maximum).'
  }
  return ''
}
