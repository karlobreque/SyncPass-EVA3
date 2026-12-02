import { useAuth } from 'react-oidc-context'
import { useRole } from '../hooks/useRole'
import { authConfig } from '../auth/authConfig'
import { AdminPanel } from '../components/panels/AdminPanel'
import { DocentePanel } from '../components/panels/DocentePanel'
import { VoluntarioPanel } from '../components/panels/VoluntarioPanel'
import { BeneficiarioPanel } from '../components/panels/BeneficiarioPanel'

export function Dashboard() {
  const auth = useAuth()
  const role = useRole()

  const logoutUrl = `${authConfig.metadata.end_session_endpoint}?client_id=${authConfig.client_id}&logout_uri=${encodeURIComponent(authConfig.post_logout_redirect_uri!)}`

  const name =
    auth.user?.profile?.given_name ||
    auth.user?.profile?.name ||
    auth.user?.profile?.preferred_username ||
    'Usuario'

  return (
    <div className="app-bg min-h-screen">
      <header className="app-header sticky top-0 z-10">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-2 px-3 py-3 sm:px-4">
          <div className="flex min-w-0 items-center gap-3">
            <div className="brand-mark h-9 w-9 text-sm">S</div>
            <div className="min-w-0">
              <h1 className="text-lg font-bold leading-tight text-[var(--text)]">SyncPass</h1>
              <p className="max-w-[52vw] truncate text-xs text-[var(--muted)] sm:max-w-none">{role} · {name}</p>
            </div>
          </div>
          <div className="flex shrink-0 items-center gap-2">
            <span className="status-chip status-chip-success hidden sm:inline-flex">{role}</span>
            <button
              onClick={() => {
                auth.removeUser().then(() => {
                  window.location.href = logoutUrl
                })
              }}
              className="btn-ghost py-1.5 text-xs"
            >
              Salir
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-3 py-5 sm:px-4 sm:py-6">
        {role === 'Administrador' && <AdminPanel />}
        {role === 'Docente' && <DocentePanel />}
        {role === 'Voluntario' && <VoluntarioPanel />}
        {role === 'Beneficiario' && <BeneficiarioPanel />}
        {role === 'Desconocido' && (
          <div className="mt-10 text-center text-[var(--muted)]">
            No se reconoció tu rol. Contacta al administrador.
          </div>
        )}
      </main>
    </div>
  )
}
