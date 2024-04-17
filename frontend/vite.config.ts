import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from "path";


const spring_backend_address = "http://localhost:8181"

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
        target: spring_backend_address
      },
      '/login': {
        target: spring_backend_address
      },
      '/register': {
        target: spring_backend_address
      },
      '/checktoken': {
        target: spring_backend_address
      },
      '/userinfos': {
        target: spring_backend_address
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
