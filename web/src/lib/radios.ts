// Radios de validación GPS permitidos, iguales que en la app Android
// (`LocationValidator.RADIOS_VALIDOS`). Si no coinciden, un evento creado con un
// radio fuera de la lista se mostraba con otro valor al editarlo en el móvil.
export const RADIOS_VALIDOS: number[] = [20, 40, 60, 80, 100]

export const RADIO_POR_DEFECTO = 100

/** Ajusta un radio arbitrario al valor permitido más cercano (igual que Android). */
export function normalizarRadio(valor: number | null | undefined): number {
  const v = valor ?? RADIO_POR_DEFECTO
  if (RADIOS_VALIDOS.includes(v)) return v
  return RADIOS_VALIDOS.reduce(
    (mejor, r) => (Math.abs(r - v) < Math.abs(mejor - v) ? r : mejor),
    RADIO_POR_DEFECTO,
  )
}
