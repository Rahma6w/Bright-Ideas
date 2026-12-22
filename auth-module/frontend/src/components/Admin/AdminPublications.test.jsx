import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

vi.mock('../../Data/admin.js', () => ({
  listPublications: vi.fn(),
  listCategories: vi.fn(),
  getPublication: vi.fn(),
  hidePublication: vi.fn(),
  restorePublication: vi.fn(),
}))

import { getPublication, listCategories, listPublications } from '../../Data/admin.js'
import AdminPublications from './AdminPublications.jsx'

const bench = { id: '1', title: 'A park bench', description: 'Brings people together', category: 'Community', visibility: 'PUBLIC', authorId: 'u1', authorName: 'Alex Morgan', createdAt: '2026-12-02T10:00:00Z', hidden: false }
const spam = { id: '2', title: 'Buy cheap watches', description: 'Click here', category: 'Tech', visibility: 'PUBLIC', authorId: 'u2', authorName: null, createdAt: '2026-12-03T10:00:00Z', hidden: true, hiddenAt: '2026-12-04T10:00:00Z' }

const page = (items, extra = {}) => ({ items, page: 0, size: 20, totalItems: items.length, totalPages: 1, ...extra })

function setup() {
  const onSignedOut = vi.fn()
  render(<AdminPublications onSignedOut={onSignedOut} />)
  return { onSignedOut }
}

const lastCall = () => listPublications.mock.calls.at(-1)[0]

beforeEach(() => {
  vi.clearAllMocks()
  listPublications.mockResolvedValue(page([bench, spam]))
  listCategories.mockResolvedValue(['Community', 'Tech'])
})

describe('AdminPublications', () => {
  it('lists the publications with author, category and moderation state', async () => {
    setup()
    expect(await screen.findByText('A park bench')).toBeInTheDocument()
    const list = within(screen.getByRole('list'))
    expect(list.getByText('Alex Morgan')).toBeInTheDocument()
    expect(list.getByText('Unknown author')).toBeInTheDocument()
    expect(list.getByText('Hidden')).toBeInTheDocument()
    expect(list.getByText('Visible')).toBeInTheDocument()
    expect(listPublications).toHaveBeenCalledWith({ query: '', category: '', status: '', page: 0 })
  })

  it('fills the category filter from the server', async () => {
    setup()
    expect(await screen.findByRole('option', { name: 'Community' })).toBeInTheDocument()
    expect(screen.getByRole('option', { name: 'Tech' })).toBeInTheDocument()
  })

  it('still lists publications when the categories cannot be loaded', async () => {
    listCategories.mockRejectedValue(new Error('boom'))
    setup()
    expect(await screen.findByText('A park bench')).toBeInTheDocument()
  })

  it('searches on the server a moment after the last keystroke', async () => {
    setup()
    await screen.findByText('A park bench')
    await userEvent.type(screen.getByLabelText('Search publications'), 'bench')
    await waitFor(() => expect(lastCall()).toEqual({ query: 'bench', category: '', status: '', page: 0 }))
  })

  it('filters by category and by moderation state', async () => {
    setup()
    await screen.findByText('A park bench')
    await userEvent.selectOptions(screen.getByLabelText('Filter by category'), 'Tech')
    await waitFor(() => expect(lastCall().category).toBe('Tech'))
    await userEvent.selectOptions(screen.getByLabelText('Filter by moderation'), 'HIDDEN')
    await waitFor(() => expect(lastCall()).toEqual({ query: '', category: 'Tech', status: 'HIDDEN', page: 0 }))
  })

  it('tells the person when nothing matches', async () => {
    listPublications.mockResolvedValue(page([], { totalItems: 0, totalPages: 0 }))
    setup()
    await userEvent.selectOptions(await screen.findByLabelText('Filter by moderation'), 'HIDDEN')
    expect(await screen.findByText('No publications match your search.')).toBeInTheDocument()
  })

  it('shows the server error', async () => {
    listPublications.mockRejectedValue(new Error("We can't reach the server. Please try again."))
    setup()
    expect(await screen.findByRole('alert')).toHaveTextContent("We can't reach the server.")
  })

  it('returns to the sign-in screen when the session is lost', async () => {
    listPublications.mockRejectedValue(Object.assign(new Error('You need to sign in to continue.'), { status: 401 }))
    const { onSignedOut } = setup()
    await waitFor(() => expect(onSignedOut).toHaveBeenCalled())
  })

  it('moves through the pages', async () => {
    listPublications.mockResolvedValue(page([bench], { totalItems: 41, totalPages: 3 }))
    setup()
    expect(await screen.findByText('Page 1 of 3 (41 publications)')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Next' }))
    await waitFor(() => expect(lastCall().page).toBe(1))
  })

  it('opens the details of a publication and comes back', async () => {
    getPublication.mockResolvedValue({ ...bench, description: 'Full text' })
    setup()
    await userEvent.click(await screen.findByRole('button', { name: /A park bench/ }))
    expect(await screen.findByText('Hide publication')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Back to publications' }))
    expect(await screen.findByLabelText('Search publications')).toBeInTheDocument()
  })
})
