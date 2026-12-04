import type { ReactNode } from 'react'
import { AppHeader } from '../molecules/AppHeader'

export function DashboardTemplate({
  role,
  name,
  onLogout,
  children,
}: {
  role: string
  name: string
  onLogout: () => void
  children: ReactNode
}) {
  return (
    <div className="app-bg min-h-screen">
      <AppHeader role={role} name={name} onLogout={onLogout} />
      <main className="mx-auto max-w-6xl px-3 py-5 sm:px-4 sm:py-6">{children}</main>
    </div>
  )
}
