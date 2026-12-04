# Evidencias de despliegue y pruebas

Capturas y salidas usadas en
[`../EVIDENCIAS_DESPLIEGUE.md`](../EVIDENCIAS_DESPLIEGUE.md). No contienen
contraseñas, tokens ni cadenas de conexión; el ARN con el ID de cuenta fue
redactado.

## EC2 y API Gateway

| Archivo | Qué demuestra |
| --- | --- |
| `ec2-instancia.png` | Instancia `i-075e326db78dd0985`, `t3.micro`, `Running`, IP/DNS y región. |
| `ec2-listado.png` | Listado de instancias en ejecución. |
| `ec2-systemstatus.png` | Host EC2 `running`, 307 unidades cargadas y 0 fallidas (no identifica aún el servicio Spring Boot). |
| `ec2-proceso-java.png` | `ps`/`ss`: proceso `cursos-0.1-SNAPSHOT.jar` (PID 2345) en `:8080`; nombre histórico, el repo lo llama `syncpass-api`. |
| `api-gateway-rutas.png` | Árbol de rutas del API `syncpass`. |
| `api-gateway-rutas-proxy.png` | Rutas `/{proxy+}` y `/health`. |
| `api-gateway-rutas-jwt.png` | Rutas con authorizer JWT. |
| `api-gateway-autorizacion.png` | Detalle de autorización JWT. |
| `api-gateway-autorizacion-proxy.png` | Authorizer aplicado a `/{proxy+}`. |
| `api-gateway-integraciones-http.png` | Integraciones HTTP de las rutas. |
| `api-gateway-integraciones-ec2.png` | Integraciones apuntando a `34.227.221.114:8080`. |
| `api-gateway-sin-token.txt` | `GET /supabase/roles` sin token responde `401`. |

## Supabase

| Archivo | Qué demuestra |
| --- | --- |
| `supabase-tablas.png` | 11 tablas existentes, todas con `ROWS (ESTIMATED) = 0`. |
| `supabase-rls-1.png` | RLS desactivado en `area_tematica`, `asistencia`, `encuesta`, `evento` e `inscripcion`. |
| `supabase-rls-2.png` | RLS desactivado en `proyecto`, `rol`, `unidad_vecinal`, `usuario` y `usuario_roles`. |
| `supabase-rls-3.png` | RLS desactivado en `usuarios`. |

## Cobertura de pruebas

| Archivo | Qué demuestra |
| --- | --- |
| `cobertura-web.png` | Vitest/V8: 93,9% sentencias y 96,05% líneas. |
| `cobertura-android.png` | JaCoCo histórico (1.10.x): 82% instrucciones y 94,1% líneas. |

## Android 1.11.0 — backend compartido y fallback a Room

Carpeta: [`android-1.11.0/`](android-1.11.0/).

| Archivo | Qué demuestra |
| --- | --- |
| `android-1.11.0/android-login.png` | Login solo Cognito, sin accesos rápidos. |
| `android-1.11.0/android-online.png` | Dashboard con backend disponible. |
| `android-1.11.0/android-offline.png` | Dashboard con “Sin conexión · Room”. |
| `android-1.11.0/logs-online.txt` | Health y endpoints `/api/supabase/...` con 200. |
| `android-1.11.0/logs-offline.txt` | Health falla y la sesión Cognito continúa con Room. |
| `android-1.11.0/backend-health.json` | Health local en `UP`. |
| `android-1.11.0/resultados-pruebas.txt` | 78 pruebas y cobertura JaCoCo vigente. |
