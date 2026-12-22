import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/api.js', () => ({ get: vi.fn(), post: vi.fn() }))

import { post } from '../../Data/api.js'
import AdminLogin from './AdminLogin.jsx'

function setup() {
  const onConnected = vi.fn()
  const onBack = vi.fn()
  render(<AdminLogin onConnected={onConnected} onBack={onBack} />)
  return { onConnected, onBack }
}

async function signIn(email = 'admin@example.com', password = 'secret-pass-1') {
  await userEvent.type(screen.getByLabelText('Email'), email)
  await userEvent.type(screen.getByLabelText('Password'), password)
  await userEvent.click(screen.getByRole('button', { name: 'Sign in' }))
}

beforeEach(() => vi.clearAllMocks())

describe('AdminLogin', () => {
  it('validates the fields before calling the server', async () => {
    setup()
    await userEvent.click(screen.getByRole('button', { name: 'Sign in' }))
    expect(screen.getByText('Enter your email.')).toBeInTheDocument()
    expect(screen.getByText('Enter your password.')).toBeInTheDocument()
    expect(post).not.toHaveBeenCalled()
  })

  it('opens the administration for an administrator', async () => {
    const admin = { id: '1', fullName: 'Admin One', email: 'admin@example.com', role: 'ADMIN' }
    post.mockResolvedValue(admin)
    const { onConnected } = setup()
    await signIn()
    expect(post).toHaveBeenCalledWith('/api/auth/login', { email: 'admin@example.com', password: 'secret-pass-1' })
    expect(onConnected).toHaveBeenCalledWith(admin)
  })

  it('signs a member out again and explains that the account has no access', async () => {
    post.mockResolvedValueOnce({ id: '2', role: 'MEMBER' }).mockResolvedValueOnce(null)
    const { onConnected } = setup()
    await signIn('member@example.com')
    expect(await screen.findByRole('alert')).toHaveTextContent('This account does not have administrator access.')
    expect(post).toHaveBeenLastCalledWith('/api/auth/logout')
    expect(onConnected).not.toHaveBeenCalled()
  })

  it('shows the error sent by the server', async () => {
    post.mockRejectedValue(new Error('Incorrect email or password.'))
    setup()
    await signIn()
    expect(await screen.findByRole('alert')).toHaveTextContent('Incorrect email or password.')
  })

  it('goes back to the app', async () => {
    const { onBack } = setup()
    await userEvent.click(screen.getByRole('button', { name: 'Back to the app' }))
    expect(onBack).toHaveBeenCalled()
  })
})
