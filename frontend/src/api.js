// Simple API client. Calls go to /api/* so SPA routes never collide with API paths;
// the dev proxy (Vite) and nginx strip the /api prefix before forwarding to Spring Boot.
async function request(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (res.status === 204) return null
  const body = await res.json().catch(() => null)
  if (!res.ok) {
    throw new Error(body?.message || `Request failed with status ${res.status}`)
  }
  return body
}

export const api = {
  // Employees
  getEmployees: () => request('/employees'),
  createEmployee: (data) => request('/employees', { method: 'POST', body: JSON.stringify(data) }),
  getWorkload: (id) => request(`/employees/${id}/workload`),

  // Projects
  getProjects: () => request('/projects'),
  createProject: (data) => request('/projects', { method: 'POST', body: JSON.stringify(data) }),

  // Allocations
  getAllocations: () => request('/allocations'),
  createAllocation: (data) => request('/allocations', { method: 'POST', body: JSON.stringify(data) }),
  updateAllocation: (id, data) => request(`/allocations/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteAllocation: (id) => request(`/allocations/${id}`, { method: 'DELETE' }),

  // Reports
  getUtilization: () => request('/reports/utilization'),
  getAvailable: () => request('/reports/available'),
  getOverloaded: () => request('/reports/overloaded'),

  // AI
  aiRecommend: (query) => request('/ai/recommendation', { method: 'POST', body: JSON.stringify({ query }) }),
  aiRisk: (query) => request('/ai/risk-detection', { method: 'POST', body: JSON.stringify({ query }) }),
}
