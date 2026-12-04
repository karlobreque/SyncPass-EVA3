import type { Theme } from '../../hooks/useTheme'

export function ThemeToggle({
  theme,
  onToggle,
}: {
  theme: Theme
  onToggle: () => void
}) {
  const oscuro = theme === 'dark'
  return (
    <button
      type="button"
      onClick={onToggle}
      aria-label={oscuro ? 'Cambiar a tema claro' : 'Cambiar a tema oscuro'}
      className="btn-ghost fixed bottom-4 right-4 z-50 bg-[var(--surface)] shadow-lg"
      style={{ boxShadow: 'var(--shadow-card)' }}
    >
      <span aria-hidden="true">{oscuro ? '☀' : '☾'}</span>
      {oscuro ? 'Claro' : 'Oscuro'}
    </button>
  )
}
