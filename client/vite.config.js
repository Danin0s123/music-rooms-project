import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // בפיתוח: בקשות ל-/api עוברות לצד השרת על פורט 8080
    proxy: { '/api': 'http://localhost:8080' },
  },
})
