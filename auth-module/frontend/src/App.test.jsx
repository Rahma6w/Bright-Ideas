import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('./Data/api.js', () => ({ get: vi.fn(), post: vi.fn() }))
vi.mock('./Data/account.js', async (importOriginal) => ({
  ...(await importOriginal()),
  deleteAccount: vi.fn(),
}))

import { get } from './Data/api.js'
import { deleteAccount } from './Data/account.js'
import App from './App.jsx'

const member = { id: '1', fullName: 'Jean Dupont', email: 'jean@example.com', role: 'MEMBER' }
const admin = { id: '3', fullName: 'Admin One', email: 'admin@example.com', role: 'ADMIN' }
const guest = { id: null, fullName: null, email: null, role: 'GUEST' }

function signedInAs(user) {
  get.mockImplementation((path) =>
    path === '/api/auth/me' ? Promise.resolve(user) : Promise.reject(new Error('unexpected ' + path)),
  )
}

beforeEach(() => vi.clearAllMocks())
afterEach(() => window.history.pushState({}, '', '/'))

describe('App: account deletion entry point', () => {
  it('shows "Delete my account" to a member', async () => {
    signedInAs(member)
    render(<App />)
    expect(await screen.findByRole('button', { name: 'Delete my account' })).toBeInTheDocument()
  })

  it('shows no deletion entry to a guest or an administrator', async () => {
    signedInAs(guest)
    const { unmount } = render(<App />)
    await screen.findByText('You’re exploring as a guest')
    expect(screen.queryByRole('button', { name: 'Delete my account' })).not.toBeInTheDocument()
    unmount()

    signedInAs(admin)
    render(<App />)
    await screen.findByText('Welcome, Admin One')
    expect(screen.queryByRole('button', { name: 'Delete my account' })).not.toBeInTheDocument()
  })

  it('lets a member keep the account and come back', async () => {
    signedInAs(member)
    render(<App />)
    await userEvent.click(await screen.findByRole('button', { name: 'Delete my account' }))
    expect(screen.getByRole('heading', { name: 'Delete your account' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Keep my account' }))
    expect(await screen.findByText('Welcome, Jean Dupont')).toBeInTheDocument()
  })

  it('returns to the sign-in screen with a message once the account is deleted', async () => {
    signedInAs(member)
    deleteAccount.mockResolvedValue(null)
    render(<App />)
    await userEvent.click(await screen.findByRole('button', { name: 'Delete my account' }))
    await userEvent.type(screen.getByLabelText('Your password'), 'secret-pass-1')
    await userEvent.type(screen.getByLabelText('Type DELETE to confirm'), 'DELETE')
    await userEvent.click(screen.getByRole('button', { name: 'Delete my account' }))
    await userEvent.click(screen.getByRole('button', { name: 'Delete account' }))
    expect(deleteAccount).toHaveBeenCalledWith('secret-pass-1', 'DELETE')
    expect(await screen.findByText('Your account has been deleted.')).toBeInTheDocument()
    // Marqueur propre à l'écran de connexion (« Sign in » existe deux fois : onglet et bouton).
    expect(screen.getByRole('button', { name: 'Enter without an account' })).toBeInTheDocument()
  })
})
