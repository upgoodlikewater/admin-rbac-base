import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 开发时前端跑在 5173，/auth 和 /system 代理到本机后端 8080（不用配 CORS）。
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/auth': { target: 'http://localhost:8080', changeOrigin: true },
      '/system': { target: 'http://localhost:8080', changeOrigin: true }
    }
  }
})
