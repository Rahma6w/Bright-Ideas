import { get, post } from './api.js'

function addCommon(params, { query = '', page = 0, size = 20 }) {
  if (query.trim()) params.set('query', query.trim())
  params.set('page', String(page))
  params.set('size', String(size))
}

// Adresse de la liste des comptes : /api/admin/users?status=...&role=...&query=...&page=...
export function buildUsersPath({ query = '', status = '', role = '', page = 0, size = 20 } = {}) {
  const params = new URLSearchParams()
  if (status) params.set('status', status)
  if (role) params.set('role', role)
  addCommon(params, { query, page, size })
  return '/api/admin/users?' + params.toString()
}

// Adresse de la liste des publications : filtres facultatifs, ajoutés seulement s'ils sont remplis.
export function buildPublicationsPath({ query = '', category = '', visibility = '', status = '', page = 0, size = 20 } = {}) {
  const params = new URLSearchParams()
  if (category) params.set('category', category)
  if (visibility) params.set('visibility', visibility)
  if (status) params.set('status', status)
  addCommon(params, { query, page, size })
  return '/api/admin/publications?' + params.toString()
}

const userPath = (id) => '/api/admin/users/' + encodeURIComponent(id)
const publicationPath = (id) => '/api/admin/publications/' + encodeURIComponent(id)

export const listUsers = (options) => get(buildUsersPath(options))
export const getUser = (id) => get(userPath(id))
export const suspendUser = (id) => post(userPath(id) + '/suspend')
export const reactivateUser = (id) => post(userPath(id) + '/reactivate')

export const listPublications = (options) => get(buildPublicationsPath(options))
export const listCategories = () => get('/api/admin/publications/categories')
export const getPublication = (id) => get(publicationPath(id))
export const hidePublication = (id) => post(publicationPath(id) + '/hide')
export const restorePublication = (id) => post(publicationPath(id) + '/restore')
