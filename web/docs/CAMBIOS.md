# Cambios de la web

## `1.9.1` — 2026-12-02: Tema Android, modo oscuro y documentación propia

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Tokens del tema Android | `src/index.css` | Fondo, superficies, coral, bordes y tipografía compartidos con la app. |
| Componentes semánticos | `src/index.css` | `.app-card`, `.btn-primary`, `.btn-secondary`, `.app-input`, `.pill-tabs`. |
| Modo oscuro | `src/hooks/useTheme.ts`, `src/components/ThemeToggle.tsx`, `index.html` | Paleta `DarkColorScheme` y preferencia persistida. |
| Responsive | `src/pages/*`, `src/components/*`, `src/index.css` | Uso en móviles, tablets y escritorio. |
| Documentación propia | `web/docs/*` | Tecnologías, arquitectura, alcance, modelo de datos, pruebas y seguridad. |
| Mockups alineados | `../mockups/index.html` | Toggle de tema y colores oscuros equivalentes. |

### Cambiado

| Antes | Ahora | Impacto |
| --- | --- | --- |
| Fondo oscuro con mesh y header glass. | Fondo claro `#EEF0F3`, header blanco y tarjetas `#FFFFFF`. | Coincide con Android/mockup. |
| Botones azules/grises. | Botones coral `#FF5C5C → #EE5253`. | Identidad SyncPass. |
| Tabs con subrayado. | Tabs tipo pill. | Igual que Android. |
| Sin tema oscuro. | Toggle Claro/Oscuro persistente. | Uso nocturno y accesibilidad. |
| Sin documentación propia. | `web/docs/` completa. | La web deja de depender solo de la doc Android. |

### Verificación

- `npm ci` y `npm run build` ✅ (Node 22.14).
- Login real con 5 cuentas Cognito ✅.
- Lecturas de API con token ✅.
- Pendiente: capturas responsive y pruebas E2E/unitarias.
