import { render, screen } from '@testing-library/react'
import { Router } from 'wouter'
import { useAuth } from 'react-oidc-context'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { RequireAuth } from './RequireAuth'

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
    ...partial,
  } as unknown as ReturnType<typeof useAuth>
}

function renderGuard() {
  return render(
    <Router>
      <RequireAuth>
        <div>Contenido privado</div>
      </RequireAuth>
    </Router>,
  )
}

describe('RequireAuth', () => {
  beforeEach(() => {
    mockUseAuth.mockReset()
  })

  it('muestra carga mientras Cognito restaura la sesión', () => {
    mockUseAuth.mockReturnValue(authState({ isLoading: true }))
    renderGuard()

    expect(screen.getByText('Cargando...')).toBeInTheDocument()
    expect(screen.queryByText('Contenido privado')).not.toBeInTheDocument()
  })

  it('muestra el error de autenticación', () => {
    mockUseAuth.mockReturnValue(authState({ error: new Error('Sesión inválida') }))
    renderGuard()

    expect(screen.getByText('Error de autenticación')).toBeInTheDocument()
    expect(screen.getByText('Sesión inválida')).toBeInTheDocument()
  })

  it('redirige al login cuando no hay sesión', () => {
    mockUseAuth.mockReturnValue(authState({}))
    renderGuard()

    expect(screen.queryByText('Contenido privado')).not.toBeInTheDocument()
  })

  it('renderiza el contenido con sesión válida', () => {
    mockUseAuth.mockReturnValue(authState({ isAuthenticated: true, user: {} }))
    renderGuard()

    expect(screen.getByText('Contenido privado')).toBeInTheDocument()
  })
})
