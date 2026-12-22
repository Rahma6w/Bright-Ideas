import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/admin.js', () => ({
  getPublication: vi.fn(),
  hidePublication: vi.fn(),
  restorePublication: vi.fn(),
}))

import { getPublication, hidePublication, restorePublication } from '../../Data/admin.js'
import AdminPublicationDetail from './AdminPublicationDetail.jsx'

const visible = { id: '1', title: 'A park bench', description: 'The full description of the idea.', category: 'Community', visibility: 'PUBLIC', authorId: 'u1', authorName: 'Alex Morgan', createdAt: '2026-12-02T10:00:00Z', updatedAt: '2026-12-02T11:00:00Z', hidden: false, hiddenAt: null }
const hidden = { ...visible, hidden: true, hiddenAt: '2026-12-10T09:00:00Z' }

function setup() {
  const onBack = vi.fn()
  const onChanged = vi.fn()
  const onSignedOut = vi.fn()
  render(<AdminPublicationDetail id="1" onBack={onBack} onChanged={onChanged} onSignedOut={onSignedOut} />)
  return { onBack, onChanged, onSignedOut }
}

beforeEach(() => vi.clearAllMocks())

describe('AdminPublicationDetail', () => {
  it('shows the publication with its owner and full description', async () => {
    getPublication.mockResolvedValue(visible)
    setup()
    expect(await screen.findByText('The full description of the idea.')).toBeInTheDocument()
    expect(screen.getByText('Alex Morgan')).toBeInTheDocument()
    expect(screen.getByText('Visible')).toBeInTheDocument()
    expect(screen.queryByText('Hidden on')).not.toBeInTheDocument()
  })

  it('says so when the author account no longer exists', async () => {
    getPublication.mockResolvedValue({ ...visible, authorName: null })
    setup()
    expect(await screen.findByText(/Unknown author/)).toBeInTheDocument()
  })

  it('asks for confirmation before hiding, then hides', async () => {
    getPublication.mockResolvedValue(visible)
    hidePublication.mockResolvedValue(hidden)
    const { onChanged } = setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Hide publication' }))
    expect(screen.getByRole('alertdialog', { name: 'Hide “A park bench”?' })).toBeInTheDocument()
    expect(hidePublication).not.toHaveBeenCalled()

    await userEvent.click(screen.getAllByRole('button', { name: 'Hide publication' }).at(-1))

    expect(hidePublication).toHaveBeenCalledWith('1')
    expect(await screen.findByText('Publication hidden.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Restore publication' })).toBeInTheDocument()
    expect(screen.getByText('Hidden on')).toBeInTheDocument()
    expect(onChanged).toHaveBeenCalled()
  })

  it('does not hide when the confirmation is cancelled', async () => {
    getPublication.mockResolvedValue(visible)
    setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Hide publication' }))
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(hidePublication).not.toHaveBeenCalled()
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
  })

  it('asks for confirmation before restoring, then restores', async () => {
    getPublication.mockResolvedValue(hidden)
    restorePublication.mockResolvedValue(visible)
    const { onChanged } = setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Restore publication' }))
    expect(restorePublication).not.toHaveBeenCalled()

    await userEvent.click(screen.getAllByRole('button', { name: 'Restore publication' }).at(-1))

    expect(restorePublication).toHaveBeenCalledWith('1')
    expect(await screen.findByText('Publication restored.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Hide publication' })).toBeInTheDocument()
    expect(onChanged).toHaveBeenCalled()
  })

  it('shows the error when the action fails', async () => {
    getPublication.mockResolvedValue(visible)
    hidePublication.mockRejectedValue(new Error('Publication not found.'))
    setup()
    await userEvent.click(await screen.findByRole('button', { name: 'Hide publication' }))
    await userEvent.click(screen.getAllByRole('button', { name: 'Hide publication' }).at(-1))
    expect(await screen.findByRole('alert')).toHaveTextContent('Publication not found.')
  })

  it('returns to the sign-in screen when the session is lost', async () => {
    getPublication.mockRejectedValue(Object.assign(new Error('You need to sign in.'), { status: 403 }))
    const { onSignedOut } = setup()
    await vi.waitFor(() => expect(onSignedOut).toHaveBeenCalled())
  })
})
