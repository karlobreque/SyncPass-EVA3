# Formulario de eventos equivalente al móvil y edición de responsables (2026-12-04)

> **Objetivo:** comprobar que el formulario de eventos de la web pide lo mismo que
> el de Android, que la edición de proyectos/eventos permite cambiar responsables
> y ubicación, y dejar registrado el defecto del backend que impedía guardarlos.
>
> **Regla:** las salidas no contienen tokens, contraseñas ni claves.

## 1. Comparación de formularios

| Campo | Android | Web (antes) | Web (ahora) |
| --- | --- | --- | --- |
| Nombre / descripción | ✅ | ✅ | ✅ |
| Fecha inicio / término | ✅ | ✅ | ✅ |
| Cupos, recinto | ✅ | ✅ | ✅ |
| Docentes a cargo | ✅ (selección múltiple) | ❌ | ✅ |
| Voluntarios a cargo | ✅ (selección múltiple) | ❌ | ✅ |
| Región / comuna | ✅ (catálogo cerrado) | ❌ | ✅ (mismo catálogo) |
| Dirección | ✅ | ❌ | ✅ |
| Radio de validación GPS | ✅ (20–100 m) | ❌ (100–500 m) | ✅ (20–100 m) |
| Editar responsables de un proyecto | ✅ | ❌ | ✅ |
| Editar responsables de un evento | ✅ | ❌ | ✅ |

El catálogo de la web se generó desde el de Android
(`web/src/lib/ubicacionesChile.ts` ← `UbicacionesChile.kt`) y se comparó
programáticamente:

```text
regiones web: 16 | regiones android: 16
regiones iguales: true
comunas web totales: 345 | regiones con diferencias: 0
```

Los radios de validación GPS también se alinearon: Android solo admite
**20, 40, 60, 80 y 100 m** (`LocationValidator.RADIOS_VALIDOS`), pero la web
ofrecía 100–500 m. Un evento creado con 300 m se veía como 100 m al editarlo en
el móvil (que normaliza al valor permitido más cercano) y se guardaba con 100.
Ahora la web usa la misma lista y normaliza igual (`web/src/lib/radios.ts`).

## 2. Crear desde la web (Vercel) con responsables y ubicación

Login real en Cognito sobre `https://syncpasscl.vercel.app` y formulario usado
tal cual lo ve el usuario:

```text
[PROYECTO] docentes disponibles: Karl <docente@duocuc.cl> | Docente2 <docente2@duocuc.cl>
[PROYECTO] voluntarios disponibles: Voluntario <voluntario@duocuc.cl>
1) proyecto guardado: #42
   docentes: ["docente@duocuc.cl"]
   voluntarios: ["voluntario@duocuc.cl"]

[EVENTO] docentes disponibles: Karl | Docente2
[EVENTO] voluntarios disponibles: Voluntario
2) evento guardado: #39
   direccion: Av. Siempre Viva 742 | recinto: Sala 3 | radio: 200
   responsables: ["docente@duocuc.cl:DOCENTE","voluntario@duocuc.cl:VOLUNTARIO"]
```

> En esa corrida `region`/`comuna` volvieron `undefined`: el jar desplegado no
> las guardaba (ver punto 4). Con el jar nuevo sí se persisten (punto 4).

Las personas disponibles aparecen incluso con el jar viejo: si
`/api/supabase/docentes` no existe, la web usa `/api/supabase/usuarios` y filtra
por rol.

## 3. Editar desde la web (Vercel)

La web desplegada se probó contra el **backend nuevo** interceptando las
llamadas al API Gateway y redirigiéndolas al backend local (CDP), para validar
el flujo real antes de desplegar:

```text
abrir edicion del proyecto: true
[PROYECTO] chips al abrir: Docentes = Karl ✓, Docente2 ✓ | Voluntarios = Voluntario ✓
[PROYECTO] quitar docente2 -> guardar
1) proyecto tras editar -> docentes: ["docente@duocuc.cl"] | voluntarios: ["voluntario@duocuc.cl"]

abrir edicion del evento: true
[EVENTO] selects al abrir: Metropolitana de Santiago / Santiago / 200 m
[EVENTO] cambiar a Biobío / Concepción -> guardar
2) evento tras editar -> #39
   region/comuna: Biobío / Concepción | direccion: Av. Siempre Viva 742 | radio: 200
   responsables: ["docente@duocuc.cl:DOCENTE","docente2@duocuc.cl:DOCENTE","voluntario@duocuc.cl:VOLUNTARIO"]

--- llamadas al backend nuevo ---
  PUT /api/supabase/proyectos/42 -> 200
  PUT /api/supabase/eventos/39 -> 200
```

