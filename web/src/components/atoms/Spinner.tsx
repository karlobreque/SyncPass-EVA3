import { cn } from '../../lib/utils'

export function Spinner({ className }: { className?: string }) {
  return (
    <div
      role="status"
      aria-label="Cargando"
      className={cn(
        'h-10 w-10 animate-spin rounded-full border-4 border-[var(--border)] border-t-[var(--brand)]',
        className,
      )}
    />
  )
}
