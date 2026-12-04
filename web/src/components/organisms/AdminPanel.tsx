import { useEffect, useState } from 'react'
import { useAuth } from 'react-oidc-context'
import { useRole } from '../../hooks/useRole'
import { decodeJwt } from '../../utils/jwt'
import { DocentePanel } from './DocentePanel'
import { VoluntarioPanel } from './VoluntarioPanel'
import { BeneficiarioPanel } from './BeneficiarioPanel'
import {
  getUsuarios, getRoles, createUsuario, updateUsuario, deleteUsuario, getOrCreateUsuario,
  type Usuario,
} from '../../lib/syncpassApi'

type Tab = 'usuarios' | 'docente' | 'voluntario' | 'beneficiario'

const TABS: { id: Tab; label: string }[] = [
  { id: 'usuarios', label: 'Usuarios' },
  { id: 'docente', label: 'Vista Docente' },
  { id: 'voluntario', label: 'Vista Voluntario' },
  { id: 'beneficiario', label: 'Vista Beneficiario' },
]

export function AdminPanel() {
  const auth = useAuth()
  const role = useRole()
  const idClaims = decodeJwt(auth.user?.id_token)
  const accessClaims = decodeJwt(auth.user?.access_token)
  const name = idClaims?.['given_name'] || idClaims?.['name'] || idClaims?.['preferred_username'] || 'Administrador'
  const email = idClaims?.['email'] || accessClaims?.['email'] || auth.user?.profile?.email || ''
  const token = auth.user?.access_token

  const [tab, setTab] = useState<Tab>('usuarios')
  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [roles, setRoles] = useState<{ id_rol: number; nombre: string }[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [showCreate, setShowCreate] = useState(false)

  const [fNombreUsuario, setFNombreUsuario] = useState('')
  const [fNombreMostrar, setFNombreMostrar] = useState('')
  const [fCorreo, setFCorreo] = useState('')
  const [fIdRol, setFIdRol] = useState<number>(1)
  const [fEstado, setFEstado] = useState('ACTIVO')

  useEffect(() => {
    let mounted = true
    async function load() {
      if (!token) { setLoading(false); return }
      setError(null)
      try {
        await getOrCreateUsuario(token, email, name, role)
        const [us, rs] = await Promise.all([getUsuarios(token), getRoles(token)])
        if (mounted) {
          setUsuarios(us)
          setRoles(rs.map((r: any) => ({ id_rol: r.id_rol, nombre: r.nombre })))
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

  const resetForm = () => {
    setFNombreUsuario(''); setFNombreMostrar(''); setFCorreo(''); setFIdRol(roles[0]?.id_rol ?? 1); setFEstado('ACTIVO'); setEditingId(null); setShowCreate(false)
  }

  const startEdit = (u: Usuario) => {
    setEditingId(u.id_usuario)
    setFNombreUsuario(u.nombre_usuario)
    setFNombreMostrar(u.nombre_mostrar)
    setFCorreo(u.correo)
    setFIdRol(u.id_rol)
    setFEstado(u.estado)
    setShowCreate(true)
  }

  const handleSave = async () => {
    if (!token) return
    if (editingId) {
      const updated = await updateUsuario(token, editingId, {
        nombre_usuario: fNombreUsuario,
        nombre_mostrar: fNombreMostrar,
        correo: fCorreo,
        id_rol: fIdRol,
        estado: fEstado,
      })
      if (updated) {
        setUsuarios((prev) => prev.map((u) => (u.id_usuario === editingId ? { ...u, ...updated, rol_nombre: roles.find((r) => r.id_rol === fIdRol)?.nombre } : u)))
        resetForm()
      }
    } else {
      const created = await createUsuario(token, {
        id_rol: fIdRol,
        nombre_usuario: fNombreUsuario,
        nombre_mostrar: fNombreMostrar,
        correo: fCorreo,
        estado: fEstado,
      } as any)
      if (created) {
        setUsuarios((prev) => [...prev, { ...created, rol_nombre: roles.find((r) => r.id_rol === fIdRol)?.nombre }])
        resetForm()
      }
    }
  }

  const handleDelete = async (id: number) => {
    if (!token || !confirm('¿Eliminar este usuario?')) return
    const ok = await deleteUsuario(token, id)
    if (ok) setUsuarios((prev) => prev.filter((u) => u.id_usuario !== id))
  }

  return (
    <div className="w-full max-w-5xl mx-auto mt-6">
      <div className="app-card overflow-hidden">
        <div className="px-4 py-4 sm:px-6 sm:py-5 border-b border-[var(--border)]">
          <h2 className="text-xl font-semibold text-[var(--text)]">Panel Administrador</h2>
          <p className="text-xs text-[var(--muted)] mt-1">Gestión de usuarios y acceso a todas las vistas.</p>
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
          {loading && tab === 'usuarios' && <p className="text-[var(--muted)] text-sm">Cargando...</p>}
          {error && tab === 'usuarios' && <p className="text-[var(--danger)] text-sm">Error al cargar datos: {error}</p>}

          {!loading && tab === 'usuarios' && (
            <div className="space-y-4">
              <div className="flex flex-wrap justify-between items-center gap-2">
                <h3 className="font-semibold text-[var(--text)]">Usuarios ({usuarios.length})</h3>
                <button
                  onClick={() => { resetForm(); setShowCreate(true) }}
                  className="btn-primary text-sm"
                >
                  + Nuevo usuario
                </button>
              </div>

              {showCreate && (
                <div className="app-card-flat p-4 space-y-3">
                  <h4 className="text-sm font-medium text-[var(--text-soft)]">{editingId ? 'Editar usuario' : 'Nuevo usuario'}</h4>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                    <input value={fNombreUsuario} onChange={(e) => setFNombreUsuario(e.target.value)} placeholder="Nombre de usuario" className="app-input" />
                    <input value={fNombreMostrar} onChange={(e) => setFNombreMostrar(e.target.value)} placeholder="Nombre a mostrar" className="app-input" />
                    <input value={fCorreo} onChange={(e) => setFCorreo(e.target.value)} placeholder="Correo" className="app-input" />
                    <select value={fIdRol} onChange={(e) => setFIdRol(Number(e.target.value))} className="app-input">
                      {roles.map((r) => <option key={r.id_rol} value={r.id_rol}>{r.nombre}</option>)}
                    </select>
                    <select value={fEstado} onChange={(e) => setFEstado(e.target.value)} className="app-input">
                      <option value="ACTIVO">ACTIVO</option>
                      <option value="INACTIVO">INACTIVO</option>
                      <option value="BLOQUEADO">BLOQUEADO</option>
                    </select>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    <button onClick={handleSave} className="btn-primary text-sm">
                      {editingId ? 'Guardar cambios' : 'Crear usuario'}
                    </button>
                    <button onClick={resetForm} className="btn-secondary text-sm">
                      Cancelar
                    </button>
                  </div>
                </div>
              )}

              <div className="overflow-x-auto">
                <table className="w-full min-w-[640px] text-sm">
                  <thead>
                    <tr className="text-left text-[var(--muted)] border-b border-[var(--border)]">
                      <th className="py-2">ID</th>
                      <th className="py-2">Usuario</th>
                      <th className="py-2">Nombre</th>
                      <th className="py-2">Correo</th>
                      <th className="py-2">Rol</th>
                      <th className="py-2">Estado</th>
                      <th className="py-2">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    {usuarios.map((u) => (
                      <tr key={u.id_usuario} className="border-b border-[var(--border)]">
                        <td className="py-2 text-[var(--muted)]">{u.id_usuario}</td>
                        <td className="py-2 text-[var(--text)]">{u.nombre_usuario}</td>
                        <td className="py-2 text-[var(--text-soft)]">{u.nombre_mostrar}</td>
                        <td className="py-2 text-[var(--text-soft)]">{u.correo}</td>
                        <td className="py-2 text-[var(--text)] font-medium">{u.rol_nombre ?? u.rol?.nombre ?? u.id_rol}</td>
                        <td className="py-2">
                          <span className={`text-xs px-2 py-0.5 rounded-full ${u.estado === 'ACTIVO' ? 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400' : 'bg-zinc-200 text-zinc-600 dark:bg-zinc-800 dark:text-zinc-400'}`}>
                            {u.estado}
                          </span>
                        </td>
                        <td className="py-2 space-x-2">
                          <button onClick={() => startEdit(u)} className="text-xs text-[var(--brand-dark)] hover:underline">Editar</button>
                          <button onClick={() => handleDelete(u.id_usuario)} className="text-xs text-[var(--danger)] hover:underline">Eliminar</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {tab === 'docente' && <DocentePanel />}
          {tab === 'voluntario' && <VoluntarioPanel />}
          {tab === 'beneficiario' && <BeneficiarioPanel />}
        </div>
      </div>
    </div>
  )
}