## 4. Defecto del backend encontrado y corregido

Editar los responsables de un proyecto o evento existente respondía **500**:

```text
PUT /api/supabase/proyectos/42 -> 500
{"error":"INTERNAL_ERROR","mensaje":"Error interno del servidor: A collection with
 orphan deletion was no longer referenced by the owning entity instance:
 com.duoc.cursos.model.Proyecto.filasResponsables"}
```

**Causa:** `ResponsableService` reemplazaba la instancia de la colección
(`setFilasResponsables(nuevaLista)`) en una entidad con `orphanRemoval = true`.

**Solución:** vaciar y volver a llenar la **misma** colección, con `flush`
previo para borrar las filas viejas antes de insertar las nuevas.

También se agregaron las columnas `region` y `comuna` a `Evento` (la web y
Android ya las enviaban y el backend las descartaba) y se copian al actualizar,
junto con radio, latitud y longitud.

Verificación contra la base real con el jar nuevo:

```text
[PROYECTO] PUT -> 200   docentes: ["docente@duocuc.cl","docente2@duocuc.cl"]
[EVENTO]   PUT -> 200   region=Metropolitana de Santiago comuna=Santiago
[POST evento] -> 200    region/comuna: Valparaíso / Valparaíso
```

> Este defecto también afectaba a Android: editar los responsables de un
> proyecto o evento existente fallaba igual.

## 5. Otros defectos corregidos en esta ronda

| Problema | Corrección |
| --- | --- |
| Lo borrado en la web seguía en el móvil | Purga de la caché local tras cada lectura remota (`deleteStale...`), verificada: crear → aparece → borrar → desaparece |
| La web se quedaba en silencio si el backend fallaba | Aviso en pantalla al crear/guardar un proyecto o evento |

## 6. Estado de despliegue

- Web: desplegada en `https://syncpasscl.vercel.app` (producción).
- Backend: **desplegado y verificado el 2026-12-04** en la instancia
  `ec2-100-54-238-151.compute-1.amazonaws.com`, servicio `syncpass-api`
  (`active`, `enabled`), jar `sha256 a0ab0d59…`.

Verificación por el API Gateway con token de Cognito:

```text
GET /api/supabase/docentes            -> 200  [Karl, Docente2]
GET /api/supabase/voluntarios         -> 200  [Voluntario]
PUT /api/supabase/proyectos/45        -> 200  docentes: docente@duocuc.cl, docente2@duocuc.cl
POST /api/supabase/eventos            -> 200  region=Ñuble comuna=Chillán
DELETE /api/supabase/proyectos/45     -> 200  (cascada)
```

Y desde la UI de Vercel contra ese backend: crear proyecto #47 y evento #46 con
responsables y región/comuna, editar responsables del proyecto y la ubicación
del evento (`PUT … -> 200`), y ver en Android
`Ubicación: Santiago, Metropolitana de Santiago` y los responsables. Al borrar
el proyecto en el backend, el móvil dejó de mostrarlo.

### 6.1 Incidente del primer despliegue (resuelto)

El primer intento no surtió efecto por dos motivos que conviene recordar:

1. **Se subió un jar viejo.** El archivo en la instancia no contenía
   `ResponsableController` (`unzip -l … | grep -c ResponsableController` → 0) y
   su `sha256` no coincidía con el compilado. Conviene comparar el hash al subir.
2. **Un `java -jar` manual ocupaba el puerto 8080** desde antes de reemplazar el
   jar, así que el servicio systemd fallaba con `Port 8080 was already in use`
   y el proceso viejo seguía respondiendo.

Se corrigió subiendo el jar correcto, deteniendo el proceso manual y
reiniciando `syncpass-api`. El script `tools/desplegar_backend.sh` deja el
procedimiento con verificación de hash y de health.

> La instancia anterior (`ec2-100-56-227-171`) fue reemplazada; el DNS público
> actual es `ec2-100-54-238-151.compute-1.amazonaws.com`.

