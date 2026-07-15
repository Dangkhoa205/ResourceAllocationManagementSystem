import { useState } from 'react'
import { api } from '../api.js'

export default function AiPage() {
  const [query, setQuery] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const run = async (fn) => {
    if (!query.trim()) {
      setError('Please enter a query first.')
      return
    }
    setError('')
    setLoading(true)
    setResult(null)
    try {
      setResult(await fn(query))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">AI Assistant</h2>
      <p className="page-subtitle">
        Hỏi bằng ngôn ngữ tự nhiên để tìm resource hoặc phát hiện rủi ro capacity.
      </p>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <h3>Query</h3>
        <textarea
          rows={3}
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder='Ví dụ: "Tìm Java Developer còn tối thiểu 50% available." hoặc "Sprint tới cần thêm 2 Java Developer."'
        />
        <div className="actions">
          <button onClick={() => run(api.aiRecommend)} disabled={loading}>
            🔎 Resource Recommendation
          </button>
          <button onClick={() => run(api.aiRisk)} disabled={loading} className="secondary">
            ⚠️ Risk Detection
          </button>
        </div>
        <p className="hint">
          Recommendation: tìm nhân sự phù hợp còn availability. Risk Detection: đánh giá rủi ro
          capacity của team cho nhu cầu sắp tới.
        </p>
      </div>

      {loading && <div className="card">Analyzing…</div>}

      {result && (
        <div className="card">
          <h3>Result</h3>
          <div className="ai-result">{JSON.stringify(result, null, 2)}</div>
        </div>
      )}
    </div>
  )
}
