import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// The frontend calls /api/*; the proxy strips the /api prefix and forwards
// to the Spring Boot backend, so SPA routes never collide with API paths.
const backend = process.env.BACKEND_URL || 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: backend,
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
