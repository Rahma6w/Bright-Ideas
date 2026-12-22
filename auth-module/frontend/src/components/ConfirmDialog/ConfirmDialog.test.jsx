import { describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import ConfirmDialog from './ConfirmDialog.jsx'

function setup(props = {}) {
  const onConfirm = vi.fn()
  const onCancel = vi.fn()
  render(
    <ConfirmDialog title="Suspend Jean?" confirmLabel="Suspend account" onConfirm={onConfirm} onCancel={onCancel} {...props}>
      They will be signed out.
    </ConfirmDialog>,
  )
  return { onConfirm, onCancel }
}

describe('ConfirmDialog', () => {
  it('shows the title, the explanation and both buttons', () => {
    setup()
    expect(screen.getByRole('alertdialog', { name: 'Suspend Jean?' })).toBeInTheDocument()
    expect(screen.getByText('They will be signed out.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Suspend account' })).toBeInTheDocument()
  })

  it('puts the focus on Cancel so Enter cannot confirm by accident', () => {
    setup()
    expect(screen.getByRole('button', { name: 'Cancel' })).toHaveFocus()
  })

  it('confirms and cancels with the buttons', async () => {
    const { onConfirm, onCancel } = setup()
    await userEvent.click(screen.getByRole('button', { name: 'Suspend account' }))
    expect(onConfirm).toHaveBeenCalledTimes(1)
    await userEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(onCancel).toHaveBeenCalledTimes(1)
  })

  it('cancels with the Escape key', async () => {
    const { onCancel } = setup()
    await userEvent.keyboard('{Escape}')
    expect(onCancel).toHaveBeenCalledTimes(1)
  })

  it('keeps the focus inside the dialog when Tab goes past the last button', async () => {
    setup()
    await userEvent.tab()
    expect(screen.getByRole('button', { name: 'Suspend account' })).toHaveFocus()
    await userEvent.tab()
    expect(screen.getByRole('button', { name: 'Cancel' })).toHaveFocus()
  })

  it('ignores Escape and disables the buttons while busy', async () => {
    const { onCancel } = setup({ busy: true })
    await userEvent.keyboard('{Escape}')
    expect(onCancel).not.toHaveBeenCalled()
    expect(screen.getByRole('button', { name: 'Cancel' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Please wait...' })).toBeDisabled()
  })
})
