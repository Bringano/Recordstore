import { defineConfig, loadEnv, type ProxyOptions } from 'vite'
import react from '@vitejs/plugin-react'

function sameOriginApi(target: string): ProxyOptions {
  return {
    target,
    configure(proxy) {
      proxy.on('proxyReq', (upstream, request) => {
        const { host, origin } = request.headers
        // The browser calls Vite on its own origin. Keep the upstream CORS check for other origins.
        if (host && (origin === 'http://' + host || origin === 'https://' + host)) {
          upstream.removeHeader('origin')
        }
      })
    },
  }
}

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const proxy = {
    '/api/auth/login': sameOriginApi(env.USER_SERVICE_URL || 'http://localhost:8081'),
    '/api/discogs': sameOriginApi(env.PRODUCT_SERVICE_URL || 'http://localhost:8083'),
    '/api/albums': sameOriginApi(env.PRODUCT_SERVICE_URL || 'http://localhost:8083'),
    '/api/music-products': sameOriginApi(env.PRODUCT_SERVICE_URL || 'http://localhost:8083'),
    '/api/campaigns': sameOriginApi(env.PRODUCT_SERVICE_URL || 'http://localhost:8083'),
  }
  return { plugins: [react()], server: { proxy }, preview: { proxy } }
})
