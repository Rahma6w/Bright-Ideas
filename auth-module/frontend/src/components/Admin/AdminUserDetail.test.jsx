import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/admin.js', () => ({
  getUser: vi.fn(),
  suspendUser: vi.fn(),
  reactivateUser: vi.fn(),
}))

import { getUser, reactivateUser, suspendUser } from '../../Data/admin.js'
import AdminUserDetail from './AdminUserDetail.jsx'

const member = { id: '1', fullName: 'Jean Dupont', email: 'jean@example.com', role: 'MEMBER', status: 'ACTIVE', createdAt: '2026-12-01T10:00:00Z', updatedAt: '2026-12-01T10:00:00Z', suspendedAt: null }
const suspended = { ...member, status: 'SUSPENDED', suspendedAt: '2026-12-19T09:00:00Z' }
const admin = { ...member, id: '3', fullName: 'Admin One', role: 'ADMIN' }

function setup() {
  const onBack = vi.fn()
  const onChanged = vi.fn()
  const onSignedOut = vi.fn()
  render(<AdminUserDetail id="1" onBack={onBack} onChanged={onChanged} onSignedOut={onSignedOut} />)
  return { onBack, onChanged, onSignedOut }
}

beforeEach(() => vi.clearAllMocks())

describe('AdminUserDetail', () => {
  it('shows the account details', async () => {
    getUser.mockResolvedValue(member)
    setup()
    expect(await screen.findByText('jean@example.com')).toBeInTheDocument()
    expect(screen.getByText('Jean Dupont')).toBeInTheDocument()
    expect(screen.getByText('Active')).toBeInTheDocument()
    expect(screen.queryByText('Suspended on')).not.toBeInTheDocument()
  })

  it('asks for confirmation before suspending, then suspends', async () => {
    getUser.mockResolvedValue(member)
    suspendUser.mockResolvedValue(suspended)
    const { onChanged } = setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Suspend account' }))
    expect(screen.getByRole('alertdialog', { name: 'Suspend Jean Dupont?' })).toBeInTheDocument()
    expect(suspendUser).not.toHaveBeenCalled()

    await userEvent.click(screen.getAllByRole('button', { name: 'Suspend account' }).at(-1))

    expect(suspendUser).toHaveBeenCalledWith('1')
    expect(await screen.findByText('Account suspended.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Reactivate account' })).toBeInTheDocument()
    expect(screen.getByText('Suspended on')).toBeInTheDocument()
    expect(onChanged).toHaveBeenCalled()
  })

  it('does not suspend when the confirmation is cancelled', async () => {
    getUser.mockResolvedValue(member)
    setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Suspend account' }))
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(suspendUser).not.toHaveBeenCalled()
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
  })

  it('asks for confirmation before reactivating, then reactivates', async () => {
    getUser.mockResolvedValue(suspended)
    reactivateUser.mockResolvedValue(member)
    const { onChanged } = setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Reactivate account' }))
    expect(screen.getByRole('alertdialog', { name: 'Reactivate Jean Dupont?' })).toBeInTheDocument()
    expect(reactivateUser).not.toHaveBeenCalled()

    await userEvent.click(screen.getAllByRole('button', { name: 'Reactivate account' }).at(-1))

    expect(reactivateUser).toHaveBeenCalledWith('1')
    expect(await screen.findByText('Account reactivated.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Suspend account' })).toBeInTheDocument()
    expect(onChanged).toHaveBeenCalled()
  })

  it('offers no action on an administrator account', async () => {
    getUser.mockResolvedValue(admin)
    setup()
    expect(await screen.findByText('Administrator accounts can’t be suspended here.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Suspend account' })).not.toBeInTheDocument()
  })

  it('shows the error when the action fails', async () => {
    getUser.mockResolvedValue(member)
    suspendUser.mockRejectedValue(new Error('User not found.'))
    setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Suspend account' }))
    await userEvent.click(screen.getAllByRole('button', { name: 'Suspend account' }).at(-1))
    expect(await screen.findByRole('alert')).toHaveTextContent('User not found.')
  })

  it('shows an error when the account cannot be loaded', async () => {
    getUser.mockRejectedValue(new Error('User not found.'))
    setup()
    expect(await screen.findByRole('alert')).toHaveTextContent('User not found.')
  })
})
