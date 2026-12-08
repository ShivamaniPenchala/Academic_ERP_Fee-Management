import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The React dev server runs on http://localhost:5173.
// Every request that starts with /api is forwarded (proxied) to Spring Boot on port 8080.
// Because of this, the browser only talks to ONE origin, so we avoid CORS and cookie problems.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
