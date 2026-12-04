import { useAuth } from 'react-oidc-context'
import { Redirect } from 'wouter'
import { Spinner } from '../components/atoms/Spinner'
import { AuthTemplate } from '../components/templates/AuthTemplate'

export function Home() {
  const auth = useAuth()

  if (auth.isLoading) {
    return (
      <div className="app-bg flex min-h-screen items-center justify-center">
        <div className="flex flex-col items-center gap-3">
          <Spinner />
          <span className="text-sm text-[var(--muted)]">Cargando...</span>
        </div>
      </div>
    )
  }

  if (auth.error) {
    return (
      <div className="app-bg flex min-h-screen items-center justify-center px-4">
        <div className="app-card w-full max-w-md p-8 text-center">
          <div className="mb-2 text-lg font-semibold text-[var(--danger)]">Error de autenticación</div>
          <p className="text-sm text-[var(--muted)]">{auth.error.message}</p>
        </div>
      </div>
    )
  }

  if (auth.isAuthenticated) {
    return <Redirect to="/dashboard" />
  }

  return <AuthTemplate onSignIn={() => auth.signinRedirect()} />
}
