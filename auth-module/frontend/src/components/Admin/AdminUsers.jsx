import { useEffect, useRef, useState } from 'react'
import { listUsers } from '../../Data/admin.js'
import AdminUserDetail from './AdminUserDetail.jsx'
import { StatusBadge, formatDate } from './AdminShared.jsx'
import styles from './Admin.module.css'

// Liste des comptes avec recherche (nom ou e-mail), filtre par statut et pagination.
function AdminUsers({ onSignedOut }) {
  const [text, setText] = useState('')
  const [query, setQuery] = useState('')
  const [status, setStatus] = useState('')
  const [role, setRole] = useState('')
  const [page, setPage] = useState(0)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [selectedId, setSelectedId] = useState(null)
  const [reloadKey, setReloadKey] = useState(0)
  // Référence stable : évite de relancer la recherche quand le parent recrée sa fonction.
  const signedOut = useRef(onSignedOut)
  signedOut.current = onSignedOut

  // Recherche différée : on interroge le serveur 300 ms après la dernière frappe.
  useEffect(() => {
    const timer = setTimeout(() => {
      setQuery(text)
      setPage(0)
    }, 300)
    return () => clearTimeout(timer)
  }, [text])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    listUsers({ query, status, role, page })
      .then((data) => {
        if (cancelled) return
        setResult(data)
        setLoading(false)
      })
      .catch((err) => {
        if (cancelled) return
        // Session expirée ou rôle perdu : retour à l'écran de connexion.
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
  }, [query, status, role, page, reloadKey])

  if (selectedId) {
    return (
      <section>
        <h2 className={styles.sectionTitle}>User details</h2>
        <AdminUserDetail
          id={selectedId}
          onBack={() => setSelectedId(null)}
          onChanged={() => setReloadKey((key) => key + 1)}
          onSignedOut={onSignedOut}
        />
      </section>
    )
  }

  const filtering = Boolean(query.trim() || status || role)
  const users = result?.items ?? []

  return (
    <section>
      <h2 className={styles.sectionTitle}>Users</h2>

      <div className={styles.toolbar}>
        <input
          type="search"
          aria-label="Search users"
          placeholder="Search by name or email"
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
        <select
          aria-label="Filter by status"
          value={status}
          onChange={(e) => {
            setStatus(e.target.value)
            setPage(0)
          }}
        >
          <option value="">All statuses</option>
          <option value="ACTIVE">Active</option>
          <option value="SUSPENDED">Suspended</option>
        </select>
        <select
          aria-label="Filter by role"
          value={role}
          onChange={(e) => {
            setRole(e.target.value)
            setPage(0)
          }}
        >
          <option value="">All roles</option>
          <option value="MEMBER">Members</option>
          <option value="ADMIN">Administrators</option>
        </select>
      </div>

      {error && <p className={styles.state} role="alert">{error}</p>}
      {!error && loading && !result && <p className={styles.state}>Loading users...</p>}
      {!error && result && users.length === 0 && (
        <p className={styles.state}>
          {filtering ? 'No users match your search.' : 'There are no accounts yet.'}
        </p>
      )}

      {!error && users.length > 0 && (
        <ul className={styles.list} aria-busy={loading}>
          <li className={styles.columns} aria-hidden="true">
            <span>Name</span>
            <span>Email</span>
            <span>Role</span>
            <span>Status</span>
            <span>Joined</span>
          </li>
          {users.map((user) => (
            <li key={user.id}>
              <button type="button" className={styles.row} onClick={() => setSelectedId(user.id)}>
                <span className={`${styles.name} ${styles.cut}`}>{user.fullName}</span>
                <span className={styles.cut}>{user.email}</span>
                <span className={`${styles.badge} ${user.role === 'ADMIN' ? styles.admin : styles.member}`}>
                  {user.role === 'ADMIN' ? 'Admin' : 'Member'}
                </span>
                <StatusBadge status={user.status} />
                <span className={styles.joined}>{formatDate(user.createdAt)}</span>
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
            Page {result.page + 1} of {result.totalPages} ({result.totalItems} users)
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

export default AdminUsers
