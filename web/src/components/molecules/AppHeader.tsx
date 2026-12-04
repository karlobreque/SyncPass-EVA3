import { Badge } from '../ui/badge'
import { Button } from '../ui/button'

export function AppHeader({
  role,
  name,
  onLogout,
}: {
  role: string
  name: string
  onLogout: () => void
}) {
  return (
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
          <Badge tone="success" className="hidden sm:inline-flex">{role}</Badge>
          <Button variant="ghost" size="sm" onClick={onLogout}>
            Salir
          </Button>
        </div>
      </div>
    </header>
  )
}
