import { useEffect, useState } from 'react'
import { api } from '../api.js'

const emptyForm = { employeeCode: '', fullName: '', email: '', role: '', department: '' }

export default function EmployeesPage() {
  const [employees, setEmployees] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  const load = () => api.getEmployees().then(setEmployees).catch((e) => setError(e.message))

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
      const created = await api.createEmployee(form)
      setSuccess(`Employee ${created.employeeCode} created successfully.`)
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
      <h2 className="page-title">Employee Management</h2>
      <p className="page-subtitle">Quản lý danh sách nhân viên của công ty.</p>

      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}

      <div className="card">
        <h3>Create Employee</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div>
              <label>Employee Code</label>
              <input name="employeeCode" value={form.employeeCode} onChange={handleChange} placeholder="EMP001" required />
            </div>
            <div>
              <label>Full Name</label>
              <input name="fullName" value={form.fullName} onChange={handleChange} placeholder="Tuan Ho Anh" required />
            </div>
            <div>
              <label>Email</label>
              <input name="email" type="email" value={form.email} onChange={handleChange} placeholder="tuanha@company.com" required />
            </div>
            <div>
              <label>Role</label>
              <input name="role" value={form.role} onChange={handleChange} placeholder="Senior Developer" required />
            </div>
            <div>
              <label>Department</label>
              <input name="department" value={form.department} onChange={handleChange} placeholder="FSOFT-Q1" required />
            </div>
          </div>
          <div className="actions">
            <button type="submit" disabled={loading}>Add Employee</button>
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Employees ({employees.length})</h3>
        {employees.length === 0 ? (
          <p className="empty">No employees yet. Create the first one above.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Code</th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Department</th>
              </tr>
            </thead>
            <tbody>
              {employees.map((e) => (
                <tr key={e.employeeId}>
                  <td>{e.employeeId}</td>
                  <td>{e.employeeCode}</td>
                  <td>{e.fullName}</td>
                  <td>{e.email}</td>
                  <td>{e.role}</td>
                  <td>{e.department}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
