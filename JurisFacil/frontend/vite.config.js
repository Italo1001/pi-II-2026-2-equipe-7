import { fileURLToPath } from 'node:url';
import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

// As chaves do backend permanecem no .env do Compose. O Vite só lê a porta.
export default defineConfig(({ mode }) => {
  const { BACKEND_PORT } = loadEnv(mode, fileURLToPath(new URL('../', import.meta.url)), 'BACKEND_PORT');
  return {
    plugins: [react()],
    server: { proxy: { '/api/': {
      target: 'http://127.0.0.1:' + (BACKEND_PORT || '8080'),
      rewrite: path => path.slice(4),
    } } },
  };
});
