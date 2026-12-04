import type { ReactNode } from 'react'
import { AuthCard } from '../molecules/AuthCard'

export function AuthTemplate({ onSignIn }: { onSignIn: () => void; children?: ReactNode }) {
  return (
    <div className="app-bg flex min-h-screen">
      <aside className="login-brand hidden w-[42%] flex-col px-10 py-11 lg:flex">
        <div className="brand-mark h-12 w-12 text-xl">S</div>
        <h1 className="mt-7 text-3xl font-bold tracking-[0.08em]">SYNCPASS</h1>
        <p className="mt-2 max-w-xs text-sm leading-relaxed text-white/70">
          Acreditación digital para proyectos de vinculación comunitaria.
        </p>
        <ul className="mt-8 space-y-3">
          <li className="login-feature"><span>✓</span>Registro con QR en menos de 10 segundos</li>
          <li className="login-feature"><span>✓</span>Validación GPS contra el recinto del evento</li>
          <li className="login-feature"><span>✓</span>Operación offline y sincronización explícita</li>
          <li className="login-feature"><span>✓</span>Métricas de impacto consolidadas</li>
        </ul>
        <p className="mt-auto pt-10 text-[11px] text-white/35">Datos ficticios · EVA3 · v1.9.0</p>
      </aside>

      <main className="flex flex-1 items-center justify-center px-4 py-8 sm:py-10">
        <div className="w-full max-w-md">
          <div className="mb-6 flex items-center justify-center gap-3 lg:hidden">
            <div className="brand-mark h-11 w-11 text-lg">S</div>
            <div>
              <p className="text-lg font-bold leading-tight">SyncPass</p>
              <p className="text-[10px] uppercase tracking-[0.16em] text-[var(--muted)]">Gestión comunitaria</p>
            </div>
          </div>

          <AuthCard onSignIn={onSignIn} />

          <div className="mt-6 text-center text-[11px] leading-relaxed text-[var(--muted)]">
            <p>Realizado por Jeferson Aquino y Karl Obreque</p>
            <p>© Todos los derechos reservados · Duoc UC</p>
          </div>
        </div>
      </main>
    </div>
  )
}
