export async function api(path, { method = 'GET', body, adminKey } = {}) {
  const headers = {}
  if (body) headers['Content-Type'] = 'application/json'
  if (adminKey) headers['X-Admin-Key'] = adminKey
  let response
  try {
    response = await fetch(`/api${path}`, { method, headers, body: body && JSON.stringify(body) })
  } catch {
    throw new Error('Server nicht erreichbar.')
  }
  if (response.status === 204) return null
  const data = await response.json().catch(() => null)
  if (!response.ok) throw new Error(data?.detail || `Fehler ${response.status}`)
  return data
}

export const chf = (value) => `CHF ${Number(value).toFixed(2)}`
