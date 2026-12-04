import { useEffect, useState } from 'react'
import { useAuth } from 'react-oidc-context'
import { useRole } from '../../hooks/useRole'
import { decodeJwt } from '../../utils/jwt'
import { QRCodeSVG } from 'qrcode.react'
import {
  getOrCreateUsuario, getProyectosByCoordinador, createProyecto, updateProyecto, deleteProyecto,
  getEventosByProyecto, createEvento, updateEvento, deleteEvento, getMetricasEvento,
  getDocentes, getVoluntarios,
  type Proyecto, type Evento, type MetricasEvento, type Usuario, type Responsable,
} from '../../lib/syncpassApi'
import { REGIONES, comunasDe } from '../../lib/ubicacionesChile'
import { RADIOS_VALIDOS, RADIO_POR_DEFECTO, normalizarRadio } from '../../lib/radios'
import { ResponsablesMultiSelect } from '../molecules/ResponsablesMultiSelect'

type Tab = 'proyectos' | 'eventos' | 'informes'

const TABS: { id: Tab; label: string }[] = [
  { id: 'proyectos', label: 'Proyectos' },
  { id: 'eventos', label: 'Eventos' },
  { id: 'informes', label: 'Informes' },
]

export function DocentePanel() {
  const auth = useAuth()
  const role = useRole()
  const idClaims = decodeJwt(auth.user?.id_token)
  const accessClaims = decodeJwt(auth.user?.access_token)
  const name = idClaims?.['given_name'] || idClaims?.['name'] || idClaims?.['preferred_username'] || 'Docente'
  const email = idClaims?.['email'] || accessClaims?.['email'] || auth.user?.profile?.email || ''
  const token = auth.user?.access_token

  const [tab, setTab] = useState<Tab>('proyectos')
  const [usuario, setUsuario] = useState<Usuario | null>(null)
  const [proyectos, setProyectos] = useState<Proyecto[]>([])
  const [selectedProyecto, setSelectedProyecto] = useState<number | null>(null)
  const [eventos, setEventos] = useState<Evento[]>([])
  const [metricas, setMetricas] = useState<Record<number, MetricasEvento>>({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  /** Aviso de una accion (por ejemplo, un borrado que no se pudo hacer). */
  const [aviso, setAviso] = useState<string | null>(null)

  // form proyecto
  const [titulo, setTitulo] = useState('')
  const [descripcion, setDescripcion] = useState('')
  const [fechaInicio, setFechaInicio] = useState('')
  const [fechaTermino, setFechaTermino] = useState('')
  const [pDocentesIds, setPDocentesIds] = useState<number[]>([])
  const [pVoluntariosIds, setPVoluntariosIds] = useState<number[]>([])
  const [showCreateProyecto, setShowCreateProyecto] = useState(false)

  // edición proyecto
  const [editingProyecto, setEditingProyecto] = useState<number | null>(null)
  const [editPTitulo, setEditPTitulo] = useState('')
  const [editPDesc, setEditPDesc] = useState('')
  const [editPInicio, setEditPInicio] = useState('')
  const [editPTermino, setEditPTermino] = useState('')
  const [editPEstado, setEditPEstado] = useState('PLANIFICADO')

  // form evento
  const [evNombre, setEvNombre] = useState('')
  const [evDescripcion, setEvDescripcion] = useState('')
  const [evInicio, setEvInicio] = useState('')
  const [evTermino, setEvTermino] = useState('')
  const [evCupos, setEvCupos] = useState(25)
  const [evRecinto, setEvRecinto] = useState('')
  const [evDireccion, setEvDireccion] = useState('')
  const [evRegion, setEvRegion] = useState<string | null>(null)
  const [evComuna, setEvComuna] = useState<string | null>(null)
  const [evRadio, setEvRadio] = useState(RADIO_POR_DEFECTO)
  const [evDocentesIds, setEvDocentesIds] = useState<number[]>([])
  const [evVoluntariosIds, setEvVoluntariosIds] = useState<number[]>([])
  const [showCreateEvento, setShowCreateEvento] = useState(false)

  /** Docentes y voluntarios disponibles para asignar (igual que en el móvil). */
  const [docentes, setDocentes] = useState<Responsable[]>([])
  const [voluntarios, setVoluntarios] = useState<Responsable[]>([])

  // edición evento
  const [editingEvento, setEditingEvento] = useState<number | null>(null)
  const [editENombre, setEditENombre] = useState('')
  const [editEDesc, setEditEDesc] = useState('')
  const [editEInicio, setEditEInicio] = useState('')
  const [editETermino, setEditETermino] = useState('')
  const [editECupos, setEditECupos] = useState(25)
  const [editERecinto, setEditERecinto] = useState('')
  const [editEDireccion, setEditEDireccion] = useState('')
  const [editERegion, setEditERegion] = useState<string | null>(null)
  const [editEComuna, setEditEComuna] = useState<string | null>(null)
  const [editERadio, setEditERadio] = useState(RADIO_POR_DEFECTO)
  const [editEEstado, setEditEEstado] = useState('PROGRAMADO')
  // Responsables al editar (igual que en Android: se pueden cambiar).
  const [editPDocentesIds, setEditPDocentesIds] = useState<number[]>([])
  const [editPVoluntariosIds, setEditPVoluntariosIds] = useState<number[]>([])
  const [editEDocentesIds, setEditEDocentesIds] = useState<number[]>([])
  const [editEVoluntariosIds, setEditEVoluntariosIds] = useState<number[]>([])

  const [qrEvento, setQrEvento] = useState<number | null>(null)

  useEffect(() => {
    let mounted = true
    async function load() {
      setLoading(true)
      setError(null)
      if (!token) { setLoading(false); return }
      try {
        // Docentes y voluntarios disponibles: el backend solo los expone a
        // usuarios autenticados, no hace falta ser administrador.
        const [ds, vs] = await Promise.all([
          getDocentes(token).catch(() => [] as Responsable[]),
          getVoluntarios(token).catch(() => [] as Responsable[]),
        ])
        if (mounted) {
          setDocentes(ds)
          setVoluntarios(vs)
        }
      } catch (e) {
        if (mounted) setError((e as Error).message)
      }
    }
    if (token) load()
    return () => { mounted = false }
  }, [token])

  useEffect(() => {
    let mounted = true
    async function load() {
      setLoading(true)
      setError(null)
      if (!token) { setLoading(false); return }
      try {
        const u = await getOrCreateUsuario(token, email, name, role)
        if (mounted) setUsuario(u)
        if (u) {
          const ps = await getProyectosByCoordinador(token, u.id_usuario)
          if (mounted) {
            setProyectos(ps)
            if (ps.length) setSelectedProyecto(ps[0].id_proyecto)
          }
        }
      } catch (e) {
        if (mounted) setError((e as Error).message)
      } finally {
        if (mounted) setLoading(false)
      }
    }
    if (email && token) load()
    return () => { mounted = false }
  }, [email, name, role, token])

  useEffect(() => {
    if (!selectedProyecto || !token) return
    let mounted = true
    async function load() {
      const evs = await getEventosByProyecto(token!, selectedProyecto!)
      if (mounted) setEventos(evs)
      const m: Record<number, MetricasEvento> = {}
      await Promise.all(evs.map(async (e) => {
        m[e.id_evento] = await getMetricasEvento(token!, e.id_evento)
      }))
      if (mounted) setMetricas(m)
    }
    load()
    return () => { mounted = false }
  }, [selectedProyecto, token])

  const handleCreateProyecto = async () => {
    if (!usuario || !token || !titulo || !fechaInicio || !fechaTermino) return
    // Si no se elige ningun docente, el creador queda como responsable.
    const docentesSel = pDocentesIds.length > 0 ? pDocentesIds : [usuario.id_usuario]
    let p: Proyecto | null = null
    try {
      p = await createProyecto(token, {
        titulo,
        descripcion: descripcion || null,
        fecha_inicio: fechaInicio,
        fecha_termino: fechaTermino,
        estado: 'PLANIFICADO',
        id_unidad: 1,
        id_area: 1,
        // Responsables: sin esto el proyecto no tiene docentes ni voluntarios
        // y Android no lo muestra en el panel del docente ni del voluntario.
        docentes_ids: docentesSel,
        voluntarios_ids: pVoluntariosIds,
      }, usuario.id_usuario)
    } catch (err) {
      setAviso(`No se pudo crear el proyecto: ${(err as Error).message}`)
      return
    }
    if (p) {
      setAviso(null)
      setProyectos((prev) => [p, ...prev])
      setSelectedProyecto(p.id_proyecto)
      setTitulo(''); setDescripcion(''); setFechaInicio(''); setFechaTermino('')
      setPDocentesIds([]); setPVoluntariosIds([])
      setShowCreateProyecto(false)
    }
  }

  const handleCreateEvento = async () => {
    if (!selectedProyecto || !token || !evNombre || !evInicio || !evTermino) return
    const proyectoActual = proyectos.find((p) => p.id_proyecto === selectedProyecto)
    // Si no se elige a nadie, el evento hereda los responsables del proyecto:
    // asi el voluntario del proyecto ve tambien sus eventos.
    const docentesSel = evDocentesIds.length > 0
      ? evDocentesIds
      : (proyectoActual?.docentes ?? []).map((d) => d.id_usuario)
    const voluntariosSel = evVoluntariosIds.length > 0
      ? evVoluntariosIds
      : (proyectoActual?.voluntarios ?? []).map((v) => v.id_usuario)
    let e: Evento | null = null
    try {
      e = await createEvento(token, {
        id_proyecto: selectedProyecto,
        nombre: evNombre,
        descripcion: evDescripcion || null,
        fecha_inicio: evInicio,
        fecha_termino: evTermino,
        cupos_maximos: evCupos,
        recinto: evRecinto || null,
        direccion: evDireccion || null,
        region: evRegion || null,
        comuna: evComuna || null,
        latitud: null,
        longitud: null,
        radio_validacion_metros: evRadio,
        estado: 'PROGRAMADO',
        // Responsables: sin esto el evento queda sin responsables y el
        // voluntario no lo ve en Android.
        docentes_ids: docentesSel,
        voluntarios_ids: voluntariosSel,
      })
    } catch (err) {
      setAviso(`No se pudo crear el evento: ${(err as Error).message}`)
      return
    }
    if (e) {
      setAviso(null)
      setEventos((prev) => [...prev, e])
      setEvNombre(''); setEvDescripcion(''); setEvInicio(''); setEvTermino(''); setEvRecinto('')
      setEvDireccion(''); setEvRegion(null); setEvComuna(null); setEvRadio(RADIO_POR_DEFECTO)
      setEvDocentesIds([]); setEvVoluntariosIds([])
      setQrEvento(e.id_evento)
      setShowCreateEvento(false)
    }
  }

  const startEditProyecto = (p: Proyecto) => {
    setEditingProyecto(p.id_proyecto)
    setEditPTitulo(p.titulo)
    setEditPDesc(p.descripcion || '')
    setEditPInicio(p.fecha_inicio?.slice(0, 10) || '')
    setEditPTermino(p.fecha_termino?.slice(0, 10) || '')
    setEditPEstado(p.estado)
    setEditPDocentesIds((p.docentes ?? []).map((d) => d.id_usuario))
    setEditPVoluntariosIds((p.voluntarios ?? []).map((v) => v.id_usuario))
  }

  const saveEditProyecto = async (id: number) => {
    let updated: Proyecto | null = null
    try {
      updated = await updateProyecto(token!, id, {
        titulo: editPTitulo,
        descripcion: editPDesc || null,
        fecha_inicio: editPInicio,
        fecha_termino: editPTermino,
        estado: editPEstado,
        docentes_ids: editPDocentesIds,
        voluntarios_ids: editPVoluntariosIds,
      })
    } catch (err) {
      // Antes el fallo solo se veia en la consola del navegador y el formulario
      // se quedaba abierto sin explicacion.
      setAviso(`No se pudo guardar el proyecto: ${(err as Error).message}`)
      return
    }
    if (updated) {
      setAviso(null)
      setProyectos((prev) => prev.map((p) => (p.id_proyecto === id ? updated : p)))
      setEditingProyecto(null)
    }
  }

  const startEditEvento = (e: Evento) => {
    setEditingEvento(e.id_evento)
    setEditENombre(e.nombre)
    setEditEDesc(e.descripcion || '')
    setEditEInicio(e.fecha_inicio?.slice(0, 16) || '')
    setEditETermino(e.fecha_termino?.slice(0, 16) || '')
    setEditECupos(e.cupos_maximos)
    setEditERecinto(e.recinto || '')
    setEditEDireccion(e.direccion || '')
    setEditERegion(e.region ?? null)
    setEditEComuna(e.comuna ?? null)
    setEditERadio(normalizarRadio(e.radio_validacion_metros))
    setEditEEstado(e.estado)
    setEditEDocentesIds(
      (e.responsables ?? [])
        .filter((r) => (r.rol || '').toUpperCase() === 'DOCENTE')
        .map((r) => r.id_usuario),
    )
    setEditEVoluntariosIds(
      (e.responsables ?? [])
        .filter((r) => (r.rol || '').toUpperCase() === 'VOLUNTARIO')
        .map((r) => r.id_usuario),
    )
  }

  const saveEditEvento = async (id: number) => {
    let updated: Evento | null = null
    try {
      updated = await updateEvento(token!, id, {
        nombre: editENombre,
        descripcion: editEDesc || null,
        fecha_inicio: editEInicio,
        fecha_termino: editETermino,
        cupos_maximos: editECupos,
        recinto: editERecinto || null,
        direccion: editEDireccion || null,
        region: editERegion,
        comuna: editEComuna,
        radio_validacion_metros: editERadio,
        estado: editEEstado,
        docentes_ids: editEDocentesIds,
        voluntarios_ids: editEVoluntariosIds,
      })
    } catch (err) {
      setAviso(`No se pudo guardar el evento: ${(err as Error).message}`)
      return
    }
    if (updated) {
      setAviso(null)
      setEventos((prev) => prev.map((e) => (e.id_evento === id ? updated : e)))
      setEditingEvento(null)
    }
  }

  return (
    <div className="w-full max-w-5xl mx-auto mt-6">
      <div className="app-card overflow-hidden">
        <div className="px-4 py-4 sm:px-6 sm:py-5 border-b border-[var(--border)]">
          <h2 className="text-xl font-semibold text-[var(--text)]">Panel Docente</h2>
          <p className="text-xs text-[var(--muted)] mt-1">Proyectos, eventos, métricas e informes.</p>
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
          {aviso && <p className="text-[var(--danger)] text-sm">{aviso}</p>}

          {!loading && tab === 'proyectos' && (
            <div className="space-y-4">
              <div className="flex flex-wrap justify-between items-center gap-2">
                <h3 className="font-semibold text-[var(--text)]">Proyectos</h3>
                <button
                  onClick={() => setShowCreateProyecto((v) => !v)}
                  className="btn-primary text-sm"
                >
                  {showCreateProyecto ? 'Cancelar' : '+ Crear proyecto'}
                </button>
              </div>

              {showCreateProyecto && (
                <div className="app-card-flat p-4 space-y-3">
                  <h4 className="text-sm font-medium text-[var(--text-soft)]">Nuevo proyecto</h4>
                  <input value={titulo} onChange={(e) => setTitulo(e.target.value)} placeholder="Título" className="app-input" />
                  <textarea value={descripcion} onChange={(e) => setDescripcion(e.target.value)} placeholder="Descripción" className="app-input" />
                  <div className="flex flex-wrap gap-2">
                    <input type="date" value={fechaInicio} onChange={(e) => setFechaInicio(e.target.value)} className="app-input flex-1" />
                    <input type="date" value={fechaTermino} onChange={(e) => setFechaTermino(e.target.value)} className="app-input flex-1" />
                  </div>
                  <ResponsablesMultiSelect
                    label="Docentes a cargo"
                    items={docentes}
                    selectedIds={pDocentesIds}
                    onChange={setPDocentesIds}
                  />
                  <ResponsablesMultiSelect
                    label="Voluntarios a cargo"
                    items={voluntarios}
                    selectedIds={pVoluntariosIds}
                    onChange={setPVoluntariosIds}
                  />
                  <button onClick={handleCreateProyecto} className="btn-primary text-sm">
                    Crear proyecto
                  </button>
                </div>
              )}

              <div className="grid gap-3">
                {proyectos.length === 0 && <p className="text-[var(--muted)] text-sm">No tienes proyectos aún. Crea el primero.</p>}
                {proyectos.map((p) => (
                  editingProyecto === p.id_proyecto ? (
                    <div key={p.id_proyecto} className="app-card-flat p-4 space-y-3">
                      <input value={editPTitulo} onChange={(e) => setEditPTitulo(e.target.value)} className="app-input" />
                      <textarea value={editPDesc} onChange={(e) => setEditPDesc(e.target.value)} className="app-input" />
                      <div className="flex flex-wrap gap-2">
                        <input type="date" value={editPInicio} onChange={(e) => setEditPInicio(e.target.value)} className="app-input flex-1" />
                        <input type="date" value={editPTermino} onChange={(e) => setEditPTermino(e.target.value)} className="app-input flex-1" />
                      </div>
                      <select value={editPEstado} onChange={(e) => setEditPEstado(e.target.value)} className="app-input">
                        <option value="PLANIFICADO">PLANIFICADO</option>
                        <option value="EN_CURSO">EN_CURSO</option>
                        <option value="FINALIZADO">FINALIZADO</option>
                        <option value="CANCELADO">CANCELADO</option>
                      </select>
                      <ResponsablesMultiSelect
                        label="Docentes a cargo"
                        items={docentes}
                        selectedIds={editPDocentesIds}
                        onChange={setEditPDocentesIds}
                        hint="Elige al menos un docente a cargo."
                      />
                      <ResponsablesMultiSelect
                        label="Voluntarios a cargo"
                        items={voluntarios}
                        selectedIds={editPVoluntariosIds}
                        onChange={setEditPVoluntariosIds}
                        hint="Opcional."
                      />
                      <div className="flex flex-wrap gap-2">
                        <button
                          onClick={() => saveEditProyecto(p.id_proyecto)}
                          className="btn-primary text-sm"
                          disabled={editPDocentesIds.length === 0}
                        >
                          Guardar
                        </button>
                        <button onClick={() => setEditingProyecto(null)} className="btn-secondary text-sm">Cancelar</button>
                      </div>
                    </div>
                  ) : (
                    <div key={p.id_proyecto} className="app-card-flat p-4">
                      <div className="flex items-start justify-between">
                        <div>
                          <div className="font-medium text-[var(--text)]">{p.titulo}</div>
                          <div className="text-sm text-[var(--muted)] mt-1">{p.descripcion || 'Sin descripción'}</div>
                          <div className="text-xs text-[var(--muted)] mt-2">
                            {new Date(p.fecha_inicio).toLocaleDateString()} → {new Date(p.fecha_termino).toLocaleDateString()} · {p.estado}
                          </div>
                          <div className="text-xs text-[var(--muted)] mt-1">
                            Docentes: {(p.docentes ?? []).map((d) => d.nombre).join(', ') || '—'} · Voluntarios: {(p.voluntarios ?? []).map((v) => v.nombre).join(', ') || '—'}
                          </div>
                        </div>
                        <div className="flex flex-wrap gap-2">
                          <button
                            onClick={() => { setSelectedProyecto(p.id_proyecto); setTab('eventos') }}
                            className="btn-primary text-sm"
                          >
                            Ver eventos
                          </button>
                          <button
                            onClick={() => startEditProyecto(p)}
                            className="btn-primary text-sm"
                          >
                            Editar
                          </button>
                          <button
                            onClick={async () => {
                              if (!confirm('¿Eliminar este proyecto y sus eventos?')) return
                              const ok = await deleteProyecto(token!, p.id_proyecto)
                              if (ok) {
                                setProyectos((prev) => prev.filter((x) => x.id_proyecto !== p.id_proyecto))
                                setAviso(null)
                              } else {
                                // Antes el fallo solo se veía en la consola del
                                // navegador: ahora se avisa en pantalla.
                                setAviso('No se pudo eliminar el proyecto. Intenta de nuevo.')
                              }
                            }}
                            className="btn-danger text-sm"
                          >
                            Eliminar
                          </button>
                        </div>
                      </div>
                    </div>
                  )
                ))}
              </div>
            </div>
          )}

          {!loading && tab === 'eventos' && (
            <div className="space-y-4">
              <div className="flex flex-wrap justify-between items-center gap-2">
                <h3 className="font-semibold text-[var(--text)]">Eventos del proyecto</h3>
                <button
                  onClick={() => setShowCreateEvento((v) => !v)}
                  className="btn-primary text-sm"
                >
                  {showCreateEvento ? 'Cancelar' : '+ Crear evento'}
                </button>
              </div>

              {showCreateEvento && (
                <div className="app-card-flat p-4 space-y-3">
                  <h4 className="text-sm font-medium text-[var(--text-soft)]">Crear evento con QR</h4>
                  <input value={evNombre} onChange={(e) => setEvNombre(e.target.value)} placeholder="Nombre del evento" className="app-input" />
                  <textarea value={evDescripcion} onChange={(e) => setEvDescripcion(e.target.value)} placeholder="Descripción" className="app-input" />
                  <div className="flex flex-wrap gap-2">
                    <input type="datetime-local" value={evInicio} onChange={(e) => setEvInicio(e.target.value)} className="app-input flex-1" />
                    <input type="datetime-local" value={evTermino} onChange={(e) => setEvTermino(e.target.value)} className="app-input flex-1" />
                  </div>
                  <div className="flex flex-wrap gap-2">
                    <input type="number" value={evCupos} onChange={(e) => setEvCupos(Number(e.target.value))} placeholder="Cupos" className="app-input w-24" />
                    <input value={evRecinto} onChange={(e) => setEvRecinto(e.target.value)} placeholder="Recinto/Sala" className="app-input flex-1" />
                    <input value={evDireccion} onChange={(e) => setEvDireccion(e.target.value)} placeholder="Dirección" className="app-input flex-1" />
                  </div>
                  <div className="flex flex-wrap gap-2">
                    <select
                      value={evRegion ?? ''}
                      onChange={(e) => {
                        const nueva = e.target.value || null
                        setEvRegion(nueva)
                        // Si la comuna no pertenece a la nueva region, se limpia.
                        if (evComuna && !comunasDe(nueva).includes(evComuna)) setEvComuna(null)
                      }}
                      className="app-input flex-1"
                    >
                      <option value="">Selecciona la región</option>
                      {REGIONES.map((r) => (
                        <option key={r} value={r}>{r}</option>
                      ))}
                    </select>
                    <select
                      value={evComuna ?? ''}
                      onChange={(e) => setEvComuna(e.target.value || null)}
                      className="app-input flex-1"
                      disabled={!evRegion}
                    >
                      <option value="">{evRegion ? 'Selecciona la comuna' : 'Primero elige la región'}</option>
                      {comunasDe(evRegion).map((c) => (
                        <option key={c} value={c}>{c}</option>
                      ))}
                    </select>
                    <select
                      value={evRadio}
                      onChange={(e) => setEvRadio(Number(e.target.value))}
                      className="app-input w-40"
                      title="Radio de validación GPS"
                    >
                      {RADIOS_VALIDOS.map((r) => (
                        <option key={r} value={r}>{r} m</option>
                      ))}
                    </select>
                  </div>
                  <ResponsablesMultiSelect
                    label="Docentes a cargo"
                    items={docentes}
                    selectedIds={evDocentesIds}
                    onChange={setEvDocentesIds}
                  />
                  <ResponsablesMultiSelect
                    label="Voluntarios a cargo"
                    items={voluntarios}
                    selectedIds={evVoluntariosIds}
                    onChange={setEvVoluntariosIds}
                  />
                  <button onClick={handleCreateEvento} className="btn-primary text-sm">
                    Crear evento
                  </button>
                </div>
              )}

              <div className="space-y-3">
                {eventos.length === 0 && <p className="text-[var(--muted)] text-sm">No hay eventos en este proyecto.</p>}
                {eventos.map((e) => {
                  const m = metricas[e.id_evento]
                  if (editingEvento === e.id_evento) {
                    return (
                      <div key={e.id_evento} className="app-card-flat p-4 space-y-3">
                        <input value={editENombre} onChange={(ev) => setEditENombre(ev.target.value)} placeholder="Nombre" className="app-input" />
                        <textarea value={editEDesc} onChange={(ev) => setEditEDesc(ev.target.value)} placeholder="Descripción" className="app-input" />
                        <div className="flex flex-wrap gap-2">
                          <input type="datetime-local" value={editEInicio} onChange={(ev) => setEditEInicio(ev.target.value)} className="app-input flex-1" />
                          <input type="datetime-local" value={editETermino} onChange={(ev) => setEditETermino(ev.target.value)} className="app-input flex-1" />
                        </div>
                        <div className="flex flex-wrap gap-2">
                          <input type="number" value={editECupos} onChange={(ev) => setEditECupos(Number(ev.target.value))} placeholder="Cupos" className="app-input w-24" />
                          <input value={editERecinto} onChange={(ev) => setEditERecinto(ev.target.value)} placeholder="Recinto/Sala" className="app-input flex-1" />
                          <input value={editEDireccion} onChange={(ev) => setEditEDireccion(ev.target.value)} placeholder="Dirección" className="app-input flex-1" />
                        </div>
                        <div className="flex flex-wrap gap-2">
                          <select
                            value={editERegion ?? ''}
                            onChange={(ev) => {
                              const nueva = ev.target.value || null
                              setEditERegion(nueva)
                              if (editEComuna && !comunasDe(nueva).includes(editEComuna)) setEditEComuna(null)
                            }}
                            className="app-input flex-1"
                          >
                            <option value="">Selecciona la región</option>
                            {REGIONES.map((r) => (
                              <option key={r} value={r}>{r}</option>
                            ))}
                          </select>
                          <select
                            value={editEComuna ?? ''}
                            onChange={(ev) => setEditEComuna(ev.target.value || null)}
                            className="app-input flex-1"
                            disabled={!editERegion}
                          >
                            <option value="">{editERegion ? 'Selecciona la comuna' : 'Primero elige la región'}</option>
                            {comunasDe(editERegion).map((c) => (
                              <option key={c} value={c}>{c}</option>
                            ))}
                          </select>
                          <select
                            value={editERadio}
                            onChange={(ev) => setEditERadio(Number(ev.target.value))}
                            className="app-input w-40"
                            title="Radio de validación GPS"
                          >
                            {RADIOS_VALIDOS.map((r) => (
                              <option key={r} value={r}>{r} m</option>
                            ))}
                          </select>
                        </div>
                        <select value={editEEstado} onChange={(ev) => setEditEEstado(ev.target.value)} className="app-input">
                          <option value="PROGRAMADO">PROGRAMADO</option>
                          <option value="EN_CURSO">EN_CURSO</option>
                          <option value="FINALIZADO">FINALIZADO</option>
                          <option value="CANCELADO">CANCELADO</option>
                        </select>
                        <ResponsablesMultiSelect
                          label="Docentes a cargo"
                          items={docentes}
                          selectedIds={editEDocentesIds}
                          onChange={setEditEDocentesIds}
                          hint="Elige al menos un responsable (docente o voluntario)."
                        />
                        <ResponsablesMultiSelect
                          label="Voluntarios a cargo"
                          items={voluntarios}
                          selectedIds={editEVoluntariosIds}
                          onChange={setEditEVoluntariosIds}
                          hint="Opcional."
                        />
                        <div className="flex flex-wrap gap-2">
                          <button
                            onClick={() => saveEditEvento(e.id_evento)}
                            className="btn-primary text-sm"
                            disabled={editEDocentesIds.length + editEVoluntariosIds.length === 0}
                          >
                            Guardar
                          </button>
                          <button onClick={() => setEditingEvento(null)} className="btn-secondary text-sm">Cancelar</button>
                        </div>
                      </div>
                    )
                  }
                  return (
                    <div key={e.id_evento} className="app-card-flat p-4">
                      <div className="font-medium text-[var(--text)]">{e.nombre}</div>
                      <div className="text-sm text-[var(--muted)]">
                        {new Date(e.fecha_inicio).toLocaleString('es-CL', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })} · {e.recinto ?? 'Sin sala'} · Cupos: {e.cupos_maximos}
                      </div>
                      <div className="text-xs text-[var(--muted)] mt-1">
                        {[e.comuna, e.region].filter(Boolean).join(', ') || 'Sin ubicación'}
                        {e.direccion ? ` · ${e.direccion}` : ''} · Radio {e.radio_validacion_metros} m
                      </div>
                      {(e.responsables?.length ?? 0) > 0 && (
                        <div className="text-xs text-[var(--muted)] mt-1">
                          A cargo: {(e.responsables ?? []).map((r) => `${r.nombre} (${r.rol})`).join(', ')}
                        </div>
                      )}
                      {m && (
                        <div className="mt-3 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2 text-sm">
                          <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                            <div className="text-xs text-[var(--muted)]">Asistencia</div>
                            <div className="font-semibold text-[var(--text)]">{m.totalAsistencias}/{m.totalInscritos} ({m.porcentajeAsistencia}%)</div>
                          </div>
                          <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                            <div className="text-xs text-[var(--muted)]">Encuestas</div>
                            <div className="font-semibold text-[var(--text)]">{m.encuestasRespondidas}/{m.totalInscritos} ({m.porcentajeEncuestas}%)</div>
                          </div>
                          <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                            <div className="text-xs text-[var(--muted)]">Satisfacción</div>
                            <div className="font-semibold text-[var(--text)]">{m.satisfaccionPromedio}/4</div>
                          </div>
                          <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                            <div className="text-xs text-[var(--muted)]">Comentarios</div>
                            <div className="font-semibold text-[var(--text)]">{m.comentarios.length}</div>
                          </div>
                        </div>
                      )}
                      {m && m.comentarios.length > 0 && (
                        <div className="mt-3">
                          <div className="text-xs font-medium text-[var(--muted)] mb-1">Comentarios:</div>
                          <ul className="text-xs text-[var(--muted)] space-y-1">
                            {m.comentarios.map((c, i) => <li key={i}>• {c}</li>)}
                          </ul>
                        </div>
                      )}
                      <div className="mt-3 flex gap-2">
                        <button
                          onClick={() => setQrEvento(qrEvento === e.id_evento ? null : e.id_evento)}
                          className="btn-secondary text-xs"
                        >
                          {qrEvento === e.id_evento ? 'Ocultar QR' : 'Ver QR'}
                        </button>
                        <button
                          onClick={() => startEditEvento(e)}
                          className="btn-primary text-xs"
                        >
                          Editar
                        </button>
                        <button
                          onClick={async () => {
                            if (!confirm('¿Eliminar este evento?')) return
                            const ok = await deleteEvento(token!, e.id_evento)
                            if (ok) {
                              setEventos((prev) => prev.filter((x) => x.id_evento !== e.id_evento))
                              setAviso(null)
                            } else {
                              setAviso('No se pudo eliminar el evento. Intenta de nuevo.')
                            }
                          }}
                          className="btn-danger text-xs"
                        >
                          Eliminar
                        </button>
                      </div>
                      {qrEvento === e.id_evento && (
                        <div className="mt-3 inline-block p-3 bg-white rounded-lg">
                          <QRCodeSVG value={`syncpass:evento:${e.id_evento}`} size={120} />
                        </div>
                      )}
                    </div>
                  )
                })}
              </div>
            </div>
          )}

          {!loading && tab === 'informes' && (() => {
            const totalInscritos = Object.values(metricas).reduce((a, m) => a + m.totalInscritos, 0)
            const totalAsistencias = Object.values(metricas).reduce((a, m) => a + m.totalAsistencias, 0)
            const totalEncuestas = Object.values(metricas).reduce((a, m) => a + m.encuestasRespondidas, 0)
            const promedio = totalEncuestas > 0
              ? (Object.values(metricas).reduce((a, m) => a + m.satisfaccionPromedio * m.encuestasRespondidas, 0) / totalEncuestas).toFixed(2)
              : '0'
            const comentarios = Object.values(metricas).flatMap((m) => m.comentarios)
            const proyecto = proyectos.find((p) => p.id_proyecto === selectedProyecto)

            return (
              <div className="space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-2 flex-wrap gap-2">
                  <h3 className="font-semibold text-[var(--text)]">Informes de impacto</h3>
                  {proyectos.length > 1 && (
                    <div className="flex items-center gap-2">
                      <label className="text-sm text-[var(--muted)]">Proyecto:</label>
                      <select
                        value={selectedProyecto ?? ''}
                        onChange={(e) => setSelectedProyecto(Number(e.target.value))}
                        className="app-input text-sm"
                      >
                        {proyectos.map((p) => (
                          <option key={p.id_proyecto} value={p.id_proyecto}>{p.titulo}</option>
                        ))}
                      </select>
                    </div>
                  )}
                </div>

                <div className="app-card-flat p-4 space-y-2">
                  <h4 className="text-sm font-medium text-[var(--text-soft)]">Resumen del proyecto</h4>
                  <p className="text-xs text-[var(--muted)] mb-2">{proyecto?.titulo ?? 'Selecciona un proyecto'}</p>
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2 text-sm">
                    <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                      <div className="text-xs text-[var(--muted)]">Eventos</div>
                      <div className="font-semibold text-[var(--text)]">{eventos.length}</div>
                    </div>
                    <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                      <div className="text-xs text-[var(--muted)]">Inscritos</div>
                      <div className="font-semibold text-[var(--text)]">{totalInscritos}</div>
                    </div>
                    <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                      <div className="text-xs text-[var(--muted)]">Asistencias</div>
                      <div className="font-semibold text-[var(--text)]">{totalAsistencias}</div>
                    </div>
                    <div className="bg-[var(--surface-alt)] rounded-lg p-2">
                      <div className="text-xs text-[var(--muted)]">Encuestas</div>
                      <div className="font-semibold text-[var(--text)]">{totalEncuestas}</div>
                    </div>
                  </div>
                  <div className="bg-[var(--surface-alt)] rounded-lg p-2 text-sm">
                    <div className="text-xs text-[var(--muted)]">Satisfacción promedio</div>
                    <div className="font-semibold text-[var(--text)]">{promedio}/4</div>
                  </div>
                  {comentarios.length > 0 && (
                    <div className="mt-2">
                      <div className="text-xs font-medium text-[var(--muted)] mb-1">Comentarios:</div>
                      <ul className="text-xs text-[var(--muted)] space-y-1">
                        {comentarios.map((c, i) => <li key={i}>• {c}</li>)}
                      </ul>
                    </div>
                  )}
                </div>

                <textarea
                  className="app-input min-h-[160px]"
                  placeholder="Redacta aquí el informe de impacto del proyecto..."
                />
                <button className="btn-primary text-sm">
                  Guardar informe
                </button>
              </div>
            )
          })()}
        </div>
      </div>
    </div>
  )
}