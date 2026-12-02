# Flujo de trabajo Git (Gitflow adaptado)

> **Objetivo:** que cualquier integrante pueda ver qué rama se entrega, dónde se
> integra el trabajo nuevo y cómo volver a una versión estable si algo falla.

## 1. Ramas permanentes

| Rama | Rol | Estado actual |
| --- | --- | --- |
| `master` | Producción / entrega estable. Solo recibe merges desde `release/*` o `hotfix/*`. | `v2.0` (entrega anterior). |
| `develop` | Integración del trabajo en curso. | Creada desde `v3.1`; recibe `feature/*`. |

Se mantiene el nombre `master` (en vez de `main`) para no romper los tags y la
entrega anterior. Cumple el mismo rol que `main` en Gitflow.

## 2. Ramas temporales

| Prefijo | Nace de | Vuelve a | Uso |
| --- | --- | --- | --- |
| `feature/<tema>` | `develop` | `develop` | Trabajo nuevo (p. ej. `feature/eva3-backend`). |
| `release/<version>` | `develop` | `master` + `develop` | Estabilización y pruebas finales. |
| `hotfix/<tema>` | `master` | `master` + `develop` | Corrección urgente de una entrega. |

### Ramas de versiones anteriores

`v3` y `v3.1` se conservan como ramas de entrega inmutables. No se les hace
push directo; cualquier corrección se hace en una rama `hotfix/*` y, si aplica,
se etiqueta.

## 3. Tags

| Tag | Commit | Significado |
| --- | --- | --- |
| `v1.0` | Inicial | Estado auditado. |
| `v2.0` | `master` | MVP demo (1.7.0). |
| `v3.0` | `v3` | Hilt y red centralizada (1.8.0). |
| `v3.1` | `v3.1` | Flow, Retrofit y tests de ViewModel (1.8.1). |
| `v4.0-eva3` | pendiente | Backend Spring Boot + contrato compartido con la web. |

Los tags se crean solo cuando la rama pasa compilación, pruebas y cobertura.

## 4. Flujo de una feature

```bash
git switch develop
git pull origin develop
git switch -c feature/eva3-backend

# ... trabajo y commits pequeños ...

./gradlew :app:testDebugUnitTest
./gradlew :app:jacocoDebugUnitTestReport
(cd backend && ./gradlew test)

git switch develop
git merge --no-ff feature/eva3-backend
git push origin develop
```

## 5. Flujo de release

```bash
git switch develop
git switch -c release/eva3
# pruebas finales y ajustes de documentación
git switch master
git merge --no-ff release/eva3
git tag -a v4.0-eva3 -m "Prueba 3: backend Spring Boot y contrato compartido"
git switch develop
git merge --no-ff release/eva3
git push origin master develop --tags
```

## 6. Recuperación si una actualización falla

La entrega anterior está protegida por tag y rama:

```bash
git fetch --tags
git switch v3.1          # o: git switch -c rescate v3.1
git log --oneline -1     # debe mostrar de34c85
```

El tag `v3.1` también está publicado en `origin`. Para volver a publicar desde
él:

```bash
git switch master
git reset --hard v3.1
```

## 7. Reglas de commit

- Un commit por cambio lógico; mensaje en español con prefijo: `feat:`, `fix:`,
  `docs:`, `test:`, `refactor:`, `chore:`.
- No se commitean `local.properties`, `.env`, credenciales ni APKs.
- Antes de cada merge: compilar, probar y actualizar `docs/CAMBIOS.md` y
  `docs/REGISTRO.md`.
