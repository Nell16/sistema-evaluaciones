# Sistema Integrado de Evaluaciones

Aplicación web para **aplicar y calificar pruebas psicométricas** en la universidad. Hoy la aplicación en papel obliga a cronometrar a mano, transcribir respuestas y calificar con plantillas, con riesgo de errores y sin trazabilidad. El sistema registra a las personas evaluadas (sujetos) y los periodos, crea evaluaciones a partir de una versión publicada del test, controla el tiempo de cada subprueba, guarda las respuestas en PostgreSQL y calcula los resultados. El primer test implementado es el **BFA** (aptitudes); Weill, Thurstone, Allport y Orientación Vocacional están documentados como módulos futuros.

## URL de la API

| Entorno | URL | Uso |
| --- | --- | --- |
| main | http://85.239.244.233:8091 | Se redespliega con cada fusión a `main` |
| release | http://85.239.244.233:8092 | Versión congelada para la defensa (etiqueta `v0.N.0`) |

- **Swagger UI:** http://85.239.244.233:8091/swagger-ui/index.html (el selector muestra el contrato escrito y el generado desde el código)
- **Contrato OpenAPI:** [`docs/api/openapi.yaml`](docs/api/openapi.yaml) · [guía del contrato](docs/api/DOC-05-API.md)
- **Salud:** http://85.239.244.233:8091/actuator/health
- **Aplicación React:** la misma URL (`/`); Nginx sirve React y reenvía `/api` al backend, así que la interfaz consume la API desplegada.

Todas las rutas `/api/v1` exigen `Authorization: Bearer <token>` salvo E13 (registro), E14 (abrir sesión), E16 y E17 (recuperación). El token se obtiene con `POST /api/v1/auth/sesion`.

## Tecnologías

- **Backend:** Spring Boot 3.5 con Java 17, Maven, Spring Data JPA, Bean Validation y springdoc-openapi.
- **Base de datos:** PostgreSQL 17 con migraciones **Flyway** en [`database/migrations/`](database/migrations) (21 tablas).
- **Frontend:** React con TypeScript y Vite, React Router, Vitest.
- **Despliegue:** Docker Compose en un VPS (PostgreSQL + backend + Nginx) mediante GitHub Actions.

## Qué está implementado

