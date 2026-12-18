import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// React.js + JavaScript frontend. The dev proxy forwards /api calls to the
// Spring Boot backend on port 8080, so no CORS issues during development.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080'
    }
  }
});
