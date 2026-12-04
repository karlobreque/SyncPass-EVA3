# Diseño web alineado a Android

> **Objetivo:** que la web React use el mismo lenguaje visual que la app Android
> y los mockups: fondo claro, superficies blancas, coral institucional, botones
> redondeados, tabs tipo pill y la misma jerarquía tipográfica.

## 1. Tokens

Los valores salen de `android/app/src/main/java/cl/kcorp/syncpass/ui/theme/Color.kt`
y se declaran como variables CSS en `web/src/index.css`.

| Token Android | Valor | Uso en web |
| --- | --- | --- |
| `BrandPrimary` | `#FF5C5C` | `--brand`, botones primarios, acentos |
| `BrandPrimaryDark` | `#EE5253` | `--brand-dark`, hover y textos activos |
| `BgLight` | `#EEF0F3` | `--bg`, fondo general |
| `SurfaceLight` | `#FFFFFF` | `--surface`, tarjetas y header |
| `SurfaceAltLight` | `#F6F7F9` | `--surface-alt`, tabs e inputs |
| `BorderLight` | `#E8EAEF` | `--border` |
| `TextLight` | `#1A1D26` | `--text` |
| `TextSoftLight` | `#3F4453` | `--text-soft` |
| `TextMutedLight` | `#8B91A1` | `--muted` |
| `BrandSuccess` | `#159A63` | `--success`, chips de estado |
| `BrandDanger` | `#D64545` | `--danger`, acciones destructivas |

## 2. Componentes compartidos

| Clase CSS | Equivalente Android / mockup |
| --- | --- |
| `.app-card` | Tarjeta `surface` con radio 20 dp |
| `.app-card-flat` | Tarjeta interna con radio 14 dp |
| `.app-header` | Top bar blanca del mockup web |
| `.brand-mark` | Logo coral degradado |
| `.btn-primary` | Botón coral `BrandPrimary → BrandPrimaryDark` |
| `.btn-secondary` | Botón claro con borde |
| `.btn-danger` | Acción destructiva |
| `.app-input` | `OutlinedTextField` / selector |
| `.pill-tabs` / `.pill-tab` | `PillTabRow` de los paneles Android |
| `.status-chip` | `StatusChip` verde/rojo/ámbar |
| `.metric-card` | `MetricCard` |

## 3. Pantallas adaptadas

| Pantalla web | Archivo | Cambio |
| --- | --- | --- |
| Login | `src/pages/Home.tsx` | Panel oscuro del mockup + tarjeta blanca, logo coral y botón Android. |
| Dashboard | `src/pages/Dashboard.tsx` | Header blanco, logo coral y chip de rol. |
| Admin | `src/components/organisms/AdminPanel.tsx` | Tabs pill, botones coral y tabla clara. |
| Docente | `src/components/organisms/DocentePanel.tsx` | Tabs pill, formularios `app-input`, botones coral. |
| Voluntario | `src/components/organisms/VoluntarioPanel.tsx` | Tarjetas y botones del tema. |
| Beneficiario | `src/components/organisms/BeneficiarioPanel.tsx` | Tabs, encuesta y calificación con coral. |

## 4. Verificación visual

1. Abrir `mockups/index.html` y comparar la sección **Web** con `npm run dev`.
2. Revisar que el login, el header y los paneles usen coral como acento.
3. Confirmar que las tarjetas sean blancas sobre fondo `#EEF0F3`.
4. Revisar que los tabs activos sean blancos con texto coral, como en Android.

> **Verificación:** `npm ci` + `npm run build` ejecutados con Node 22.14;
> build correcto. `npm run lint` no reporta errores (solo 3 advertencias
> preexistentes en hooks). Las capturas responsive quedan pendientes.
