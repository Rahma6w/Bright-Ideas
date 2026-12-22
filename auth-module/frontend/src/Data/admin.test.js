import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('./api.js', () => ({ get: vi.fn(), post: vi.fn() }))

import { get, post } from './api.js'
import {
  buildPublicationsPath,
  buildUsersPath,
  getPublication,
  getUser,
  hidePublication,
  listCategories,
  listPublications,
  listUsers,
  reactivateUser,
  restorePublication,
  suspendUser,
} from './admin.js'

beforeEach(() => vi.clearAllMocks())

describe('buildUsersPath', () => {
  it('always sends the page and the size', () => {
    expect(buildUsersPath()).toBe('/api/admin/users?page=0&size=20')
  })

  it('adds the search text and the status only when they are filled in', () => {
    expect(buildUsersPath({ query: '  jean ', status: 'SUSPENDED', role: 'MEMBER', page: 2 })).toBe(
      '/api/admin/users?status=SUSPENDED&role=MEMBER&query=jean&page=2&size=20',
    )
    expect(buildUsersPath({ query: '   ', status: '', role: '' })).toBe('/api/admin/users?page=0&size=20')
  })

  it('encodes special characters', () => {
    expect(buildUsersPath({ query: 'a&b=c' })).toContain('query=a%26b%3Dc')
  })
})

describe('buildPublicationsPath', () => {
  it('always sends the page and the size', () => {
    expect(buildPublicationsPath()).toBe('/api/admin/publications?page=0&size=20')
  })

  it('adds each filter only when it is filled in', () => {
    const path = buildPublicationsPath({ query: ' bench ', category: 'Community', status: 'HIDDEN', page: 1 })
    expect(path).toContain('/api/admin/publications?')
    expect(path).toContain('category=Community')
    expect(path).toContain('status=HIDDEN')
    expect(path).toContain('query=bench')
    expect(path).toContain('page=1')
    expect(path).not.toContain('visibility')
  })
})

describe('API calls', () => {
  it('reads users and publications with GET', async () => {
    await listUsers({ query: 'jean' })
    await getUser('a/b')
    await listPublications({ category: 'Tech' })
    await listCategories()
    await getPublication('42')
    expect(get).toHaveBeenNthCalledWith(1, '/api/admin/users?query=jean&page=0&size=20')
    expect(get).toHaveBeenNthCalledWith(2, '/api/admin/users/a%2Fb')
    expect(get).toHaveBeenNthCalledWith(3, expect.stringContaining('category=Tech'))
    expect(get).toHaveBeenNthCalledWith(4, '/api/admin/publications/categories')
    expect(get).toHaveBeenNthCalledWith(5, '/api/admin/publications/42')
  })

  it('changes states with POST', async () => {
    await suspendUser('42')
    await reactivateUser('42')
    await hidePublication('7')
    await restorePublication('7')
    expect(post).toHaveBeenNthCalledWith(1, '/api/admin/users/42/suspend')
    expect(post).toHaveBeenNthCalledWith(2, '/api/admin/users/42/reactivate')
    expect(post).toHaveBeenNthCalledWith(3, '/api/admin/publications/7/hide')
    expect(post).toHaveBeenNthCalledWith(4, '/api/admin/publications/7/restore')
  })
})
