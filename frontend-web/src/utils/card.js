// Bright Ideas — Utilitaire front-end (card) (formatage, validation, helpers).
export const digitsOnly = (value) => value.replace(/\D/g, '');

// Fonction / Composant cardBrand.
export function cardBrand(number) {
  const d = digitsOnly(number);
  if (d.startsWith('4')) return 'Visa';
  if (/^(5[1-5]|222[1-9]|22[3-9]\d|2[3-6]\d\d|27[01]\d|2720)/.test(d)) return 'Mastercard';
  if (/^3[47]/.test(d)) return 'American Express';
  return null;
}

/** "4242424242424242" -> "4242 4242 4242 4242" (Amex: 4-6-5). */
export function formatCardNumber(value) {
  const d = digitsOnly(value);
  const amex = /^3[47]/.test(d);
  const digits = d.slice(0, amex ? 15 : 16);
  const sizes = amex ? [4, 6, 5] : [4, 4, 4, 4];
  const parts = [];
  let start = 0;
  for (const size of sizes) {
    if (start >= digits.length) break;
    parts.push(digits.slice(start, start + size));
    start += size;
  }
  return parts.join(' ');
}

/** "1227" -> "12/27" */
export function formatExpiry(value) {
  const d = digitsOnly(value).slice(0, 4);
  return d.length > 2 ? `${d.slice(0, 2)}/${d.slice(2)}` : d;
}

/** The Luhn check: the last digit of every real card number is a checksum of the others. */
function passesLuhn(digits) {
  let sum = 0;
  for (let i = 0; i < digits.length; i++) {
    let n = Number(digits[digits.length - 1 - i]);
    if (i % 2 === 1) {
      n *= 2;
      if (n > 9) n -= 9;
    }
    sum += n;
  }
  return sum % 10 === 0;
}

/** Returns an object of error messages (empty when the card is fine). */
export function validateCard({ number, expiry, cvv, name }, now = new Date()) {
  const errors = {};
  const digits = digitsOnly(number);
  const amex = cardBrand(digits) === 'American Express';
  if (digits.length !== (amex ? 15 : 16)) errors.number = 'Enter all the digits of your card.';
  else if (!passesLuhn(digits)) errors.number = 'This card number is not valid.';
  const match = /^(\d{2})\/(\d{2})$/.exec(expiry);
  const month = match ? Number(match[1]) : 0;
  if (!match || month < 1 || month > 12) errors.expiry = 'Use the format MM/YY.';
  else if (new Date(2000 + Number(match[2]), month, 1) <= now) errors.expiry = 'This card has expired.';
  if (digitsOnly(cvv).length !== (amex ? 4 : 3)) errors.cvv = 'Enter the security code.';
  if (name.trim().length < 2) errors.name = 'Enter the name on the card.';
  return errors;
}
