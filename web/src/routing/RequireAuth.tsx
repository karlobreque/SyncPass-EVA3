import type { ReactNode } from 'react'
import { Redirect } from 'wouter'
import { useAuth } from 'react-oidc-context'
import { Spinner } from '../components/atoms/Spinner'

function FullScreenMessage({ children }: { children: ReactNode }) {
  return (
    <div className="app-bg flex min-h-screen items-center justify-center px-4">
      <div className="flex flex-col items-center gap-3 text-center">{children}</div>
    </div>
  )
}

export function RequireAuth({ children }: { children: ReactNode }) {
  const auth = useAuth()

  if (auth.isLoading) {
    return (
      <FullScreenMessage>
        <Spinner />
        <span className="text-sm text-[var(--muted)]">Cargando...</span>
      </FullScreenMessage>
    )
  }

  if (auth.error) {
    return (
      <FullScreenMessage>
        <div className="app-card w-full max-w-md p-8 text-center">
          <div className="mb-2 text-lg font-semibold text-[var(--danger)]">Error de autenticación</div>
          <p className="text-sm text-[var(--muted)]">{auth.error.message}</p>
        </div>
      </FullScreenMessage>
    )
  }

  if (!auth.isAuthenticated) {
    return <Redirect to="/" />
  }

  return <>{children}</>
}
