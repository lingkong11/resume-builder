import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // pdfjs-dist v4 需要指向 ESM build 目录
      'pdfjs-dist': fileURLToPath(new URL('node_modules/pdfjs-dist', import.meta.url))
    }
  },
  // 【重要】不要把 pdfjs-dist 放入 optimizeDeps！v4 是纯 ESM，
  // Vite 预构建会把它打成 CJS 导致 worker 加载失败
  optimizeDeps: {
    exclude: ['pdfjs-dist']
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
