# Evidencia Android 1.11.0 — backend compartido y fallback a Room

> **Fecha:** 2026-12-04.
> **Alcance:** verificar que Android consume la misma API Spring Boot que la web
> y que, si la API no responde, sigue operando con Room/SQLite.
> **Regla:** las capturas y logs no contienen tokens, contraseñas ni cadenas de
> conexión.

## 1. Archivos

| Archivo | Qué demuestra |
| --- | --- |
| `android-login.png` | Login móvil solo con Cognito; ya no muestra el bloque de acceso rápido. |
| `android-online.png` | Dashboard con backend disponible y 5 proyectos del docente. |
| `android-projects-web.png` | Lista Android con `Proyecto Web E2E 0309` y “2 eventos creados”. |
| `android-events-web.png` | Evento `Evento Web E2E 0309-1` creado desde la web y visible en Android. |
| `android-evento-web-docente.png` | Evento creado en la web visible en el panel Eventos del docente. |
| `android-evento-web-voluntario.png` | Los mismos eventos creados en la web visibles en el panel Voluntario. |
| `e2e-web-android-refresh.md` | Prueba E2E del refresco: evento de la web visible en Android (docente y voluntario). |
| `web-e2e.png` | Web después de crear el proyecto y evento. |
| `android-offline.png` | Dashboard con la API no alcanzable: aviso “Sin conexión · Room” y datos del seed local. |
| `cross-check-web-android.txt` | Proyectos del backend y logs Android que confirman la lectura compartida. |
| `e2e-web-android.md` | Registro completo de la prueba Web → Android. |
| `logs-online.txt` | Peticiones reales al health y a `/api/supabase/...` con respuestas 200. |
| `logs-offline.txt` | Fallo de health (`SocketException`) y login Cognito que continúa con Room. |
| `backend-health.json` | Respuesta `{"status":"UP"}` de `/api/actuator/health`. |
| `resultados-pruebas.txt` | 78 pruebas unitarias, 0 fallos y cobertura JaCoCo. |

## 2. Comandos ejecutados

```bash
cd android
./gradlew :app:compileDebugKotlin
./gradlew :app:testDebugUnitTest
./gradlew :app:jacocoDebugUnitTestReport
./gradlew :app:assembleDebug

# Backend local
curl -s http://localhost:8081/api/actuator/health

# Emulador
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n cl.kcorp.syncpass/.MainActivity
adb logcat -d | grep -E "actuator/health|/api/supabase/"
```

## 3. Resultado

| Prueba | Resultado |
| --- | --- |
| Health del backend | ✅ `200` / `UP` |
| Lecturas online | ✅ usuarios, proyectos y eventos por HTTP |
| Web → Android | ✅ `ProjectBeta1` y `eventobeta1` visibles en el panel Docente |
| API no alcanzable / backend detenido | ✅ la app sigue con Room |
| Aviso offline | ✅ “Sin conexión · Room” |
| Login | ✅ solo Cognito, sin accesos directos |
| Pruebas unitarias | ✅ 78/78 |
| JaCoCo | ✅ 82,4% instrucciones · 94,0% líneas |

## 4. Nota del entorno de prueba

El emulador de este entorno no enrutó `10.0.2.2` desde la app (sí desde
`adb shell`), por lo que la verificación online se hizo con:

```bash
adb reverse tcp:8081 tcp:8081
# API_BASE_URL=http://127.0.0.1:8081 para ese build de prueba
```

El APK versionado/compilado en `app/build/outputs/apk/debug/` quedó con el
valor estándar `http://10.0.2.2:8081`. En un emulador con red normal, o en un
dispositivo con la EC2/HTTPS, no se necesita `adb reverse`.
