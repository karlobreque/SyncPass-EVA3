import { render, screen } from '@testing-library/react'
import { useAuth } from 'react-oidc-context'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import { useRole } from './hooks/useRole'

vi.mock('react-oidc-context', () => ({
  useAuth: vi.fn(),
}))

vi.mock('./hooks/useRole', () => ({
  useRole: vi.fn(),
}))

vi.mock('./components/organisms/AdminPanel', () => ({
  AdminPanel: () => <div>Panel administrador</div>,
}))
vi.mock('./components/organisms/DocentePanel', () => ({
  DocentePanel: () => <div>Panel docente</div>,
}))
vi.mock('./components/organisms/VoluntarioPanel', () => ({
  VoluntarioPanel: () => <div>Panel voluntario</div>,
}))
vi.mock('./components/organisms/BeneficiarioPanel', () => ({
  BeneficiarioPanel: () => <div>Panel beneficiario</div>,
}))

const mockUseAuth = vi.mocked(useAuth)
const mockUseRole = vi.mocked(useRole)

function authState(partial: Record<string, unknown>) {
  return {
    isLoading: false,
    isAuthenticated: true,
    error: null,
    user: { profile: { name: 'Demo' } },
    removeUser: vi.fn().mockResolvedValue(undefined),
    signinRedirect: vi.fn(),
    ...partial,
  } as unknown as ReturnType<typeof useAuth>
}

describe('App routing', () => {
  beforeEach(() => {
    window.history.pushState({}, '', '/')
    mockUseAuth.mockReset()
    mockUseRole.mockReset()
    mockUseAuth.mockReturnValue(authState({}))
  })

  it('protege /admin y muestra el panel cuando el rol coincide', () => {
    window.history.pushState({}, '', '/admin')
    mockUseRole.mockReturnValue('Administrador')

    render(<App />)

    expect(screen.getByText('Panel administrador')).toBeInTheDocument()
  })

  it('redirige a /dashboard cuando el rol no coincide', () => {
    window.history.pushState({}, '', '/admin')
    mockUseRole.mockReturnValue('Docente')

    render(<App />)

    expect(screen.getByText('Panel docente')).toBeInTheDocument()
    expect(screen.queryByText('Panel administrador')).not.toBeInTheDocument()
  })

  it('manda al login cuando no hay sesión', () => {
    window.history.pushState({}, '', '/admin')
    mockUseAuth.mockReturnValue(authState({ isAuthenticated: false, user: null }))
    mockUseRole.mockReturnValue('Desconocido')

    render(<App />)

    expect(screen.getByRole('button', { name: 'Iniciar sesión' })).toBeInTheDocument()
  })
})
