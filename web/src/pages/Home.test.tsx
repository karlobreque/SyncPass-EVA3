import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Router } from 'wouter'
import { useAuth } from 'react-oidc-context'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { Home } from './Home'

vi.mock('react-oidc-context', () => ({
  useAuth: vi.fn(),
}))

const mockUseAuth = vi.mocked(useAuth)

function authState(partial: Record<string, unknown>) {
  return {
    isLoading: false,
    isAuthenticated: false,
    error: null,
    user: null,
    signinRedirect: vi.fn(),
    ...partial,
  } as unknown as ReturnType<typeof useAuth>
}

describe('Home', () => {
  beforeEach(() => {
    mockUseAuth.mockReset()
  })

  it('muestra el login y dispara signinRedirect', async () => {
    const signinRedirect = vi.fn()
    mockUseAuth.mockReturnValue(authState({ signinRedirect }))

    render(
      <Router>
        <Home />
      </Router>,
    )

    await userEvent.click(screen.getByRole('button', { name: 'Iniciar sesión' }))

    expect(signinRedirect).toHaveBeenCalledOnce()
  })

  it('muestra el estado de carga', () => {
    mockUseAuth.mockReturnValue(authState({ isLoading: true }))

    render(
      <Router>
        <Home />
      </Router>,
    )

    expect(screen.getByText('Cargando...')).toBeInTheDocument()
  })

  it('muestra el error de autenticación', () => {
    mockUseAuth.mockReturnValue(authState({ error: new Error('Cognito no responde') }))

    render(
      <Router>
        <Home />
      </Router>,
    )

    expect(screen.getByText('Cognito no responde')).toBeInTheDocument()
  })
})
