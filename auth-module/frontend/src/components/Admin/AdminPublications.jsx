import { useEffect, useRef, useState } from 'react'
import { listCategories, listPublications } from '../../Data/admin.js'
import AdminPublicationDetail from './AdminPublicationDetail.jsx'
import { VisibilityBadge, formatDate } from './AdminShared.jsx'
import styles from './Admin.module.css'

// Liste des publications avec recherche (titre ou description), filtres par catégorie et
// par état de modération, et pagination.
function AdminPublications({ onSignedOut }) {
  const [text, setText] = useState('')
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('')
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [categories, setCategories] = useState([])
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [selectedId, setSelectedId] = useState(null)
  const [reloadKey, setReloadKey] = useState(0)
  const signedOut = useRef(onSignedOut)
  signedOut.current = onSignedOut

  useEffect(() => {
    const timer = setTimeout(() => {
      setQuery(text)
      setPage(0)
    }, 300)
    return () => clearTimeout(timer)
  }, [text])

  // Les catégories servent seulement au filtre : une erreur ici ne bloque pas la liste.
  useEffect(() => {
    listCategories().then(setCategories).catch(() => {})
  }, [])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    listPublications({ query, category, status, page })
      .then((data) => {
        if (cancelled) return
        setResult(data)
        setLoading(false)
      })
      .catch((err) => {
        if (cancelled) return
        if (err.status === 401 || err.status === 403) {
          signedOut.current()
          return
        }
        setError(err.message)
        setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [query, category, status, page, reloadKey])

  if (selectedId) {
    return (
      <section>
        <h2 className={styles.sectionTitle}>Publication details</h2>
        <AdminPublicationDetail
          id={selectedId}
          onBack={() => setSelectedId(null)}
          onChanged={() => setReloadKey((key) => key + 1)}
          onSignedOut={onSignedOut}
        />
      </section>
    )
  }

  const filtering = Boolean(query.trim() || category || status)
  const items = result?.items ?? []

  return (
    <section>
      <h2 className={styles.sectionTitle}>Publications</h2>

      <div className={styles.toolbar}>
        <input
          type="search"
          aria-label="Search publications"
          placeholder="Search by title or description"
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
        <select
          aria-label="Filter by category"
          value={category}
          onChange={(e) => {
            setCategory(e.target.value)
            setPage(0)
          }}
        >
          <option value="">All categories</option>
          {categories.map((name) => (
            <option key={name} value={name}>{name}</option>
          ))}
        </select>
        <select
          aria-label="Filter by moderation"
          value={status}
          onChange={(e) => {
            setStatus(e.target.value)
            setPage(0)
          }}
        >
          <option value="">Visible and hidden</option>
          <option value="VISIBLE">Visible</option>
          <option value="HIDDEN">Hidden</option>
        </select>
      </div>

      {error && <p className={styles.state} role="alert">{error}</p>}
      {!error && loading && !result && <p className={styles.state}>Loading publications...</p>}
      {!error && result && items.length === 0 && (
        <p className={styles.state}>
          {filtering ? 'No publications match your search.' : 'There are no publications yet.'}
        </p>
      )}

      {!error && items.length > 0 && (
        <ul className={styles.list} aria-busy={loading}>
          <li className={`${styles.columns} ${styles.pubColumns}`} aria-hidden="true">
            <span>Publication</span>
            <span>Author</span>
            <span>Category</span>
            <span>Status</span>
            <span>Created</span>
          </li>
          {items.map((item) => (
            <li key={item.id}>
              <button type="button" className={`${styles.row} ${styles.pubRow}`} onClick={() => setSelectedId(item.id)}>
                <span className={styles.pubTitle}>
                  <span className={`${styles.name} ${styles.cut}`}>{item.title}</span>
                  <span className={`${styles.muted} ${styles.cut}`}>{item.description}</span>
                </span>
                <span className={styles.cut}>{item.authorName || 'Unknown author'}</span>
                <span className={`${styles.badge} ${styles.member}`}>{item.category || '-'}</span>
                <VisibilityBadge hidden={item.hidden} />
                <span className={styles.joined}>{formatDate(item.createdAt)}</span>
              </button>
            </li>
          ))}
        </ul>
      )}

      {!error && result && result.totalPages > 1 && (
        <nav className={styles.pagination} aria-label="Pagination">
          <button type="button" className={styles.small} disabled={page === 0} onClick={() => setPage(page - 1)}>
            Previous
          </button>
          <span>
            Page {result.page + 1} of {result.totalPages} ({result.totalItems} publications)
          </span>
          <button
            type="button"
            className={styles.small}
            disabled={page + 1 >= result.totalPages}
            onClick={() => setPage(page + 1)}
          >
            Next
          </button>
        </nav>
      )}
    </section>
  )
}

export default AdminPublications
