import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/admin.js', () => ({
  listUsers: vi.fn(),
  getUser: vi.fn(),
  suspendUser: vi.fn(),
  reactivateUser: vi.fn(),
}))

import { getUser, listUsers } from '../../Data/admin.js'
import AdminUsers from './AdminUsers.jsx'

const jean = { id: '1', fullName: 'Jean Dupont', email: 'jean@example.com', role: 'MEMBER', status: 'ACTIVE', createdAt: '2026-12-01T10:00:00Z' }
const marie = { id: '2', fullName: 'Marie Curie', email: 'marie@example.com', role: 'MEMBER', status: 'SUSPENDED', createdAt: '2026-12-02T10:00:00Z' }
const boss = { id: '3', fullName: 'Admin One', email: 'admin@example.com', role: 'ADMIN', status: 'ACTIVE', createdAt: '2026-11-01T10:00:00Z' }

const page = (items, extra = {}) => ({ items, page: 0, size: 20, totalItems: items.length, totalPages: 1, ...extra })

function setup() {
  const onSignedOut = vi.fn()
  render(<AdminUsers onSignedOut={onSignedOut} />)
  return { onSignedOut }
}

beforeEach(() => {
  vi.clearAllMocks()
  listUsers.mockResolvedValue(page([jean, marie, boss]))
})

describe('AdminUsers', () => {
  it('lists the accounts with their role and status', async () => {
    setup()
    expect(await screen.findByText('Jean Dupont')).toBeInTheDocument()
    expect(screen.getByText('Marie Curie')).toBeInTheDocument()
    const list = within(screen.getByRole('list'))
    expect(list.getByText('Suspended')).toBeInTheDocument()
    expect(list.getByText('Admin')).toBeInTheDocument()
    expect(listUsers).toHaveBeenCalledWith({ query: '', status: '', role: '', page: 0 })
  })

  it('searches on the server a moment after the last keystroke', async () => {
    setup()
    await screen.findByText('Jean Dupont')
    await userEvent.type(screen.getByLabelText('Search users'), 'jean')
    await waitFor(() => expect(listUsers).toHaveBeenLastCalledWith({ query: 'jean', status: '', role: '', page: 0 }))
  })

  it('filters by status', async () => {
    setup()
    await screen.findByText('Jean Dupont')
    await userEvent.selectOptions(screen.getByLabelText('Filter by status'), 'SUSPENDED')
    await waitFor(() => expect(listUsers).toHaveBeenLastCalledWith({ query: '', status: 'SUSPENDED', role: '', page: 0 }))
  })

  it('filters by role', async () => {
    setup()
    await screen.findByText('Jean Dupont')
    await userEvent.selectOptions(screen.getByLabelText('Filter by role'), 'ADMIN')
    await waitFor(() => expect(listUsers).toHaveBeenLastCalledWith({ query: '', status: '', role: 'ADMIN', page: 0 }))
  })

  it('tells the person when nothing matches', async () => {
    listUsers.mockResolvedValue(page([], { totalItems: 0, totalPages: 0 }))
    setup()
    await userEvent.selectOptions(screen.getByLabelText('Filter by status'), 'SUSPENDED')
    expect(await screen.findByText('No users match your search.')).toBeInTheDocument()
  })

  it('shows the server error', async () => {
    listUsers.mockRejectedValue(new Error("We can't reach the server. Please try again."))
    setup()
    expect(await screen.findByRole('alert')).toHaveTextContent("We can't reach the server.")
  })

  it('returns to the sign-in screen when the session is lost', async () => {
    listUsers.mockRejectedValue(Object.assign(new Error('You need to sign in to continue.'), { status: 401 }))
    const { onSignedOut } = setup()
    await waitFor(() => expect(onSignedOut).toHaveBeenCalled())
  })

  it('moves through the pages', async () => {
    listUsers.mockResolvedValue(page([jean], { totalItems: 41, totalPages: 3 }))
    setup()
    expect(await screen.findByText('Page 1 of 3 (41 users)')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Previous' })).toBeDisabled()
    await userEvent.click(screen.getByRole('button', { name: 'Next' }))
    await waitFor(() => expect(listUsers).toHaveBeenLastCalledWith({ query: '', status: '', role: '', page: 1 }))
  })

  it('opens the details of an account and comes back', async () => {
    getUser.mockResolvedValue(jean)
    setup()
    await userEvent.click(await screen.findByRole('button', { name: /Jean Dupont/ }))
    expect(await screen.findByText('Suspend account')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Back to users' }))
    expect(await screen.findByLabelText('Search users')).toBeInTheDocument()
  })


})
