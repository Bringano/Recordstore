import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const proxy = {
    '/api/auth/login': env.USER_SERVICE_URL || 'http://localhost:8081',
    '/api/music-products': env.PRODUCT_SERVICE_URL || 'http://localhost:8083',
  }
  return { plugins: [react()], server: { proxy }, preview: { proxy } }
})
