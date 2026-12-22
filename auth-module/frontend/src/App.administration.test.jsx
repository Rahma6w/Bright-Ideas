import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('./Data/api.js', () => ({ get: vi.fn(), post: vi.fn() }))
vi.mock('./Data/admin.js', async (importOriginal) => ({
  ...(await importOriginal()),
  listUsers: vi.fn(),
  listPublications: vi.fn(),
  listCategories: vi.fn(),
}))

import { get, post } from './Data/api.js'
import { listCategories, listPublications, listUsers } from './Data/admin.js'
import App from './App.jsx'

const member = { id: '1', fullName: 'Jean Dupont', email: 'jean@example.com', role: 'MEMBER' }
const admin = { id: '3', fullName: 'Admin One', email: 'admin@example.com', role: 'ADMIN' }
const guest = { id: null, fullName: null, email: null, role: 'GUEST' }
const empty = { items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 }

function signedInAs(user) {
  get.mockImplementation((path) =>
    path === '/api/auth/me' ? Promise.resolve(user) : Promise.reject(new Error('unexpected ' + path)),
  )
}

beforeEach(() => {
  vi.clearAllMocks()
  listUsers.mockResolvedValue(empty)
  listPublications.mockResolvedValue(empty)
  listCategories.mockResolvedValue([])
})

afterEach(() => window.history.pushState({}, '', '/'))

describe('App: administration entry points', () => {
  it('shows "Administration" to an administrator only', async () => {
    signedInAs(admin)
    render(<App />)
    expect(await screen.findByRole('button', { name: 'Administration' })).toBeInTheDocument()
  })

  it('shows no administration entry to a member or a guest', async () => {
    signedInAs(member)
    const { unmount } = render(<App />)
    await screen.findByText('Welcome, Jean Dupont')
    expect(screen.queryByRole('button', { name: 'Administration' })).not.toBeInTheDocument()
    unmount()

    signedInAs(guest)
    render(<App />)
    await screen.findByText('You’re exploring as a guest')
    expect(screen.queryByRole('button', { name: 'Administration' })).not.toBeInTheDocument()
  })

  it('opens the administration overview for an administrator', async () => {
    signedInAs(admin)
    render(<App />)
    await userEvent.click(await screen.findByRole('button', { name: 'Administration' }))
    expect(await screen.findByRole('heading', { name: 'Administration' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Publications' }))
    expect(await screen.findByRole('heading', { name: 'Publications' })).toBeInTheDocument()
  })

  it('opens the administration sign-in at /admin when nobody is signed in', async () => {
    window.history.pushState({}, '', '/admin')
    get.mockRejectedValue(Object.assign(new Error('You need to sign in to continue.'), { status: 401 }))
    render(<App />)
    expect(await screen.findByText('Sign in with an administrator account.')).toBeInTheDocument()
  })

  it('does not open the administration for a member who visits /admin', async () => {
    window.history.pushState({}, '', '/admin')
    signedInAs(member)
    render(<App />)
    expect(await screen.findByText('Sign in with an administrator account.')).toBeInTheDocument()
    expect(listUsers).not.toHaveBeenCalled()
  })

  it('signs out of the administration back to the normal sign-in screen', async () => {
    window.history.pushState({}, '', '/admin')
    signedInAs(admin)
    post.mockResolvedValue(null)
    render(<App />)
    await userEvent.click(await screen.findByRole('button', { name: 'Sign out' }))
    expect(await screen.findByRole('button', { name: 'Enter without an account' })).toBeInTheDocument()
    expect(window.location.pathname).toBe('/')
  })
})
