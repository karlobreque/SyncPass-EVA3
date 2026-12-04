# Prueba E2E completa: web (Vercel) ↔ Android, docente y voluntario (2026-12-04)

> **Objetivo:** comprobar de punta a punta que un proyecto o evento creado en
> **cualquiera de los dos lados** aparece en el otro, con los roles **Docente** y
> **Voluntario**.
>
> **Entornos usados:**
> - Web: `https://syncpasscl.vercel.app` (Vercel) → API Gateway → backend EC2.
> - Android: emulador contra el mismo backend por `http://<ip>:8080`.
> - Para el caso del voluntario: backend local con el código actual (el
>   desplegado en EC2 corre un jar histórico sin la feature de responsables).

## 1. Causa raíz y correcciones aplicadas

| # | Problema | Corrección |
| --- | --- | --- |
| 1 | `SpringBackendDataSource.mapObjects` descartaba la respuesta del backend | Ya corregido en `d36b9a9` (bajado con `git pull`) |
| 2 | La app nunca refrescaba: `refreshEventos()` existía sin ninguna llamada | `refresh(session)` en los ViewModels + botón "Actualizar" + refresco al cambiar de pestaña y al volver a la app |
| 3 | La web creaba proyecto/evento sin responsables | La web asigna al creador y el evento hereda los voluntarios del proyecto |
| 4 | La app daba el backend por "caído" en el despliegue real | `RemoteAvailability` ahora sondea `/actuator/health` y, si no está expuesto (404/500) o exige token (401/403), cae a un endpoint de datos |

> El punto 4 era necesario: en el despliegue con Cognito + API Gateway,
> `/api/actuator/health` responde **500 "No static resource"**, así que la app
> nunca veía el backend y se quedaba en Room.

## 2. Resultados

| Flujo | Resultado |
| --- | --- |
| **Web → Android (Docente)** | ✅ Proyecto `E2E Web 092440` y evento `E2E Evento Web 092440` creados en la UI de Vercel, visibles en el panel del docente del emulador |
| **Android → Web (Docente)** | ✅ Proyecto `E2E and Android 063329` creado en el emulador (`POST /api/supabase/proyectos` → 200), visible en la web de Vercel |
| **Web → Android (Voluntario)** | ✅ Evento `E2E Evento Voluntario 063723` creado en la web; el backend lo guarda con `DOCENTE` + `VOLUNTARIO` y el panel del voluntario en Android lo muestra |
| **Botón "Actualizar"** | ✅ Trae lo creado después sin cambiar de pestaña ni reiniciar |
| **Login en producción** | ✅ Cognito en `https://syncpasscl.vercel.app` (alias registrado) |

## 3. Evidencia de red

```text
# Web (Vercel) -> API Gateway -> backend EC2
POST /api/supabase/proyectos?idCoordinador=7   200
body: {"titulo":"...","docentes_ids":[7],"voluntarios_ids":[]}

# Android -> mismo backend
POST http://<ip>:8080/api/supabase/proyectos?idCoordinador=7   200
GET  http://<ip>:8080/api/supabase/eventos/proyecto/2          200

# Evento creado en la web (backend local con el codigo actual)
evento: #10 "E2E Evento Voluntario 063723" proy=2
         resp=[docente@duocuc.cl(DOCENTE), voluntario@duocuc.cl(VOLUNTARIO)]
```

## 4. Capturas

| Archivo | Qué demuestra |
| --- | --- |
| `vercel-panel-proyectos.png` | Web en producción con el proyecto `E2E and Android 063329` **creado en Android** (flujo Android → Web). |
| `android-evento-web.png` | Evento creado en la web visible en el panel del docente de Android (flujo Web → Android). |
| `android-voluntario-evento.png` | Evento `E2E Evento Voluntario 063723` creado en la web, visible en el panel del **voluntario** en Android. |

## 5. Pendiente del lado del despliegue

El backend que corre en la EC2 es un **jar histórico** (`cursos-0.1-SNAPSHOT.jar`)
que **no persiste responsables**: sus respuestas no incluyen `docentes`,
`voluntarios` ni `responsables`, y la web sí envía `docentes_ids`/`voluntarios_ids`
(verificado en el request real). Mientras no se redespliegue el backend del
repositorio (`android/backend`) con el perfil `supabase`, el flujo del
**voluntario** no puede completarse contra ese entorno.

Pasos sugeridos:

```bash
# 1) Backend actualizado
cd android/backend && ./gradlew bootJar
scp build/libs/*.jar ec2:/opt/syncpass/syncpass-api.jar

# 2) En la EC2: perfil supabase (ver android/backend/.env.example)
SPRING_PROFILES_ACTIVE=supabase
SUPABASE_DB_URL=jdbc:postgresql://<pooler>:5432/postgres?sslmode=require
SUPABASE_DB_USER=postgres
SUPABASE_DB_PASSWORD=<password de la base>

# 3) Migracion aditiva en Supabase (crea proyecto_responsable y evento_responsable)
#    android/backend/src/main/resources/db/migracion_eva3.sql

# 4) Reiniciar el servicio y verificar
curl -s -H "Authorization: Bearer <token>" http://<host>:8080/api/supabase/proyectos | head -c 400
#    debe incluir "docentes" y "voluntarios"
```
