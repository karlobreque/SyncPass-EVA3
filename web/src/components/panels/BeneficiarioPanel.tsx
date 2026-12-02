import { useEffect, useState } from 'react'
import { useAuth } from 'react-oidc-context'
import { useRole } from '../../hooks/useRole'
import { decodeJwt } from '../../utils/jwt'
import { QRCodeSVG } from 'qrcode.react'
import { getOrCreateUsuario, getEventos, getInscripcionesByUsuario, getAsistenciasByEvento, inscribirse, desinscribirse, registrarEncuesta, type Evento, type Inscripcion, type Usuario } from '../../lib/syncpassApi'

function AsistenciaConfirmada() {
  return (
    <div className="flex items-center gap-3 rounded-xl border border-green-200 bg-green-50 px-4 py-3 dark:border-green-900/40 dark:bg-green-900/20">
      <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-green-500 text-white font-bold">✓</div>
      <div>
        <p className="text-sm font-semibold text-green-700 dark:text-green-400">Asistencia confirmada</p>
        <p className="text-xs text-green-600 dark:text-green-500">Tu asistencia fue registrada. ¡Gracias por participar!</p>
      </div>
    </div>
  )
}

export function BeneficiarioPanel() {
  const auth = useAuth()
  const role = useRole()
  const [tab, setTab] = useState<'info' | 'eventos' | 'qr'>('info')
  const [usuario, setUsuario] = useState<Usuario | null>(null)
  const [eventos, setEventos] = useState<Evento[]>([])
  const [inscripciones, setInscripciones] = useState<Inscripcion[]>([])
  const [asistidos, setAsistidos] = useState<number[]>([])
  const [loading, setLoading] = useState(true)
  const [qrEvento, setQrEvento] = useState<number | null>(null)
  const [encuestaEvento, setEncuestaEvento] = useState<number | null>(null)
  const [calificacion, setCalificacion] = useState(4)
  const [comentarios, setComentarios] = useState('')
  const [error, setError] = useState<string | null>(null)

  const idClaims = decodeJwt(auth.user?.id_token)
  const accessClaims = decodeJwt(auth.user?.access_token)
  const name = idClaims?.['given_name'] || idClaims?.['name'] || idClaims?.['preferred_username'] || '-'
  const email = idClaims?.['email'] || accessClaims?.['email'] || auth.user?.profile?.email || ''
  const token = auth.user?.access_token

  useEffect(() => {
    let mounted = true
    async function load() {
      setLoading(true)
      setError(null)
      try {
        const u = await getOrCreateUsuario(token!, email, name, role)
        const evs = await getEventos(token!)
        const ins = u ? await getInscripcionesByUsuario(token!, u.id_usuario) : []
        const idsEvento = [...new Set(ins.map((i) => i.id_evento))]
        const asistencias = (await Promise.all(idsEvento.map((id) => getAsistenciasByEvento(token!, id).catch(() => []))))
          .flat()
        const validados = asistencias
          .filter((a) => a.estado_validacion === 'VALIDADA')
          .map((a) => a.id_inscripcion)
        if (mounted) {
          setUsuario(u)
          setEventos(evs)
          setInscripciones(ins)
          setAsistidos(validados)
        }
      } catch (e) {
        if (mounted) setError((e as Error).message)
      } finally {
        if (mounted) setLoading(false)
      }
    }
    if (email) load()
    return () => { mounted = false }
  }, [email, name, role])

  const estaInscrito = (idEvento: number) => inscripciones.some((i) => i.id_evento === idEvento && i.estado !== 'CANCELADO')

  const handleInscribir = async (idEvento: number) => {
    if (!usuario) return
    const ins = await inscribirse(token!, usuario.id_usuario, idEvento)
    if (ins) {
      setInscripciones((prev) => {
        const exists = prev.some((i) => i.id_evento === idEvento)
        if (exists) {
          return prev.map((i) => (i.id_evento === idEvento ? { ...i, estado: 'INSCRITO', id_inscripcion: ins.id_inscripcion } : i))
        }
        return [...prev, ins]
      })
      setQrEvento(idEvento)
      setTab('qr')
    }
  }

  const tieneAsistencia = (idEvento: number) =>
    inscripciones.some((i) => i.id_evento === idEvento && asistidos.includes(i.id_inscripcion))

  const yaRespondioEncuesta = (idEvento: number) => {
    const ins = inscripciones.find((i) => i.id_evento === idEvento)
    return !!ins?.encuesta
  }

  const handleDesinscribir = async (idEvento: number) => {
    if (!usuario) return
    const ok = await desinscribirse(token!, usuario.id_usuario, idEvento)
    if (ok) {
      setInscripciones((prev) =>
        prev.map((i) => (i.id_evento === idEvento ? { ...i, estado: 'CANCELADO' } : i)),
      )
    }
  }

  const handleEnviarEncuesta = async (idEvento: number) => {
    const ins = inscripciones.find((i) => i.id_evento === idEvento)
    if (!ins) return
    const ok = await registrarEncuesta(token!, ins.id_inscripcion, calificacion, 'MUY_UTIL', comentarios)
    if (ok) {
      setInscripciones((prev) =>
        prev.map((i) =>
          i.id_evento === idEvento
            ? { ...i, encuesta: { calificacion, utilidad: 'MUY_UTIL', comentarios: comentarios || null } }
            : i,
        ),
      )
      setEncuestaEvento(null)
      setComentarios('')
      setCalificacion(4)
    }
  }
  const TABS = [
    { id: 'info' as const, label: 'Mi información' },
    { id: 'eventos' as const, label: 'Eventos' },
    { id: 'qr' as const, label: 'Mi pase QR' },
  ]

  return (
    <div className="w-full max-w-4xl mx-auto mt-6">
      <div className="app-card overflow-hidden">
        <div className="px-4 py-4 sm:px-6 sm:py-5 border-b border-[var(--border)]">
          <h2 className="text-xl font-semibold text-[var(--text)]">Panel Beneficiario</h2>
          <p className="text-xs text-[var(--muted)] mt-1">Tu información y eventos disponibles.</p>
        </div>

        <div className="pill-tabs mb-4">
          {TABS.map((t) => (
            <button
              key={t.id}
              onClick={() => setTab(t.id)}
              className={`px-4 py-3 text-sm font-medium transition-colors ${
                tab === t.id
                  ? 'pill-tab pill-tab-active'
                  : 'pill-tab'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>

        <div className="px-4 py-4 sm:px-6 sm:py-5">
          {loading && <p className="text-[var(--muted)] text-sm">Cargando...</p>}
          {error && <p className="text-[var(--danger)] text-sm">Error al cargar datos: {error}</p>}

          {!loading && tab === 'info' && (
            <div className="space-y-2 text-sm text-[var(--text-soft)]">
              <div><span className="text-[var(--muted)]">Nombre:</span> {name}</div>
              <div><span className="text-[var(--muted)]">Correo:</span> {usuario?.correo ?? email}</div>
              <div><span className="text-[var(--muted)]">Estado:</span> {usuario?.estado ?? '-'}</div>
            </div>
          )}

          {!loading && tab === 'eventos' && (
            <div className="space-y-3">
              {eventos.length === 0 && <p className="text-[var(--muted)] text-sm">No hay eventos disponibles.</p>}
              {(encuestaEvento ? eventos.filter((e) => e.id_evento === encuestaEvento) : eventos).map((e) => (
                <div key={e.id_evento} className="app-card-flat p-4">
                  <div>
                    <div>
                      <div className="font-medium text-[var(--text)]">{e.nombre}</div>
                      <div className="text-sm text-[var(--muted)]">
                        {new Date(e.fecha_inicio).toLocaleString('es-CL', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })} · {e.recinto ?? 'Sin sala'}
                      </div>
                      <div className={`text-xs mt-1 ${estaInscrito(e.id_evento) ? 'text-green-600' : 'text-amber-600'}`}>
                        {estaInscrito(e.id_evento) ? 'Inscrito' : 'No inscrito'}
                      </div>
                    </div>
                    <div className="flex gap-2 flex-wrap">
                      {!estaInscrito(e.id_evento) && (
                        <button
                          onClick={() => handleInscribir(e.id_evento)}
                          className="btn-primary text-sm"
                        >
                          Inscribirme
                        </button>
                      )}
                      {estaInscrito(e.id_evento) && !tieneAsistencia(e.id_evento) && (
                        <>
                          <button
                            onClick={() => handleDesinscribir(e.id_evento)}
                            className="btn-danger text-sm"
                          >
                            Desuscribirme
                          </button>
                          <button
                            onClick={() => { setQrEvento(e.id_evento); setTab('qr') }}
                            className="btn-secondary text-sm"
                          >
                            Mostrar QR
                          </button>
                        </>
                      )}
                      {estaInscrito(e.id_evento) && tieneAsistencia(e.id_evento) && (
                        <div className="w-full mt-2 space-y-2">
                          <AsistenciaConfirmada />
                          {yaRespondioEncuesta(e.id_evento) ? (
                            <p className="text-sm text-green-600">Encuesta enviada: {inscripciones.find((i) => i.id_evento === e.id_evento)?.encuesta?.calificacion}/4 ⭐</p>
                          ) : (
                            <>
                              <button
                                onClick={() => setEncuestaEvento(encuestaEvento === e.id_evento ? null : e.id_evento)}
                                className={`btn-primary text-sm ${encuestaEvento === e.id_evento ? 'btn-danger' : ''}`}
                              >
                                {encuestaEvento === e.id_evento ? 'Cerrar encuesta' : 'Encuesta'}
                              </button>
                              {encuestaEvento === e.id_evento && (
                                <div className="app-card-flat p-3 space-y-3 mt-2">
                                  <div>
                                    <label className="text-sm text-[var(--muted)]">Satisfacción (1 = pésimo, 4 = excelente)</label>
                                    <div className="flex flex-wrap gap-2 mt-1">
                                      {[1, 2, 3, 4].map((n) => (
                                        <button
                                          key={n}
                                          onClick={() => setCalificacion(n)}
                                          className={`w-10 h-10 rounded-lg text-sm font-medium ${calificacion === n ? 'bg-[var(--brand)] text-white' : 'bg-[var(--surface-alt)] text-[var(--text-soft)] border border-[var(--border)]'}`}
                                        >
                                          {n}
                                        </button>
                                      ))}
                                    </div>
                                  </div>
                                  <textarea
                                    value={comentarios}
                                    onChange={(ev) => setComentarios(ev.target.value)}
                                    placeholder="Comentarios (opcional)"
                                    className="app-input text-sm"
                                  />
                                  <button
                                    onClick={() => handleEnviarEncuesta(e.id_evento)}
                                    className="btn-primary text-sm"
                                  >
                                    Enviar encuesta
                                  </button>
                                </div>
                              )}
                            </>
                          )}
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {!loading && tab === 'qr' && (
            <div className="space-y-4">
              {(() => {
                const inscritos = inscripciones.filter((i) => i.estado !== 'CANCELADO')
                if (inscritos.length === 0) {
                  return <p className="text-[var(--muted)] text-sm">No tienes inscripciones activas. Inscríbete en un evento.</p>
                }
                const mostrar = qrEvento ? inscritos.filter((i) => i.id_evento === qrEvento) : inscritos
                const lista = mostrar.length ? mostrar : inscritos
                return lista.map((ins) => {
                  const ev = eventos.find((e) => e.id_evento === ins.id_evento)
                  return (
                    <div key={ins.id_inscripcion} className="app-card-flat p-6 text-center">
                      <p className="text-[var(--text)] font-medium mb-1">{ev?.nombre ?? `Evento #${ins.id_evento}`}</p>
                      <p className="text-xs text-[var(--muted)] mb-4">{ev ? new Date(ev.fecha_inicio).toLocaleString('es-CL', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' }) : ''} · {ev?.recinto ?? ''}</p>
                      {tieneAsistencia(ins.id_evento) ? (
                        <AsistenciaConfirmada />
                      ) : (
                        <>
                          {usuario ? (
                            <div className="mx-auto inline-block p-3 bg-white rounded-lg">
                              <QRCodeSVG value={`syncpass:asistencia:${usuario.id_usuario}:${ins.id_evento}`} size={160} level="M" />
                            </div>
                          ) : (
                            <p className="text-[var(--muted)] text-sm">Cargando usuario...</p>
                          )}
                          <p className="text-xs text-zinc-400 mt-3">Muestra este código al ingresar al evento.</p>
                        </>
                      )}
                    </div>
                  )
                })
              })()}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
