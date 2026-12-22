import { post } from './api.js'

// Suppression de son propre compte : le serveur vérifie le mot de passe et le mot de confirmation.
export const deleteAccount = (password, confirmation) =>
  post('/api/account/delete', { password, confirmation })

// Même règle que le serveur : le mot DELETE, sans tenir compte des majuscules ni des espaces.
export const DELETE_WORD = 'DELETE'
export function isDeleteWord(text) {
  return text.trim().toUpperCase() === DELETE_WORD
}
