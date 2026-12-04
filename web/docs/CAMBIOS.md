# Cambios de la web

## `1.10.0` — 2026-12-03: ruteo protegido, Atomic Design y pruebas

### Agregado

| Cambio | Archivos | Motivo |
| --- | --- | --- |
| Ruteo con Wouter | `App.tsx`, `package.json` | URLs profundas y navegación real por rol. |
| Guardas de sesión y rol | `routing/RequireAuth.tsx`, `routing/RequireRole.tsx` | Impedir acceso a paneles sin sesión o con otro rol. |
| Primitivas UI | `components/ui/*`, `lib/utils.ts` | Botón, tarjeta y badge reutilizables con Radix Slot + CVA. |
| Capa Atomic Design | `components/atoms`, `molecules`, `organisms`, `templates` | Separar átomos, composiciones, paneles y layouts. |
| Tests unitarios | `src/**/*.test.tsx`, `src/test/*` | Vitest + Testing Library + `jest-dom`. |
| Cobertura V8 | `vite.config.ts`, `package.json` | Reporte HTML/LCOV con umbral mínimo de 30%. |

### Cambiado

| Antes | Ahora | Impacto |
| --- | --- | --- |
| `Home` decidía login vs dashboard. | `App` rutea y las guardas protegen cada ruta. | Rutas profundas y redirección por rol. |
| Paneles en `components/panels`. | Paneles en `components/organisms`. | Estructura Atomic Design. |
| Header y tarjeta de login dentro de las páginas. | `AppHeader`, `AuthCard`, `AuthTemplate` y `DashboardTemplate`. | Componentes reutilizables y testeables. |
| Sin tests ni cobertura web. | 35 tests y reporte V8. | Cumple el criterio de testing React. |

### Verificación

- `npm test` ✅ 35/35.
- `npm run test:coverage` ✅ 93,9% sentencias · 96,05% líneas en el perímetro medido.
- `npm run build` ✅ 82 módulos.
- `npm run lint` ✅ 0 errores; 3 advertencias preexistentes.

---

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
