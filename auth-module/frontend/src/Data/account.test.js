import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('./api.js', () => ({ get: vi.fn(), post: vi.fn() }))

import { post } from './api.js'
import { deleteAccount, DELETE_WORD, isDeleteWord } from './account.js'

beforeEach(() => vi.clearAllMocks())

describe('isDeleteWord', () => {
  it('accepts the word whatever the case and the spaces', () => {
    expect(DELETE_WORD).toBe('DELETE')
    expect(isDeleteWord('DELETE')).toBe(true)
    expect(isDeleteWord('  delete ')).toBe(true)
  })

  it('refuses anything else', () => {
    expect(isDeleteWord('')).toBe(false)
    expect(isDeleteWord('DELET')).toBe(false)
    expect(isDeleteWord('DELETE ME')).toBe(false)
  })
})

describe('deleteAccount', () => {
  it('sends the password and the confirmation word to the server', async () => {
    await deleteAccount('secret-pass-1', 'DELETE')
    expect(post).toHaveBeenCalledWith('/api/account/delete', {
      password: 'secret-pass-1',
      confirmation: 'DELETE',
    })
  })
})
