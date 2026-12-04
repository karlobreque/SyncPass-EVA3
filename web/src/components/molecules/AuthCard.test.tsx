import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { AuthCard } from './AuthCard'

describe('AuthCard', () => {
  it('muestra el acceso institucional y delega el login', async () => {
    const onSignIn = vi.fn()
    render(<AuthCard onSignIn={onSignIn} />)

    expect(screen.getByText('Acceso institucional')).toBeInTheDocument()
    expect(screen.getByText('Bienvenido de vuelta')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Iniciar sesión' }))

    expect(onSignIn).toHaveBeenCalledOnce()
  })
})
