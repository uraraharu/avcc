import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  // Port attendu par Keycloak (FRONT_URL) et par l'API (CORS_ORIGINES)
  server: { port: 5173, strictPort: true },
})
