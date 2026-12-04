import { useAuth } from 'react-oidc-context'
import { useRole } from '../hooks/useRole'
import { authConfig } from '../auth/authConfig'
import { AdminPanel } from '../components/organisms/AdminPanel'
import { DocentePanel } from '../components/organisms/DocentePanel'
import { VoluntarioPanel } from '../components/organisms/VoluntarioPanel'
import { BeneficiarioPanel } from '../components/organisms/BeneficiarioPanel'
import { DashboardTemplate } from '../components/templates/DashboardTemplate'

export function Dashboard() {
  const auth = useAuth()
  const role = useRole()

  const logoutUrl = `${authConfig.metadata.end_session_endpoint}?client_id=${authConfig.client_id}&logout_uri=${encodeURIComponent(authConfig.post_logout_redirect_uri!)}`

  const name =
    auth.user?.profile?.given_name ||
    auth.user?.profile?.name ||
    auth.user?.profile?.preferred_username ||
    'Usuario'

  function logout() {
    auth.removeUser().then(() => {
      window.location.href = logoutUrl
    })
  }

  return (
    <DashboardTemplate role={role} name={name} onLogout={logout}>
      {role === 'Administrador' && <AdminPanel />}
      {role === 'Docente' && <DocentePanel />}
      {role === 'Voluntario' && <VoluntarioPanel />}
      {role === 'Beneficiario' && <BeneficiarioPanel />}
      {role === 'Desconocido' && (
        <div className="mt-10 text-center text-[var(--muted)]">
          No se reconoció tu rol. Contacta al administrador.
        </div>
      )}
    </DashboardTemplate>
  )
}
