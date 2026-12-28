import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [react()],
  server: {
    // Forward /api calls to Spring Boot. The browser then sees one origin
    // (localhost:5173), so cookies work and no CORS setup is needed.
    proxy: { '/api': 'http://localhost:8080' },
  },
})