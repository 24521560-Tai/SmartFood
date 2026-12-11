
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],

  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:5222',
        changeOrigin: true,
        secure: false,
      },

      '/uploads': {
        target: 'http://localhost:5222',
        changeOrigin: true,
        secure: false,
      },
    },
  },
})
