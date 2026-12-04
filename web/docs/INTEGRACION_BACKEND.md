# Integración con el backend Spring Boot

> **Objetivo:** que la web y la app Android usen una sola API y una sola base
> Supabase, sin duplicar tablas ni lógica.

## 1. Qué backend se usa

El backend vive en `android/backend/` del monorepositorio `SyncPass-EVA3` y es
una API Spring Boot que implementa exactamente el contrato que consume esta web:

- Base: `https://<host>/api`
- Respuestas exitosas: `{ "data": ... }`
- Errores: `{ "message": "...", "status": ... }`
- Autenticación: `Authorization: Bearer <access_token de Cognito>`

Rutas usadas por los paneles:

| Panel | Rutas |
| --- | --- |
| Login / usuario | `/supabase/usuarios/correo/{correo}`, `/supabase/usuarios/me`, `/supabase/roles` |
| Administrador | `/supabase/usuarios`, `/supabase/roles` |
| Docente | `/supabase/proyectos`, `/supabase/eventos`, `/supabase/inscripciones/evento/{id}` |
| Voluntario | `/supabase/eventos`, `/supabase/inscripciones/evento/{id}`, `/supabase/asistencias` |
| Beneficiario | `/supabase/eventos`, `/supabase/inscripciones`, `/supabase/encuestas` |
| Informes | `/supabase/asistencias/evento/{id}`, `/supabase/encuestas/evento/{id}` |

Los endpoints son los mismos que ya usa `src/lib/syncpassApi.ts`; no hay que
cambiar componentes ni tipos.

## 2. Cómo apuntar la web al backend propio

En Vercel (o en `.env.local` para desarrollo):

```bash
VITE_API_URL=https://<host-del-backend>/api
```

Si el backend está detrás de API Gateway, el gateway debe enrutar
`/api/{proxy+}` a `http://<ec2>:8081/api/{proxy+}`. El backend ya usa el
context-path `/api`, por lo que las rutas finales coinciden.

## 3. Base de datos compartida

No se crea una base nueva. La web ya usa las tablas `rol`, `usuario`,
`unidad_vecinal`, `area_tematica`, `proyecto`, `evento`, `inscripcion`,
`asistencia` y `encuesta`.

Para que Android y el backend tengan lo que necesitan se aplica una única
migración **aditiva**:

```text
android/backend/src/main/resources/db/migracion_eva3.sql
```

Agrega columnas opcionales (`region`, `comuna`, auditoría, idempotencia) y las
tablas `proyecto_responsable` / `evento_responsable`. No borra ni recrea nada.

## 4. Autenticación y roles

- El login sigue siendo Cognito Hosted UI (`oidc-client-ts`).
- El `access_token` viaja en `Authorization`.
- El backend valida firma RS256 contra el JWKS del User Pool y el `client_id`.
- Los grupos `cognito:groups` determinan el rol:
  `Administrador`, `Docente`, `Voluntario`, `Beneficiario`.
- La API responde `401` sin token, `403` si el rol no corresponde y `409` ante
  conflictos de datos.

## 5. Verificación rápida

Con el backend local (`cd android/backend && ./gradlew bootRun`):

```bash
curl http://localhost:8081/api/actuator/health
curl http://localhost:8081/api/supabase/roles
```

Sin token, la API real responde `401`; con un token de Cognito del rol correcto,
responde `{ "data": ... }`.

## 6. Qué no se duplica

- No hay un segundo conjunto de tablas para la web.
- No hay un segundo cliente Supabase dentro de los paneles: `syncpassApi.ts`
  es la fuente de datos y `syncpass.ts` queda solo como utilidad legacy.
- Los tipos TypeScript siguen siendo la referencia del contrato JSON; el
  backend los respeta con `snake_case`.

## 7. Diseño UI/UX compartido

Los mockups de todas las vistas están fuera de los dos proyectos, en la raíz
del monorepositorio:

- [Presentación interactiva](../../mockups/index.html) (Android + Web).
- [Trazabilidad visual](../../mockups/MOCKUPS.md): qué está implementado y qué
  queda pendiente.

La sección **Web** de la presentación es una propuesta visual; los paneles
reales son los de `src/components/organisms/`. La sección **Android** corresponde a
las pantallas de `../android/app/src/main/java/cl/kcorp/syncpass/ui/`.
