# Prueba E2E: evento creado en la web visible en Android (2026-12-04)

> **Objetivo:** comprobar de punta a punta que un evento creado en la **web**
> aparece en **Android**, tanto en el panel Docente como en el Voluntario, y
> que la app lo actualiza sin cerrar la sesión.
>
> **Regla:** las capturas y logs no contienen tokens ni contraseñas.

## 1. Causa raíz

Eran **tres** causas encadenadas, no una sola:

| # | Causa | Dónde | Efecto |
| --- | --- | --- | --- |
| 1 | `SpringBackendDataSource.mapObjects` iteraba el `JsonArray` nuevo (vacío) y descartaba la respuesta del backend | `data/remote/SpringBackendDataSource.kt` | Android no mostraba **ningún** proyecto ni evento remoto (0 proyectos). Corregido en `d36b9a9`. |
| 2 | La app solo leía el backend al abrir el panel: nunca refrescaba | `ui/panels/*ViewModel.kt` | Un evento nuevo en la web no aparecía hasta reiniciar la app. `refreshEventos()` existía pero **no tenía ninguna llamada**. |
| 3 | La web creaba proyecto/evento **sin responsables** (`docentes_ids`/`voluntarios_ids` vacíos) | `web/src/components/organisms/DocentePanel.tsx` | El evento quedaba sin filas en `evento_responsable`: el **voluntario** nunca lo veía y Android mostraba "Sin responsables asignados". |

## 2. Cambios aplicados

### Android (6 archivos)

- `DocenteViewModel`, `VoluntarioViewModel` y `BeneficiarioViewModel`: nuevo
  `refresh(session)` que vuelve a leer proyectos/eventos/inscripciones del
  backend (`cargarDatos` reutiliza la misma ruta que `load`).
- `DocentePanel`, `VoluntarioPanel` y `BeneficiarioPanel`:
  - botón **"Actualizar"** en las pestañas Proyectos, Eventos y Eventos
    disponibles;
  - refresco automático al entrar a las pestañas de datos;
  - refresco automático al volver a la app (`LifecycleResumeEffect`).

### Web (2 archivos)

- `syncpassApi.ts`: tipos `Proyecto`/`Evento` admiten `docentes_ids`,
  `voluntarios_ids`, `docentes` y `voluntarios`.
- `DocentePanel.tsx`: al crear un proyecto se asigna el creador como docente
  responsable; al crear un evento se asigna el creador **y los voluntarios del
  proyecto**, de modo que el evento nace con responsables y el voluntario lo ve
  en Android.

## 3. Prueba realizada

| Paso | Resultado |
| --- | --- |
| Login Cognito en la web (`docente@duocuc.cl`) | Correcto |
| Crear evento desde la **UI de la web** (pestaña Eventos → + Crear evento) | Correcto: `id_evento 6` y `id_evento 7` |
| Backend: responsables del evento | `DOCENTE docente@duocuc.cl` + `VOLUNTARIO voluntario@duocuc.cl` |
| Android (Docente) tras cambiar a la pestaña Eventos | Evento visible con fecha, sala, cupos y responsables |
| Android: botón **Actualizar** con el evento creado después | Aparece el evento nuevo sin cambiar de pestaña ni reiniciar |
| Android (Voluntario, `voluntario@duocuc.cl`) | Ve los 2 eventos creados en la web |

Evidencia gráfica:

- `android-evento-web-docente.png`: panel Eventos del docente con el evento
  creado en la web.
- `android-evento-web-voluntario.png`: panel Voluntario con los 2 eventos
  creados en la web.
- `android-login-ok.png`: aviso "Sesión iniciada" del login en Android, que
  ahora permanece 6 segundos antes de continuar al panel.

## 4. Pruebas automatizadas

| Suite | Resultado |
| --- | --- |
| Android `testDebugUnitTest` | 81/81 (78 previos + 3 nuevos de `DocenteViewModelTest`) |
| Web `npm test` | 35/35 |

`DocenteViewModelTest` cubre que `refresh(session)` trae los eventos y los
proyectos creados en la web sin reiniciar la sesión.

## 5. Nota del entorno

En este equipo el emulador (API 37 + `netsim`) **no enruta `10.0.2.2` desde la
app**: el socket de OkHttp queda en `SYN-SENT` y la petición nunca llega a
Tomcat, aunque desde `adb shell` sí funcione. Para la verificación online se
usó la IP del host en la red local:

```bash
# local.properties (no versionado)
API_BASE_URL=http://192.168.1.4:8081
```

El valor versionado por defecto sigue siendo `http://10.0.2.2:8081`, que es el
correcto para un emulador con red normal o para apuntar a la EC2/HTTPS.
