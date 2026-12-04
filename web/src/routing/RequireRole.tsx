import type { ReactNode } from 'react'
import { Redirect } from 'wouter'
import { useRole, type Role } from '../hooks/useRole'
import { RequireAuth } from './RequireAuth'

export function RequireRole({ role, children }: { role: Role; children: ReactNode }) {
  const current = useRole()

  return (
    <RequireAuth>
      {current === role ? children : <Redirect to="/dashboard" />}
    </RequireAuth>
  )
}
