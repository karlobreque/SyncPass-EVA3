# Mockups interactivos SyncPass

> Esta carpeta vive en la raíz del monorepositorio `SyncPass-EVA3`,
> fuera de `android/` y `web/`, para que ambas aplicaciones compartan el
> mismo material visual.

Presentación visual en un solo archivo HTML, inspirada en el ejemplo `~/Downloads/ej-mockup/index.html`.

## Abrir

Desde la raíz del monorepositorio:

```bash
xdg-open mockups/index.html
```

O arrastrar `index.html` al navegador. No requiere servidor ni dependencias externas obligatorias (el tipado usa Google Fonts si hay conexión; si no, usa fuentes del sistema).

## Contenido

| Sección | Pantallas | Alcance |
| --- | --- | --- |
| **Android** | 26 | MVP implementado (`1.11.0`): acceso, docente, voluntario, beneficiario, admin, GPS, QR, encuesta y sincronización. |
| **Web** | 11 | **Implementada** en `web/` (React + Vite): login, docente, administrador, voluntario, beneficiario y sus actividades. |

El toggle superior alterna **Android/Web**; el botón **☾/☀** alterna tema claro/oscuro. Los códigos QR se generan en el navegador con JavaScript.

## Pantallas Android

01. Acceso (Cognito)
02. Docente · Resumen
03. Docente · Proyectos
04. Docente · Eventos
05. Docente · Evento con GPS
06. Docente · Informes
07. Voluntario · Eventos
08. Voluntario · Inscritos
09. Escáner · GPS validada
10. Escáner · Bloqueo fuera de radio
11. Beneficiario · Eventos
12. Beneficiario · Pase QR
13. Beneficiario · Encuesta
14. Administrador · Usuarios
15. Sincronización
16. Docente · Nuevo evento
17. Docente · QR del evento
18. Docente · Responsables
19. Beneficiario · Mi información
20. Voluntario · Asistencia registrada
21. Administrador · Roles
22. Docente · Ubicación del evento

## Pantallas Web (implementadas)

01. Acceso institucional
02. Resumen docente
03. Proyectos
04. Evento + QR
05. Informe de impacto
06. Administrador · Usuarios
07. Administrador · Roles
08. Voluntario · Eventos
09. Voluntario · Acreditar asistencia
10. Beneficiario · Eventos
11. Beneficiario · Pase QR y encuesta

## Notas

- Todos los datos son **ficticios**.
- La web React implementada está en `../web`; estos mockups son su referencia visual, no un proyecto separado.
- Actualización: `2026-12-04` · versión Android `1.11.0` · Login solo con Cognito, backend compartido con fallback a Room.
- El detalle textual y la trazabilidad están en [`MOCKUPS.md`](MOCKUPS.md).
- El mapa de archivos del proyecto está en [`../android/docs/MAP.md`](../android/docs/MAP.md).
