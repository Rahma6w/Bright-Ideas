import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/account.js', async (importOriginal) => ({
  ...(await importOriginal()),
  deleteAccount: vi.fn(),
}))

import { deleteAccount } from '../../Data/account.js'
import DeleteAccount from './DeleteAccount.jsx'

function setup() {
  const onDeleted = vi.fn()
  const onCancel = vi.fn()
  render(<DeleteAccount onDeleted={onDeleted} onCancel={onCancel} />)
  return { onDeleted, onCancel }
}

async function fill(password, word) {
  if (password) await userEvent.type(screen.getByLabelText('Your password'), password)
  if (word) await userEvent.type(screen.getByLabelText('Type DELETE to confirm'), word)
}

const submit = () => userEvent.click(screen.getByRole('button', { name: 'Delete my account' }))

beforeEach(() => vi.clearAllMocks())

describe('DeleteAccount', () => {
  it('asks for the password and the word, and calls nothing when they are missing', async () => {
    setup()
    await submit()
    expect(screen.getByText('Enter your password.')).toBeInTheDocument()
    expect(screen.getByText('Type DELETE to confirm.')).toBeInTheDocument()
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(deleteAccount).not.toHaveBeenCalled()
  })

  it('refuses a wrong confirmation word', async () => {
    setup()
    await fill('secret-pass-1', 'REMOVE')
    await submit()
    expect(screen.getByText('Type DELETE to confirm.')).toBeInTheDocument()
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
  })

  it('opens a final confirmation and deletes nothing before it is confirmed', async () => {
    setup()
    await fill('secret-pass-1', 'delete')
    await submit()
    expect(screen.getByRole('alertdialog')).toBeInTheDocument()
    expect(deleteAccount).not.toHaveBeenCalled()
  })

  it('deletes the account after the final confirmation and reports it', async () => {
    deleteAccount.mockResolvedValue(null)
    const { onDeleted } = setup()
    await fill('secret-pass-1', 'delete')
    await submit()
    await userEvent.click(screen.getByRole('button', { name: 'Delete account' }))
    expect(deleteAccount).toHaveBeenCalledWith('secret-pass-1', 'delete')
    expect(onDeleted).toHaveBeenCalledWith('Your account has been deleted.')
  })

  it('closes the final confirmation with Cancel and keeps the account', async () => {
    const { onDeleted } = setup()
    await fill('secret-pass-1', 'DELETE')
    await submit()
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(deleteAccount).not.toHaveBeenCalled()
    expect(onDeleted).not.toHaveBeenCalled()
  })

  it('shows a wrong password under the field and closes the confirmation', async () => {
    const error = Object.assign(new Error('Please check the highlighted fields.'), {
      status: 400,
      fieldErrors: { password: 'Incorrect password.' },
    })
    deleteAccount.mockRejectedValue(error)
    const { onDeleted } = setup()
    await fill('wrong-pass-1', 'DELETE')
    await submit()
    await userEvent.click(screen.getByRole('button', { name: 'Delete account' }))
    expect(await screen.findByText('Incorrect password.')).toBeInTheDocument()
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(onDeleted).not.toHaveBeenCalled()
  })

  it('shows other errors at the top of the form', async () => {
    deleteAccount.mockRejectedValue(Object.assign(new Error('Too many attempts.'), { status: 429, fieldErrors: {} }))
    setup()
    await fill('secret-pass-1', 'DELETE')
    await submit()
    await userEvent.click(screen.getByRole('button', { name: 'Delete account' }))
    expect(await screen.findByRole('alert')).toHaveTextContent('Too many attempts.')
  })

  it('lets the person keep the account', async () => {
    const { onCancel } = setup()
    await userEvent.click(screen.getByRole('button', { name: 'Keep my account' }))
    expect(onCancel).toHaveBeenCalledTimes(1)
  })
})
