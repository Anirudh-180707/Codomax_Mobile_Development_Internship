import { auth } from './firebase'

const BASE = import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8000'

export async function api(path, options = {}) {
  const token = auth?.currentUser ? await auth.currentUser.getIdToken() : null
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  if (token) headers.Authorization = `Bearer ${token}`
  const response = await fetch(`${BASE}${path}`, { ...options, headers })
  const body = response.status === 204 ? null : await response.json().catch(() => ({}))
  if (!response.ok) throw new Error(body?.detail || `Request failed (${response.status})`)
  return body
}
