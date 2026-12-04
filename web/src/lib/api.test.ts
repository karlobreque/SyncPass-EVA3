import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFetch, getApiUrl } from './api'

const fetchMock = vi.fn()

vi.stubGlobal('fetch', fetchMock)

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('apiFetch', () => {
  afterEach(() => {
    fetchMock.mockReset()
  })

  it('construye la URL, agrega el Bearer y desenvuelve el envelope data', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ data: [{ id_rol: 1 }] }))

    const result = await apiFetch<{ id_rol: number }[]>('/supabase/roles', 'token-demo')

    expect(result).toEqual([{ id_rol: 1 }])
    expect(fetchMock).toHaveBeenCalledOnce()
    const [url, options] = fetchMock.mock.calls[0]
    expect(String(url)).toBe(`${getApiUrl()}/supabase/roles`)
    expect(options.headers.Authorization).toBe('Bearer token-demo')
    expect(options.headers['Content-Type']).toBe('application/json')
  })

  it('acepta respuestas sin envelope data', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ ok: true }))

    await expect(apiFetch('/salud')).resolves.toEqual({ ok: true })
  })

  it('lanza el mensaje del backend cuando la respuesta no es exitosa', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ message: 'No autorizado' }, 401))

    await expect(apiFetch('/supabase/usuarios')).rejects.toThrow('No autorizado')
  })

  it('usa el statusText si el error no trae JSON', async () => {
    fetchMock.mockResolvedValue(new Response('', { status: 500, statusText: 'Error interno' }))

    await expect(apiFetch('/supabase/eventos')).rejects.toThrow('Error interno')
  })
})
