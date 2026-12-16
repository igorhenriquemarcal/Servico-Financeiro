import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    // PROXY: o site chama "/api/auth/login" e o Vite repassa para "http://localhost:8080/auth/login".
    // Para o navegador é tudo o mesmo endereço (localhost:5173), então não precisamos liberar CORS na API.
    proxy: {
      '/api': {
        // API_URL permite apontar para outra API (ex.: uma cópia de teste na 8081); o padrão é a 8080
        target: process.env.API_URL ?? 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (caminho) => caminho.replace(/^\/api/, ''),
      },
    },
  },
})
