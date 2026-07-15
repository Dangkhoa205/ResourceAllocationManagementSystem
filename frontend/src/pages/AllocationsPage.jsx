import { useEffect, useState } from 'react'
import { api } from '../api.js'

const emptyForm = {
  employeeId: '',
  projectId: '',
  allocationPercent: '',
  roleInProject: '',
  startDate: '',
  endDate: '',
}

export default function AllocationsPage() {
  const [allocations, setAllocations] = useState([])
  const [employees, setEmployees] = useState([])
  const [projects, setProjects] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  const load = async () => {
    try {
      const [allocs, emps, projs] = await Promise.all([
        api.getAllocations(),
        api.getEmployees(),
        api.getProjects(),
      ])
      setAllocations(allocs)
      setEmployees(emps)
      setProjects(projs)
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const resetForm = () => {
    setForm(emptyForm)
    setEditingId(null)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)
    const payload = {
      employeeId: Number(form.employeeId),
      projectId: Number(form.projectId),
      allocationPercent: Number(form.allocationPercent),
      roleInProject: form.roleInProject,
      startDate: form.startDate || null,
      endDate: form.endDate || null,
    }
    try {
      if (editingId) {
        await api.updateAllocation(editingId, payload)
        setSuccess('Allocation updated successfully.')
      } else {
        await api.createAllocation(payload)
        setSuccess('Allocation created successfully.')
      }
      resetForm()
      await load()
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const startEdit = (a) => {
    setEditingId(a.allocationId)
    setForm({
      employeeId: String(a.employeeId),
      projectId: String(a.projectId),
      allocationPercent: String(a.allocationPercent),
      roleInProject: a.roleInProject || '',
      startDate: a.startDate || '',
      endDate: a.endDate || '',
    })
    setError('')
    setSuccess('')
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Remove this allocation?')) return
    setError('')
    setSuccess('')
    try {
      await api.deleteAllocation(id)
      setSuccess('Allocation removed.')
      if (editingId === id) resetForm()
      await load()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div>
      <h2 className="page-title">Resource Allocation</h2>
      <p className="page-subtitle">
        Phân bổ nhân sự vào dự án. Tổng allocation của một nhân viên không được vượt quá 100%.
      </p>

      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}

      <div className="card">
        <h3>{editingId ? `Edit Allocation #${editingId}` : 'Create Allocation'}</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div>
              <label>Employee</label>
              <select name="employeeId" value={form.employeeId} onChange={handleChange} required>
                <option value="">-- Select employee --</option>
                {employees.map((e) => (
                  <option key={e.employeeId} value={e.employeeId}>
                    {e.employeeCode} - {e.fullName}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label>Project</label>
              <select name="projectId" value={form.projectId} onChange={handleChange} required>
                <option value="">-- Select project --</option>
                {projects.map((p) => (
                  <option key={p.projectId} value={p.projectId}>
                    {p.projectCode} - {p.projectName} ({p.status})
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label>Allocation %</label>
              <input
                name="allocationPercent"
                type="number"
                min="1"
                max="100"
                value={form.allocationPercent}
                onChange={handleChange}
                placeholder="50"
                required
              />
            </div>
            <div>
              <label>Role In Project</label>
              <input name="roleInProject" value={form.roleInProject} onChange={handleChange} placeholder="Backend Developer" />
            </div>
            <div>
              <label>Start Date</label>
              <input name="startDate" type="date" value={form.startDate} onChange={handleChange} />
            </div>
            <div>
              <label>End Date</label>
              <input name="endDate" type="date" value={form.endDate} onChange={handleChange} />
            </div>
          </div>
          <div className="actions">
            <button type="submit" disabled={loading}>
              {editingId ? 'Update Allocation' : 'Add Allocation'}
            </button>
            {editingId && (
              <button type="button" className="secondary" onClick={resetForm}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Allocations ({allocations.length})</h3>
        {allocations.length === 0 ? (
          <p className="empty">No allocations yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Employee</th>
                <th>Project</th>
                <th>Percent</th>
                <th>Role</th>
                <th>Period</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {allocations.map((a) => (
                <tr key={a.allocationId}>
                  <td>{a.allocationId}</td>
                  <td>
                    {a.employeeCode} - {a.employeeName}
                  </td>
                  <td>
                    {a.projectCode} - {a.projectName}
                  </td>
                  <td>{a.allocationPercent}%</td>
                  <td>{a.roleInProject || '—'}</td>
                  <td>
                    {a.startDate || '—'} → {a.endDate || '—'}
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: 6 }}>
                      <button type="button" className="secondary" onClick={() => startEdit(a)}>
                        Edit
                      </button>
                      <button type="button" className="danger" onClick={() => handleDelete(a.allocationId)}>
                        Delete
                      </button>
                    </div>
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
