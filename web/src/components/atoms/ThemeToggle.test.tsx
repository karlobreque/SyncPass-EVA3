import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { ThemeToggle } from './ThemeToggle'

describe('ThemeToggle', () => {
  it('anuncia el cambio a oscuro y dispara el evento', async () => {
    const onToggle = vi.fn()
    render(<ThemeToggle theme="light" onToggle={onToggle} />)

    const button = screen.getByRole('button', { name: 'Cambiar a tema oscuro' })
    await userEvent.click(button)

    expect(onToggle).toHaveBeenCalledOnce()
    expect(button).toHaveTextContent('Oscuro')
  })

  it('anuncia el cambio a claro cuando el tema es oscuro', () => {
    render(<ThemeToggle theme="dark" onToggle={vi.fn()} />)

    expect(screen.getByRole('button', { name: 'Cambiar a tema claro' })).toHaveTextContent('Claro')
  })
})
