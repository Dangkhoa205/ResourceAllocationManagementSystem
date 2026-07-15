import { useEffect, useState } from 'react'
import { api } from '../api.js'

function ProgressBar({ value }) {
  const width = Math.min(100, Math.max(0, value))
  const cls = value >= 100 ? 'full' : value > 90 ? 'high' : ''
  return (
    <span>
      <span className="progress">
        <div className={cls} style={{ width: `${width}%` }} />
      </span>
      {value}%
    </span>
  )
}

export default function ReportsPage() {
  const [tab, setTab] = useState('utilization')
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    setError('')
    const fetchers = {
      utilization: api.getUtilization,
      available: api.getAvailable,
      overloaded: api.getOverloaded,
    }
    fetchers[tab]()
      .then(setRows)
      .catch((e) => setError(e.message))
  }, [tab])

  return (
    <div>
      <h2 className="page-title">Reports</h2>
      <p className="page-subtitle">Theo dõi workload và utilization của nhân sự.</p>

      <div className="tabs">
        <button className={tab === 'utilization' ? 'active' : ''} onClick={() => setTab('utilization')}>
          Utilization
        </button>
        <button className={tab === 'available' ? 'active' : ''} onClick={() => setTab('available')}>
          Available Resources
        </button>
        <button className={tab === 'overloaded' ? 'active' : ''} onClick={() => setTab('overloaded')}>
          Overloaded (&gt; 90%)
        </button>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        {rows.length === 0 ? (
          <p className="empty">No data for this report.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Code</th>
                <th>Employee</th>
                <th>Role</th>
                <th>Total Allocation</th>
                {tab === 'available' && <th>Available</th>}
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.employeeId}>
                  <td>{r.employeeCode}</td>
                  <td>{r.fullName}</td>
                  <td>{r.role}</td>
                  <td>
                    <ProgressBar value={r.totalAllocation} />
                  </td>
                  {tab === 'available' && <td>{r.available}%</td>}
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
