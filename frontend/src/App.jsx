import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import EmployeesPage from './pages/EmployeesPage.jsx'
import ProjectsPage from './pages/ProjectsPage.jsx'
import AllocationsPage from './pages/AllocationsPage.jsx'
import ReportsPage from './pages/ReportsPage.jsx'
import AiPage from './pages/AiPage.jsx'

export default function App() {
  return (
    <div className="layout">
      <aside className="sidebar">
        <h1>
          <span>KhoaHD19</span> Resource Allocation
        </h1>
        <nav>
          <NavLink to="/employees">👤 Employees</NavLink>
          <NavLink to="/projects">📁 Projects</NavLink>
          <NavLink to="/allocations">🧩 Allocations</NavLink>
          <NavLink to="/reports">📊 Reports</NavLink>
          <NavLink to="/ai">🤖 AI Assistant</NavLink>
        </nav>
      </aside>
      <main className="content">
        <Routes>
          <Route path="/" element={<Navigate to="/employees" replace />} />
          <Route path="/employees" element={<EmployeesPage />} />
          <Route path="/projects" element={<ProjectsPage />} />
          <Route path="/allocations" element={<AllocationsPage />} />
          <Route path="/reports" element={<ReportsPage />} />
          <Route path="/ai" element={<AiPage />} />
        </Routes>
      </main>
    </div>
  )
}
