import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Proxy API paths to the Spring Boot backend so the frontend can use relative URLs
const backend = process.env.BACKEND_URL || 'http://localhost:8080'
const apiPaths = ['/employees', '/projects', '/allocations', '/reports', '/ai']

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: Object.fromEntries(apiPaths.map((p) => [p, { target: backend, changeOrigin: true }])),
  },
})
