# sistema integrado de evaluaciones

aplicación de evaluaciones con backend spring boot, frontend react y base de datos postgresql. el repositorio incluye autenticación, permisos, sujetos, períodos, versiones de formularios, ejecución de evaluaciones y consulta autorizada de resultados.

## estado verificable

el código integrado en `main` es la referencia de funcionalidad disponible. un contrato en openapi, una pantalla de vista previa o un pr abierto no certifican una función terminada ni desplegada.

| área | implementación integrada | límite de aceptación |
| --- | --- | --- |
| acceso | registro, sesión bearer, recuperación y autorización | configurar el entorno y validar permisos con cuentas ficticias |
| administración | sujetos, períodos, catálogo y versiones de formularios | publicar únicamente contenido autorizado y validado |
| evaluaciones | creación, inicio, bloques y persistencia de respuestas | verificar cada familia y sus dependencias en el contrato |
| resultados | consulta e9 con audiencia y revisión publicada | no equivale a cálculo completo ni a validación clínica |
| integración bfa | contratos, calificadores y pruebas por capas | e8 y revisión e10–e12 tienen entregas pendientes de integración; consultar sus prs |

no se distribuyen baremos oficiales ni reactivos reales. una puntuación sin datos o reglas aprobadas debe conservar su condición de no calculable. las vistas con datos simulados no sustituyen las pruebas contra la api real.

## tecnologías

- backend: java 17, spring boot 3.5.16 y maven.
- frontend: react, typescript, vite y node.js 22.12 o posterior.
- datos: postgresql 17 y migraciones flyway en `database/migrations/`.
- calidad: junit, pruebas de integración con postgres, vitest, eslint, prettier y spotless.

## estructura

| ruta | propósito |
| --- | --- |
| `backend/` | dominio, casos de uso, controladores, persistencia y pruebas java |
| `frontend/` | pantallas, servicios de api y pruebas de componentes y servicios |
| `database/migrations/` | esquema sql versionado que instala flyway |
| `docs/api/openapi.yaml` | contrato de api acordado |
| `docs/pruebas/` | casos y plan de pruebas |
| `docs/evidencias/` | evidencias con alcance y limitaciones de cada entrega |
| `.github/` | flujos de ci, reglas y plantillas de revisión |
| `compose.yaml` | postgres local con volumen persistente |
| `.env.example` | variables de desarrollo sin credenciales de producción |

## ejecutar en desarrollo

desde la raíz, con java 17, maven, node.js y docker instalados:

```bash
cp .env.example .env
set -a
source .env
set +a
docker compose up -d db
mvn -f backend/pom.xml spring-boot:run
```

el backend escucha en `http://localhost:8080`; flyway instala las migraciones y jpa valida el esquema. el archivo `.env` no se carga automáticamente al ejecutar maven: las variables deben estar exportadas en esa terminal. nunca apuntar las pruebas a una base de datos de producción.

en otra terminal:

```bash
cd frontend
npm ci
npm run dev
```

vite sirve el frontend en `http://localhost:5173` y envía `/api` al backend en el puerto 8080. para consumir la api real, configurar `VITE_USAR_MOCKS=false` y reiniciar vite. las vistas de demostración siguen siendo evidencia de interfaz, no de integración.

## verificar cambios

con postgres de pruebas disponible y sus variables exportadas:

```bash
mvn -f backend/pom.xml verify
cd frontend
npm ci
npm run lint
npm run format:check
npm run typecheck
npm test
npm run build
```

las pruebas de postgres requieren una base desechable. ci valida reglas del repositorio, backend y frontend; la aceptación funcional requiere además evidencia sobre el sha final y revisión independiente.

## Formato de código

El CI revisa el formato, no las personas: `mvn verify` incluye `spotless:check` (Google Java Format, estilo AOSP) y el CI de frontend corre ESLint y Prettier. Para aplicar el formato antes de subir un PR:

```bash
mvn -f backend/pom.xml spotless:apply
cd frontend && npm run format
```

## Trabajo por ramas y revisión de Pull Requests

**Regla de colaboración:** cada integrante trabaja en **su propia rama de desarrollo**, creada a partir de `main`. **Nadie debe realizar commits ni hacer push directamente a `main`**, incluida la coordinación del proyecto. La rama `main` se reserva para versiones revisadas e integradas.

