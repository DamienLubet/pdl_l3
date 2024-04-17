import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from "path";

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  server: {
    proxy: {
      '^/images': {
        target: 'http://localhost:8181' // Spring boot backend address
      },
      '/login': {
        target: 'http://localhost:8181' // Spring boot backend address
      },
      '/register': {
        target: 'http://localhost:8181' // Spring boot backend address
      },
      '/checktoken': {
        target: 'http://localhost:8181' // Spring boot backend address
      },
      '/userinfos': {
        target: 'http://localhost:8181' // Spring boot backend address
      },
      '/unlock': {
        target: 'http://localhost:8181' // Spring boot backend address
      },
      '/setwatermark': {
        target: 'http://localhost:8181' // Spring boot backend address
      }


    }
  },
  build: {
    outDir: 'target/dist',
    assetsDir: 'static'
  }
})