| Área | Endpoints | Estado en `main` |
| --- | --- | --- |
| Acceso | E13 registro, E14 abrir sesión, E15 cerrar, E16–E17 recuperación | Backend y frontend |
| Catálogo | E1 tests, E2 detalle con subpruebas | Backend |
| Gestión | E18–E23 sujetos y periodos | Backend |
| Evaluación | E3 crear, E4 consultar, E22 listar | Backend y frontend (inicio y retoma) |
| Aplicación | E24 instrucciones, E5 iniciar subprueba, E6 preguntas, E7 respuestas, E8 finalizar | Backend; pantallas en revisión (#240) |
| Resultados | E9 resultados autorizados | Backend y frontend |
| Administración | E25–E29 versiones, configuración, preguntas, opciones y clave | Backend; pantallas en revisión (#239) |

E10–E12 (revisión de Fluidez Verbal), E30 (baremos) y E31 (publicar versión) están en el contrato, pero todavía no en `main`.

## Modelo de datos

- Diagrama entidad-relación: [`docs/diagramas/modelo-er.png`](docs/diagramas/modelo-er.png) (editable en [`modelo-er.drawio`](docs/diagramas/modelo-er.drawio)).
- Explicación de tablas, claves y relaciones: [`docs/modelo-datos/DOC-03-MODELO.md`](docs/modelo-datos/DOC-03-MODELO.md).
- Mapa endpoint → tablas: [`docs/evidencias/DOC-41/README.md`](docs/evidencias/DOC-41/README.md).

Núcleo: `test` → `subprueba`; `version_formulario` → `configuracion_subprueba` → `pregunta` → `opcion_respuesta`; `cuenta` → `cuenta_rol`, `sesion`; `sujeto`, `periodo`; `evaluacion` (sujeto + periodo + versión) → `evaluacion_subprueba` → `respuesta_evaluacion`; `resultado`, `evento_auditoria`. El permiso de una cuenta sobre un sujeto se guarda en `cuenta_sujeto_asignado`.

## Cuentas de demostración

Con el perfil `demo` (`SPRING_PROFILES_ACTIVE=demo`) el backend crea una cuenta ficticia por rol y carga un test BFA ficticio publicado. La contraseña sale de la variable `DEMO_PASSWORD` y no se guarda en el repositorio.

| Correo | Rol |
| --- | --- |
| `sujeto@ejemplo.test` | SUJETO |
| `academico@ejemplo.test` | ACADEMICO |
| `psicologo@ejemplo.test` | PSICOLOGO |
| `coordinador@ejemplo.test` | COORDINADOR |
| `decano@ejemplo.test` | DECANO |

Para crear una evaluación (E3) la cuenta necesita una fila en `cuenta_sujeto_asignado` que la vincule con el sujeto. No hay endpoint para asignar: la asignación la carga el administrador en la base (decisión en [`docs/arquitectura/decision-alcance-evaluaciones.md`](docs/arquitectura/decision-alcance-evaluaciones.md)).

## Ejecutar en local

Requisitos: Docker Desktop. Para desarrollar sin Docker: JDK 17, Maven 3.9, Node.js 22 y PostgreSQL 17.

### Opción A: todo con Docker (igual que el servidor)

```bash
cp deploy/local.env.example deploy/.env     # editar las contraseñas
docker compose -f deploy/compose.yaml --env-file deploy/.env up --build -d
```

Abre http://localhost:8091 (React), http://localhost:8091/swagger-ui/index.html y http://localhost:8091/actuator/health.

```bash
docker compose -f deploy/compose.yaml --env-file deploy/.env ps              # estado de los contenedores
docker compose -f deploy/compose.yaml --env-file deploy/.env logs -f backend # logs del backend (Flyway, peticiones, errores)
docker compose -f deploy/compose.yaml --env-file deploy/.env exec db psql -U evaluaciones -d evaluaciones
```

Dentro de `psql`: `\dt` lista las tablas, `\d evaluacion` muestra columnas y claves, y `SELECT * FROM flyway_schema_history;` muestra las migraciones aplicadas.

### Opción B: cada parte por separado (desarrollo)

1. `docker compose up -d db` desde la raíz (PostgreSQL en `localhost:5432`, valores de `.env.example`).
2. Backend: `SPRING_PROFILES_ACTIVE=demo DEMO_PASSWORD=<elige una> mvn -f backend/pom.xml spring-boot:run` (puerto 8080). Flyway crea las tablas al arrancar.
3. Frontend: `cd frontend`, `npm ci`, crear `frontend/.env.local` con `VITE_USAR_MOCKS=false` y ejecutar `npm run dev` (puerto 5173; Vite reenvía `/api` a 8080).

## Probar la solución

- **Postman:** importar [`tests/api/DEFENSA.postman_collection.json`](tests/api/DEFENSA.postman_collection.json) y el entorno [`tests/api/defensa.postman_environment.json`](tests/api/defensa.postman_environment.json). Poner la contraseña demo en el *current value* de `contrasena` y el id de un sujeto asignado al coordinador en `sujeto_asignado_id`, y ejecutar la colección en orden. Recorre salud, 400/401, login, catálogo, creación de periodo y sujeto (201, 409, 422, 403), creación y consulta de una evaluación (201, 409, 200, 404), permisos por rol y cierre de sesión (204). La colección completa por módulo está en [`tests/api/BFA.postman_collection.json`](tests/api/BFA.postman_collection.json). Detalles en [`tests/api/README.md`](tests/api/README.md).
- **Desde la línea de comandos:** `npx newman run tests/api/DEFENSA.postman_collection.json -e tests/api/defensa.postman_environment.json --env-var contrasena=<contraseña> --env-var sujeto_asignado_id=<id>`.
- **Pruebas automáticas:**

```bash
mvn -f backend/pom.xml verify      # pruebas unitarias e integración (necesita PostgreSQL) + formato
cd frontend
npm ci
npm run lint
npm run format:check
npm run typecheck
npm test
npm run build
```

GitHub Actions ejecuta estas comprobaciones en cada Pull Request (check `ci-ok`).

## Estructura

| Ruta | Contenido |
| --- | --- |
| `backend/` | API REST en capas: `controller`, `application`, `domain`, `infrastructure` |
| `frontend/` | Aplicación React por módulos en `src/features/` |
| `database/migrations/` | Migraciones Flyway versionadas |
| `deploy/` | Dockerfiles, Compose del servidor y configuración de Nginx |
| `docs/` | Requisitos, casos de uso, contrato de API, modelo de datos, diagramas y evidencias |
| `tests/api/` | Colecciones y entornos de Postman |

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
