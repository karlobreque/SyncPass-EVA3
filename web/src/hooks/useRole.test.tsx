import { renderHook } from '@testing-library/react'
import { useAuth } from 'react-oidc-context'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { fakeJwt } from '../test/jwt'
import { useRole } from './useRole'

vi.mock('react-oidc-context', () => ({
  useAuth: vi.fn(),
}))

const mockUseAuth = vi.mocked(useAuth)

function sessionWith(groups?: string[]) {
  return {
    user: groups
      ? {
          access_token: fakeJwt({ 'cognito:groups': groups, token_use: 'access' }),
          id_token: fakeJwt({ email: 'demo@syncpass.cl' }),
        }
      : null,
  } as unknown as ReturnType<typeof useAuth>
}

describe('useRole', () => {
  beforeEach(() => {
    mockUseAuth.mockReset()
  })

  it.each([
    [['Administrador'], 'Administrador'],
    [['Docente'], 'Docente'],
    [['Voluntario'], 'Voluntario'],
    [['Beneficiario'], 'Beneficiario'],
    [['Estudiante'], 'Beneficiario'],
    [['estudiante'], 'Beneficiario'],
  ])('traduce el grupo %s al rol %s', (groups, expected) => {
    mockUseAuth.mockReturnValue(sessionWith(groups))

    const { result } = renderHook(() => useRole())

    expect(result.current).toBe(expected)
  })

  it('usa el claim del id_token si el access_token no trae grupos', () => {
    mockUseAuth.mockReturnValue({
      user: {
        access_token: fakeJwt({ token_use: 'access' }),
        id_token: fakeJwt({ 'cognito:groups': ['Docente'] }),
      },
    } as unknown as ReturnType<typeof useAuth>)

    const { result } = renderHook(() => useRole())

    expect(result.current).toBe('Docente')
  })

  it('devuelve Desconocido sin sesión o sin grupos reconocidos', () => {
    mockUseAuth.mockReturnValue(sessionWith())
    expect(renderHook(() => useRole()).result.current).toBe('Desconocido')

    mockUseAuth.mockReturnValue(sessionWith(['OtroGrupo']))
    expect(renderHook(() => useRole()).result.current).toBe('Desconocido')
  })
})
