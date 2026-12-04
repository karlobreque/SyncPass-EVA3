import type { Responsable } from '../../lib/syncpassApi'

/**
 * Selector multiple de responsables (docentes o voluntarios), igual que el
 * `DocentesMultiSelect` de la app Android: se ven las personas disponibles y
 * se marca las que quedan a cargo.
 */
export function ResponsablesMultiSelect({
  label,
  items,
  selectedIds,
  onChange,
  hint,
}: {
  label: string
  items: Responsable[]
  selectedIds: number[]
  onChange: (ids: number[]) => void
  /** Texto de ayuda; por defecto el de creacion. */
  hint?: string
}) {
  const toggle = (id: number) => {
    onChange(selectedIds.includes(id) ? selectedIds.filter((x) => x !== id) : [...selectedIds, id])
  }

  return (
    <div className="space-y-1">
      <span className="block text-xs font-medium text-[var(--text-soft)]">{label}</span>
      {items.length === 0 ? (
        <p className="text-xs text-[var(--muted)]">No hay personas disponibles.</p>
      ) : (
        <div className="flex flex-wrap gap-2">
          {items.map((item) => {
            const marcado = selectedIds.includes(item.id_usuario)
            return (
              <button
                key={item.id_usuario}
                type="button"
                onClick={() => toggle(item.id_usuario)}
                className={`rounded-full px-3 py-1 text-xs transition-colors ${
                  marcado
                    ? 'bg-[var(--brand)] text-white'
                    : 'border border-[var(--border)] text-[var(--text-soft)]'
                }`}
                title={item.correo}
              >
                {item.nombre || item.correo}
                {marcado ? ' ✓' : ''}
              </button>
            )
          })}
        </div>
      )}
      <p className="text-[11px] text-[var(--muted)]">
        {selectedIds.length === 0
          ? (hint ?? 'Si no marcas a nadie, se asignan los responsables del proyecto.')
          : `${selectedIds.length} seleccionado${selectedIds.length === 1 ? '' : 's'}`}
      </p>
    </div>
  )
}
