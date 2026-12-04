# Documentación compartida

Documentos que aplican a **Android y Web** por igual. No reemplazan la
documentación obligatoria de cada proyecto: `ARQUITECTURA.md` y `ALCANCE.md`
siguen dentro de `android/docs/` y `web/docs/`.

| Documento | Contenido |
| --- | --- |
| [PROBLEMATICA.md](PROBLEMATICA.md) | Contexto, problema, actores y propuesta de valor. |
| [RUBRICA_EVA3.md](RUBRICA_EVA3.md) | Rúbrica de la Prueba 3. |
| [EVIDENCIAS_DESPLIEGUE.md](EVIDENCIAS_DESPLIEGUE.md) | Runbook y checklist para evidenciar EC2, API Gateway y Supabase. |
| [PENDIENTES.md](PENDIENTES.md) | Registro central de pendientes del proyecto, priorizados y con criterio de cierre. |
| [USO_IA.md](USO_IA.md) | Uso controlado de IA, controles y auditoría de coherencia documental. |
| [REGISTRO-SESION-2026-12-04.md](REGISTRO-SESION-2026-12-04.md) | Registro de la sesión: evento de la web visible en Android, despliegue en Vercel y EC2 y E2E con docente y voluntario. |
| [evidencias/](evidencias/) | Capturas y salidas de EC2, API Gateway, Supabase, cobertura y Android 1.11.0. |


## Credenciales

Por seguridad, las cuentas y contraseñas **no se versionan**. El responsable
las entrega por canal privado.

En el entorno local existe `docs/comun/CREDENCIALES.md`, incluido en
`.gitignore`; no debe subirse al repositorio.

## Otros recursos compartidos

- [Mockups](../../mockups/index.html)
- [Trazabilidad de mockups](../../mockups/MOCKUPS.md)
- [Gitflow del monorepositorio](../GITFLOW.md)
- [Guías del curso](../guias/README.md)

## Qué NO se comparte

- `ARQUITECTURA.md`: Android y Web tienen C4 y contenedores distintos.
- `ALCANCE.md`: Android es offline-first; la Web es online.
- `REQUISITOS.md`: los RF son comunes, pero los RNF cambian por plataforma.
- `TECNOLOGIAS.md`, `MAP.md`, `REGISTRO.md` y `CAMBIOS.md`: propios de cada proyecto.
