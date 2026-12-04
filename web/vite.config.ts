import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'
import { loadEnv } from 'vite'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  // Con prefijo '' carga TODAS las variables: las del archivo .env (local)
  // y las del panel de Vercel (process.env), con o sin prefijo VITE_.
  const env = loadEnv(mode, process.cwd(), '')

  // Toma la primera variable que exista, en orden de prioridad.
  const pick = (...keys: string[]) => keys.map((k) => env[k]).find(Boolean) ?? ''

  return {
    plugins: [react(), tailwindcss()],
    // Solo se inyectan estas dos (son públicas por diseño). Nunca agregues
    // service_role / secret key / jwt secret aquí.
    define: {
      __SUPABASE_URL__: JSON.stringify(
        pick('SUPABASE_URL', 'VITE_SUPABASE_URL', 'NEXT_PUBLIC_SUPABASE_URL'),
      ),
      __SUPABASE_ANON_KEY__: JSON.stringify(
        pick(
          'SUPABASE_ANON_KEY',
          'VITE_SUPABASE_ANON_KEY',
          'SUPABASE_PUBLISHABLE_KEY',
          'NEXT_PUBLIC_SUPABASE_ANON_KEY',
          'NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY',
        ),
      ),
    },
    test: {
      environment: 'jsdom',
      globals: true,
      setupFiles: './src/test/setup.ts',
      css: false,
      coverage: {
        provider: 'v8',
        reporter: ['text', 'html', 'lcov'],
        include: [
          'src/hooks/useRole.ts',
          'src/hooks/useTheme.ts',
          'src/lib/api.ts',
          'src/lib/utils.ts',
          'src/routing/**',
          'src/components/ui/**',
          'src/components/atoms/**',
          'src/components/molecules/**',
          'src/pages/**',
        ],
        exclude: ['src/**/*.test.{ts,tsx}', 'src/test/**'],
        thresholds: {
          lines: 30,
          functions: 30,
          branches: 30,
          statements: 30,
        },
      },
    },
  }
})
