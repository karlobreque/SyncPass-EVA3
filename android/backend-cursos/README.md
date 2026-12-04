# Backend `cursos-api` (el que corre en la EC2)

> **Qué es:** el backend Spring Boot que **está desplegado en la EC2** y que
> consume la web de Vercel y la app Android.
>
> **Paquete:** `com.duoc.cursos` · **Framework:** Spring Boot 4.1 + JPA/PostgreSQL
> + OAuth2 Resource Server (Cognito) · **Base:** Supabase `syncpass4.0`
> (ref `clxhnjoxszyzdhcjhxru`).

## Por qué vive aquí

Este proyecto estaba **fuera del monorepo** (en `D:\proye5.0-syncpass\fs2-api-main`),
sin control de versiones: los cambios se perdían en ese disco. A partir de
2026-12-04 el código queda versionado aquí como `android/backend-cursos/`.

| Carpeta | Qué es | Dónde se usa |
| --- | --- | --- |
| `android/backend-cursos/` | **Este**: el backend desplegado (JPA + Cognito + ntfy). | EC2 (`:8080`) detrás del API Gateway |
| `android/backend/` | Implementación alternativa del mismo contrato, con JDBC y perfil Supabase/H2. | Referencia y pruebas locales del repo |

Ambos implementan el mismo contrato `/api/supabase/...` que consumen
`web/src/lib/syncpassApi.ts` y la app Android, por eso son intercambiables
para la web y el móvil.

## Qué aporta frente a la implementación anterior

- **Responsables de proyectos y eventos** (`proyecto_responsable` y
  `evento_responsable`): sin esto, un proyecto o evento creado desde la web o
  desde el móvil quedaba "sin responsables" y el panel del voluntario no lo
  mostraba.
- `Proyecto.docentes` / `Proyecto.voluntarios` y `Evento.responsables` con el
  contrato `{id_usuario, nombre, correo, rol}`.
- La API acepta `docentes_ids` y `voluntarios_ids` al crear o actualizar; un
  evento sin responsables **hereda los de su proyecto** y un proyecto sin ids
  deja al coordinador como docente responsable.
- Seguridad con Cognito (OAuth2 Resource Server), CORS configurable,
  notificaciones por ntfy y login propio en `/api/auth/login`.

## Ejecutar en local

```bash
cd android/backend-cursos
cp .env.example .env      # completar con los valores reales (nunca versionar)
./gradlew bootRun
curl http://localhost:8080/api/health
```

Variables necesarias: `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`,
`AWS_COGNITO_*` y `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI`
(detalle en [`DESPLIEGUE_EC2.md`](DESPLIEGUE_EC2.md) y `docs/ENVS.md`).

## Desplegar en la EC2

```bash
./gradlew clean bootJar
scp -i miclaveweb.pem build/libs/cursos-0.0.1-SNAPSHOT.jar \
  ec2-user@<ip-ec2>:/home/ec2-user/cursos-0.0.1-SNAPSHOT.jar.new
```

En el servidor: backup del jar anterior, swap, reinicio y verificación del
health. El procedimiento completo está en
[`DESPLIEGUE_EC2.md`](DESPLIEGUE_EC2.md) y en los scripts `deploy_ec2.sh` /
`deploy_ec2.ps1`.

## Reglas

- **Nunca** versionar `.env`, `*.pem` ni tokens: el `.gitignore` de esta
  carpeta ya los excluye.
- Las tablas se crean solas (`spring.jpa.hibernate.ddl-auto: update`).
- La migración de datos de Supabase se aplica a mano desde el SQL Editor.
