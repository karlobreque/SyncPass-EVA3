# Gitflow del monorepositorio SyncPass-EVA3

> **Objetivo:** separar la versión estable (`main`) del trabajo en curso
> (`develop`) y de cada cambio (`feature/*`), con respaldos y tags para volver
> atrás si una actualización falla.

## 1. Ramas permanentes

| Rama | Rol | Regla |
| --- | --- | --- |
| `main` | Versión estable/entregable. | Solo recibe merges desde `release/*` o `hotfix/*`. |
| `develop` | Integración del trabajo en curso. | Recibe merges desde `feature/*`; debe compilar y pasar pruebas. |

## 2. Ramas temporales

| Prefijo | Nace de | Vuelve a | Uso |
| --- | --- | --- | --- |
| `feature/<tema>` | `develop` | `develop` | Cambios nuevos (Login MVVM, AAB, docs, backend). |
| `release/<version>` | `develop` | `main` + `develop` | Estabilización y pruebas finales. |
| `hotfix/<tema>` | `main` | `main` + `develop` | Corrección urgente de una entrega. |
| `respaldo/<tema>` | `main` | — | Copia inmutable antes de un cambio riesgoso. |

## 3. Flujo de una feature

```bash
git switch develop
git pull origin develop
git switch -c feature/login-mvvm-aab

# ... commits pequeños y verificables ...

./gradlew :app:testDebugUnitTest
./gradlew :app:jacocoDebugUnitTestReport
(cd backend && ./gradlew test)

git switch develop
git merge --no-ff feature/login-mvvm-aab
git push origin develop
```

## 4. Flujo de release

```bash
git switch develop
git switch -c release/v1.9.0

# pruebas finales y documentación
git switch main
git merge --no-ff release/v1.9.0
git tag -a v1.9.0 -m "SyncPass 1.9.0: Login MVVM y AAB firmado"
git switch develop
git merge --no-ff release/v1.9.0
git push origin main develop --tags
```

## 5. Estado actual de esta iteración

| Elemento | Valor |
| --- | --- |
| Base estable | `main` con app Android `1.11.0` (sin tag `v1.11.0` aún), web `1.10.0` y repo/docs `1.10.4` |
| Integración | `develop` (mismos cambios de Android 1.11.0) |
| Feature en curso | — (`main` y `develop` sincronizados) |
| Respaldo | rama `respaldo/pre-login-mvvm` + tag `v1.9.0-pre-login` |
| Release anterior | `v1.10.4` (web `1.10.0`, evidencias y pendientes) |
| Release actual | Android `1.11.0` en `main`/`develop`; tag y AAB pendientes (P-17) |

## 6. Recuperación si algo falla

```bash
git fetch --tags
git switch respaldo/pre-login-mvvm   # rama de respaldo
# o volver main a la versión estable:
git switch main
git reset --hard v1.9.0-pre-login
```

## 7. Reglas de commit

- Un commit por cambio lógico.
- Prefijos: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`.
- No se versionan `local.properties`, `.env`, keystores, contraseñas ni APK/AAB.
- Antes de cada merge: compilar, probar y actualizar `android/docs/REGISTRO.md`,
  `android/docs/CAMBIOS.md` y `docs/guias/ESTADO_ACTIVIDADES.md`.
