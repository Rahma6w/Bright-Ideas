// Adresse du backend Spring Boot
const API_URL = 'http://localhost:8080'

async function request(path, options) {
  let response
  try {
    // credentials: 'include' envoie le cookie de session
    response = await fetch(API_URL + path, { credentials: 'include', ...options })
  } catch {
    throw new Error("We can't reach the server. Please try again.")
  }

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    const error = new Error(data?.message || 'Something went wrong.')
    error.status = response.status
    error.fieldErrors = data?.fieldErrors || {}
    throw error
  }
  return data
}

export function get(path) {
  return request(path)
}

export async function post(path, body) {
  // Le backend demande un token CSRF pour chaque POST
  const csrf = await get('/api/auth/csrf')

  return request(path, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      [csrf.headerName]: csrf.token,
    },
    body: JSON.stringify(body),
  })
}
