# Guías Android/Kotlin — transcripciones y orden recomendado

> **Qué contiene esta carpeta:** la transcripción a Markdown del PDF y de las
> capturas de `/home/vowik/StudioProjects/guias-androidkotlin`, más el estado de
> cada actividad frente al proyecto real.
>
> Las transcripciones son automáticas (PDF + OCR) y pueden tener errores de
> reconocimiento. Los archivos originales siguen siendo la referencia.

## 1. Orden recomendado

| # | Documento | Para qué sirve | Prerrequisito |
| --- | --- | --- | --- |
| 0 | [00a · Documentación del proyecto](00a-documentacion-proyecto.md) | Estructura de `/docs`: alcance, reglas, casos de uso, arquitectura, datos, API y diseño. | Ninguno |
| 1 | [01 · Login](01-login.md) | Login Compose + MVVM + Retrofit + variables de entorno. | 00a |
| 2 | [02 · Home con JWT](02-home-jwt.md) | Decodificar el token y mostrar el perfil en Home. | 01 |
| 3 | [03 · Room](03-room.md) | Configurar Room + KSP + MVVM + DAO. | 01 |
| 4 | [04 · AAB firmado](04-aab-firmado.md) | Keystore, `signingConfigs`, `bundleRelease` y verificación. | App compilando |
| 5 | [00b · Arquitectura AI-ready](00b-arquitectura-ia.md) | Propuesta de multi-módulo, ADTs, AGENTS.md y ADR. | 01–03 |
| 6 | [00c · Tech stack y login genérico](00c-tech-stack-y-login-generico.md) | Referencia alternativa del PDF (paquete `com.viajando.app`). | Opcional |

### Ruta crítica

```text
00a documentación
      ↓
01 login  →  02 home
      ↓
03 room
      ↓
04 AAB
```

`00b` y `00c` son material de referencia/mejora: no bloquean la entrega, pero
sirven para la defensa y para ordenar el código.

## 2. Estado resumido frente al proyecto

| Guía | Estado | Evidencia principal |
| --- | --- | --- |
| 00a Documentación | **Adaptado** | `android/docs/ALCANCE.md`, `REQUISITOS.md`, `ARQUITECTURA.md`, `MOCKUPS.md` (ahora `mockups/`) |
| 01 Login | **Hecho / adaptado** | `LoginScreen` + `LoginViewModel` + `LoginUiState` + `AuthRepository` (Cognito) |
| 02 Home JWT | **Hecho / adaptado** | `data/auth/JwtUtils.kt` + `ui/dashboard/DashboardViewModel.kt` |
| 03 Room | **Hecho** | Room 2.8.5, KSP, `data/local/*`, cola `pending_action` |
| 04 AAB firmado | **Hecho (keystore demo)** | `signingConfigs` condicional y `app-release.aab` firmado; clave real pendiente |
| 00b Arquitectura AI-ready | **Parcial** | MVVM/Hilt sí; multi-módulo, ADTs y ADR no |
| 00c Tech stack genérico | **Adaptado** | Cognito en vez de `/api/auth/login`; Gson y Retrofit 2.9 |

El detalle con checkboxes y brechas está en
[ESTADO_ACTIVIDADES.md](ESTADO_ACTIVIDADES.md).

## 3. Cómo leer las transcripciones

- Cada archivo empieza con la fuente original y una advertencia de OCR.
- Los encabezados `Paso N` y `Checklist` se conservan como secciones.
- En la guía de AAB se redactaron correo, teléfono, nombre del titular,
  contraseñas y huellas del ejemplo.
- Si una instrucción del OCR no se entiende, contrastar con la captura original
  en `guias-androidkotlin/`.

## 4. Fuentes originales

| Archivo | Contenido |
| --- | --- |
| `guia-login.pdf` | Documentación, propuesta de arquitectura y login genérico (52 páginas). |
| `login.png` | Guía 01 Login (paquete `com.rojas.syncpass`). |
| `home.png` | Guía 02 Home con JWT. |
| `androidkotlin-room.png` | Guía 03 Room + MVVM. |
| `aab.png` | Guía 04 firma de AAB. |

## 5. Cómo se relaciona con el monorepositorio

- App Android: `../../android/`
- Backend Spring Boot: `../../android/backend/`
- Web React: `../../web/`
- Mockups compartidos: `../../mockups/`
- Documentación del proyecto: `../../android/docs/`
