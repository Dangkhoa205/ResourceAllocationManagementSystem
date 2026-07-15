import { useEffect, useState } from 'react'
import { api } from '../api.js'

const emptyForm = {
  projectCode: '',
  projectName: '',
  customer: '',
  startDate: '',
  endDate: '',
  status: 'PLANNING',
}

export default function ProjectsPage() {
  const [projects, setProjects] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  const load = () => api.getProjects().then(setProjects).catch((e) => setError(e.message))

  useEffect(() => {
    load()
  }, [])

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)
    try {
      const payload = {
        ...form,
        startDate: form.startDate || null,
        endDate: form.endDate || null,
      }
      const created = await api.createProject(payload)
      setSuccess(`Project ${created.projectCode} created successfully.`)
      setForm(emptyForm)
      await load()
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">Project Management</h2>
      <p className="page-subtitle">Quản lý các dự án đang triển khai.</p>

      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}

      <div className="card">
        <h3>Create Project</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div>
              <label>Project Code</label>
              <input name="projectCode" value={form.projectCode} onChange={handleChange} placeholder="NCG" required />
            </div>
            <div>
              <label>Project Name</label>
              <input name="projectName" value={form.projectName} onChange={handleChange} placeholder="NCG Banking" required />
            </div>
            <div>
              <label>Customer</label>
              <input name="customer" value={form.customer} onChange={handleChange} placeholder="ABC Corp" />
            </div>
            <div>
              <label>Start Date</label>
              <input name="startDate" type="date" value={form.startDate} onChange={handleChange} />
            </div>
            <div>
              <label>End Date</label>
              <input name="endDate" type="date" value={form.endDate} onChange={handleChange} />
            </div>
            <div>
              <label>Status</label>
              <select name="status" value={form.status} onChange={handleChange}>
                <option value="PLANNING">PLANNING</option>
                <option value="ACTIVE">ACTIVE</option>
                <option value="COMPLETED">COMPLETED</option>
              </select>
            </div>
          </div>
          <div className="actions">
            <button type="submit" disabled={loading}>Add Project</button>
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Projects ({projects.length})</h3>
        {projects.length === 0 ? (
          <p className="empty">No projects yet. Create the first one above.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Code</th>
                <th>Name</th>
                <th>Customer</th>
                <th>Start</th>
                <th>End</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {projects.map((p) => (
                <tr key={p.projectId}>
                  <td>{p.projectId}</td>
                  <td>{p.projectCode}</td>
                  <td>{p.projectName}</td>
                  <td>{p.customer}</td>
                  <td>{p.startDate || '—'}</td>
                  <td>{p.endDate || '—'}</td>
                  <td>
                    <span className={`badge ${p.status}`}>{p.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