1. **Crear una rama personal por tarea o issue.** Partir de la versión actual de `main` y usar un nombre descriptivo, por ejemplo `feature/nelson-GEN-01-BE`, `fix/ana-BUG-03` o `docs/luis-DOC-03` (formato `tipo/nombre-<código de tarea>`; el CI lo exige). Si un integrante trabaja en otra tarea, abre otra rama.
2. **Trabajar y publicar solo en esa rama.** Realizar allí los commits y subirlos a GitHub. No trabajar directamente sobre `main`.
3. **Solicitar integración mediante un Pull Request (PR).** Crear un PR desde la rama de trabajo hacia `main`, con el código de la tarea de ClickUp en el título (`[GEN-01-BE] …`), la línea `Tarea ClickUp: <código> · CU-<id>` en la descripción (sin `[estado]` por defecto; ese sufijo modifica el estado de ClickUp) y explicando qué cambió y cómo se verificó.
4. **Revisión exclusiva del proceso de integración.** El **equipo de integración** es responsable de revisar los PRs dirigidos a `main`, pedir correcciones y comprobar la coherencia entre backend, frontend, base de datos y documentación.
5. **Verificar antes de fusionar.** El PR debe obtener la aprobación requerida, resolver los comentarios pendientes y pasar las comprobaciones automáticas disponibles (el check `ci-ok`, que agrupa reglas, backend y frontend). El equipo de integración realiza la fusión cuando todo esté conforme.
6. **Sin acceso directo ni excepciones informales.** No se aceptan pushes directos, force-push ni eliminación de `main`; todo cambio debe ser trazable a un PR revisado.

**Protección técnica (vigente):** la ruleset de `main` exige abrir PR, actualizar la rama frente a `main`, obtener al menos una aprobación válida de CODEOWNERS, resolver las conversaciones y superar el check obligatorio `ci-ok`. Solo está permitida la fusión **Squash and merge**; se prohíben force-pushes y eliminación de `main`. La lista de CODEOWNERS es rotativa: los usuarios pendientes de aceptar su invitación no cuentan como revisores hasta tener permiso de escritura.

Más detalles en [CONTRIBUTING.md](CONTRIBUTING.md) y [flujo de equipos](docs/equipos/FLUJO.md).

## Vinculación GitHub–ClickUp

El repositorio `Nell16/sistema-evaluaciones` se conecta con el espacio `Sistema_tests` de ClickUp. **Cada PR debe incluir el código de tarea y su identificador real de ClickUp**, que puede copiarse desde la tarea. El formato sin cambio de estado es:

```text
Tarea ClickUp: INT-01-CU · CU-86bcvajad
```

Este formato permite enlazar la actividad a la tarea. **No añadir** `[in review]`, `[done]` ni otro sufijo entre corchetes a menos que la coordinación haya autorizado explícitamente cambiar el estado de ClickUp. La integración puede interpretar `CU-ID[estado]` como una instrucción de cambio de estado.

No usar directamente el nombre de rama automático de ClickUp sin comprobarlo: la validación de CI exige `tipo/nombre-CODIGO`, con título de PR `[CODIGO] Descripción`. La vinculación se hace mediante el ID en la descripción; no es necesario incluirlo en la rama.

Consultar la [guía operativa de GitHub y ClickUp](docs/equipos/CONFIGURACION-GITHUB.md). La fusión de un PR a `main` puede desencadenar un **despliegue automático** al VPS: no fusionar PRs de prueba sin acuerdo con Integración y el administrador del servidor.

## Antes de comenzar funcionalidades

1. Revisar requisitos y aprobaciones en `docs/requisitos/` y `docs/casos-de-uso/`.
2. Acordar el modelo de datos en `docs/modelo-datos/` antes de crear migraciones SQL.
3. Acordar los contratos en `docs/api/` antes de programar controladores o consumo de API.
4. Seguir `docs/equipos/FLUJO.md` y `CONTRIBUTING.md` para ramas, issues, revisión y traspasos.
5. No subir datos personales ni pruebas psicológicas reales. Ver `SECURITY.md`.

los cinco tipos de evaluación del plan tienen avances distintos. comprobar su implementación y evidencia por módulo antes de declararlos completos; los documentos y diagramas describen el alcance acordado, no una certificación de entrega.
