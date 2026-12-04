import { render, screen } from '@testing-library/react'
import { Router } from 'wouter'
import { useAuth } from 'react-oidc-context'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { useRole, type Role } from '../hooks/useRole'
import { RequireRole } from './RequireRole'

vi.mock('react-oidc-context', () => ({
  useAuth: vi.fn(),
}))

vi.mock('../hooks/useRole', () => ({
  useRole: vi.fn(),
}))

const mockUseAuth = vi.mocked(useAuth)
const mockUseRole = vi.mocked(useRole)

function renderGuard(required: Role) {
  return render(
    <Router>
      <RequireRole role={required}>
        <div>Panel permitido</div>
      </RequireRole>
    </Router>,
  )
}

describe('RequireRole', () => {
  beforeEach(() => {
    mockUseAuth.mockReset()
    mockUseRole.mockReset()
    mockUseAuth.mockReturnValue({
      isLoading: false,
      isAuthenticated: true,
      error: null,
      user: {},
    } as unknown as ReturnType<typeof useAuth>)
  })

  it('muestra el panel cuando el rol coincide', () => {
    mockUseRole.mockReturnValue('Docente')
    renderGuard('Docente')

    expect(screen.getByText('Panel permitido')).toBeInTheDocument()
  })

  it('no muestra el panel cuando el rol no coincide', () => {
    mockUseRole.mockReturnValue('Voluntario')
    renderGuard('Docente')

    expect(screen.queryByText('Panel permitido')).not.toBeInTheDocument()
  })
})
