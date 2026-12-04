import { render, screen } from '@testing-library/react'
import { Router } from 'wouter'
import { useAuth } from 'react-oidc-context'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { useRole, type Role } from '../hooks/useRole'
import { Dashboard } from './Dashboard'

vi.mock('react-oidc-context', () => ({
  useAuth: vi.fn(),
}))

vi.mock('../hooks/useRole', () => ({
  useRole: vi.fn(),
}))

vi.mock('../components/organisms/AdminPanel', () => ({
  AdminPanel: () => <div>Panel administrador</div>,
}))
vi.mock('../components/organisms/DocentePanel', () => ({
  DocentePanel: () => <div>Panel docente</div>,
}))
vi.mock('../components/organisms/VoluntarioPanel', () => ({
  VoluntarioPanel: () => <div>Panel voluntario</div>,
}))
vi.mock('../components/organisms/BeneficiarioPanel', () => ({
  BeneficiarioPanel: () => <div>Panel beneficiario</div>,
}))

const mockUseAuth = vi.mocked(useAuth)
const mockUseRole = vi.mocked(useRole)

function renderDashboard() {
  return render(
    <Router>
      <Dashboard />
    </Router>,
  )
}

describe('Dashboard', () => {
  beforeEach(() => {
    mockUseAuth.mockReset()
    mockUseRole.mockReset()
    mockUseAuth.mockReturnValue({
      user: { profile: { given_name: 'Karla' } },
      removeUser: vi.fn().mockResolvedValue(undefined),
    } as unknown as ReturnType<typeof useAuth>)
  })

  it.each([
    ['Administrador', 'Panel administrador'],
    ['Docente', 'Panel docente'],
    ['Voluntario', 'Panel voluntario'],
    ['Beneficiario', 'Panel beneficiario'],
  ] as [Role, string][])('renderiza el panel de %s', (role, panel) => {
    mockUseRole.mockReturnValue(role)
    renderDashboard()

    expect(screen.getByText(panel)).toBeInTheDocument()
    expect(screen.getByText(/Karla/)).toBeInTheDocument()
  })

  it('avisa cuando el rol no se reconoce', () => {
    mockUseRole.mockReturnValue('Desconocido')
    renderDashboard()

    expect(screen.getByText('No se reconoció tu rol. Contacta al administrador.')).toBeInTheDocument()
  })
})
