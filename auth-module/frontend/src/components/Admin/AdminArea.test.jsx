import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/api.js', () => ({ get: vi.fn(), post: vi.fn() }))
vi.mock('../../Data/admin.js', () => ({
  listUsers: vi.fn(),
  getUser: vi.fn(),
  suspendUser: vi.fn(),
  reactivateUser: vi.fn(),
  listPublications: vi.fn(),
  listCategories: vi.fn(),
  getPublication: vi.fn(),
  hidePublication: vi.fn(),
  restorePublication: vi.fn(),
}))

import { post } from '../../Data/api.js'
import { listCategories, listPublications, listUsers } from '../../Data/admin.js'
import AdminArea from './AdminArea.jsx'

const empty = { items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 }
const admin = { fullName: 'Admin One' }

function setup() {
  const onExit = vi.fn()
  const onSignedOut = vi.fn()
  render(<AdminArea admin={admin} onExit={onExit} onSignedOut={onSignedOut} />)
  return { onExit, onSignedOut }
}

beforeEach(() => {
  vi.clearAllMocks()
  listUsers.mockResolvedValue(empty)
  listPublications.mockResolvedValue(empty)
  listCategories.mockResolvedValue([])
})

describe('AdminArea', () => {
  it('opens on the overview with a way into each section', () => {
    setup()
    expect(screen.getByRole('heading', { name: 'Administration' })).toBeInTheDocument()
    expect(screen.getByText('Signed in as Admin One')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Overview' })).toHaveAttribute('aria-current', 'page')
    expect(screen.getByRole('button', { name: /^Users Search accounts/ })).toBeInTheDocument()
  })

  it('opens the users and publications sections from the cards and from the tabs', async () => {
    setup()
    await userEvent.click(screen.getByRole('button', { name: /^Users Search accounts/ }))
    expect(await screen.findByRole('heading', { name: 'Users' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Users' })).toHaveAttribute('aria-current', 'page')

    await userEvent.click(screen.getByRole('button', { name: 'Publications' }))
    expect(await screen.findByRole('heading', { name: 'Publications' })).toBeInTheDocument()
    expect(listPublications).toHaveBeenCalled()

    await userEvent.click(screen.getByRole('button', { name: 'Overview' }))
    expect(screen.getByRole('button', { name: /^Publications Review ideas/ })).toBeInTheDocument()
  })

  it('signs out through the server and leaves the administration', async () => {
    post.mockResolvedValue(null)
    const { onSignedOut } = setup()
    await userEvent.click(screen.getByRole('button', { name: 'Sign out' }))
    expect(post).toHaveBeenCalledWith('/api/auth/logout')
    await vi.waitFor(() => expect(onSignedOut).toHaveBeenCalled())
  })

  it('goes back to the app', async () => {
    const { onExit } = setup()
    await userEvent.click(screen.getByRole('button', { name: 'Back to the app' }))
    expect(onExit).toHaveBeenCalled()
  })
})
