# S02-WEI-DOC-10 — Prototipos de interfaz y flujos de usuario (Weill)

| Campo | Valor |
| --- | --- |
| Código | S02-WEI-DOC-10 · versión v01 (borrador para revisión) |
| Fecha | 24/11/2026 |
| Autor | Diego Martínez (equipo: Javier Espinoza, Samuel Chavarría) |
| Archivos | Este documento; lienzo de wireframes editable `S02-WEI-DOC-10_wireframes-editables_v01.zip` (7 láminas `.dc.html`); prototipo React en la rama `diego-wei-ui-prototipo` del fork `DiegoMartinezdmc/sistema-evaluaciones`, ruta `/weill/prototipo` |
| Revisión funcional y técnica | **Pendiente** (REV-S02-WEI-DOC-10). No se autoaprueba. |

## 1. Alcance

Wireframes de **baja fidelidad** de las pantallas del flujo de Weill: instrucciones, inicio, reactivos, progreso, validaciones, cierre, resultados según permisos, administración de la edición, y estados de carga, error y reanudación. No contienen texto oficial, claves, baremos ni contenido psicométrico. Donde una decisión sigue abierta, la pantalla muestra una variante condicionada y lo indica.

Estructura del instrumento usada en los ejemplos (borrador DOC-02 v03, vía DOC-07): Forma A con 5 láminas, 12 posiciones por lámina y 8 opciones por reactivo, de selección única (60 reactivos). Cuando se apruebe DOC-05, estas cifras deben salir de la edición publicada y no del código.

## 2. Mapa de navegación

```mermaid
flowchart LR
  A["Acceso y rol<br/>(núcleo común)"] --> W02["W02 Inicio de aplicación<br/>RF 003, 004"]
  W02 --> W01["W01 Instrucciones y práctica<br/>RF 002 · H-10"]
  W01 --> W03["W03 Reactivo (láminas 1 a 5)<br/>RF 005–009"]
  W03 --> W05["W05 Cierre y omitidos<br/>RF 010 · H-09"]
  W03 <-->|"interrupción y reanudación"| W04["W04 Estados: carga, error, reanudación<br/>RF 008 · DEC-05"]
  W05 --> W06["W06 Resultados según permisos<br/>RF 011–014"]
  W07["W07 Administración de la edición<br/>RF 001, 013"] --> P["Edición PUBLICADA"]
  P -->|"habilita nuevas aplicaciones"| W02
```

Lectura del mapa:
- El flujo principal sigue DOC-04: preparar, iniciar, responder y cerrar.
- Solo roles autorizados llegan a W07 y W06 (vista del profesional). El sujeto ve únicamente el resultado publicado.
- Ninguna pantalla muestra clave, baremos ni respuestas correctas.
- Pausa, temporizador, retroceso y omitidos no se dibujan como funciones fijas: son variantes condicionadas a DEC-01, 04, 07, 08 y 09.

## 3. Tabla pantalla–RF

Estado de cada RF según el catálogo de DOC-02 v03, tal como lo recoge DOC-07. DOC-02 v04 registra respuestas del docente (21/11) a H-01, H-03, H-05 y H-09 pero sigue en revisión: actualizar esta columna cuando se apruebe.

| WEI-RF | Necesidad | Pantalla | Qué cubre el prototipo | Estado del RF |
| --- | --- | --- | --- | --- |
| 001 | Catalogar la Forma A | W07 Administración | Lista de ediciones, estados BORRADOR, PUBLICADA y RETIRADA, publicar con condiciones | Confirmado |
| 002 | Instrucciones y práctica | W01 Instrucciones | Zona de texto y práctica con marcador; no se redacta contenido oficial | Pendiente H-10 |
| 003 | Iniciar aplicación | W02 Inicio | Sujeto, periodo activo, edición, edad y escolaridad; recuperar el mismo intento | Confirmado |
| 004 | Determinar grupo | W02 Inicio; W06 Resultados | Grupo «indeterminado» visible; corrección profesional auditada | Pendiente H-06 |
| 005 | Presentar reactivos | W03 Reactivo | Recurso visual, opciones y selección previa | Confirmado |
| 006 | Navegar | W03 Reactivo | Siguiente siempre; Anterior solo si permitirRetroceso | Pendiente H-08 |
| 007 | Capturar selección | W03 Reactivo | Selección única con radio y etiqueta; una opción por reactivo | Confirmado |
| 008 | Guardar y recuperar | W03; W04 Estados | Indicador de guardado, error de guardado y recuperación del avance | Confirmado |
| 009 | Controlar tiempo | W03; W04 Estados | Temporizador solo con límite autorizado; vencimiento fijado por el servidor | Pendiente H-01 |
| 010 | Finalizar | W05 Cierre | Resumen, aviso de reactivos sin selección y cierre idempotente | Pendiente H-09 |
| 011 | Puntaje directo | W06 Resultados | Subtotales por lámina; vacío significa sin cálculo | Pendiente H-05 |
| 012 | Interpretación | W06 Resultados | Percentil, categoría y grupo cuando existan reglas aprobadas | Pendiente H-02/03/04 |
| 013 | Versionar insumos | W07; W06 | Edición versionada; recalcular y ver historial de revisiones | Confirmado |
| 014 | Consultar y publicar | W06 Resultados | Validar y publicar; el sujeto ve solo lo publicado; auditoría | Confirmado |

Flujos alternos cubiertos (DOC-04):
- EXC-03 (sin aplicación autorizada) y EXC-05 (fuera de periodo): W02 bloquea el inicio.
- EXC-06 a EXC-08 (corte, cierre del navegador, caída del servidor): W04.
- EXC-10 (fin del tiempo) y EXC-11 (repetir una aplicación): sin pantalla propia mientras DEC-01 y DEC-03 sigan abiertas.

## 4. Notas de interacción y validación por pantalla

**W02 Inicio (RF 003, 004)**
- Campos: sujeto registrado, periodo activo, edición publicada (solo lectura), edad calculada, escolaridad. Grupo de referencia: «Indeterminado · H-06 pendiente».
- Validaciones: sin periodo activo no se inicia; sin fecha de nacimiento no se calcula la edad; repetir el inicio recupera el mismo intento autorizado.
- El catálogo de escolaridad se confirma con el responsable del expediente.

**W01 Instrucciones (RF 002, H-10)**
- Se muestra antes del primer ítem (WEI-REG-010). Texto oficial y ejemplo de práctica: los entrega Psicología; no se redactan aquí. La práctica queda fuera del cálculo.
- No se publica la edición con instrucciones provisionales o sin respaldo. «Comenzar» no activa por sí solo ningún temporizador (H-01).

**W03 Reactivo (RF 005–009)**
- Selección única; cambiarla actualiza la misma fila de respuesta (DOC-07, P04). Cada selección se guarda en el servidor y la pantalla lo confirma (WEI-REG-014).
- Sin pistas: nunca se muestra la clave ni si la opción es correcta.
- «Anterior» solo si Psicología aprueba permitirRetroceso (H-08, DEC-08). No hay botón «omitir» hasta resolver H-09 (DEC-07).
- Sin reloj por defecto. Si se autoriza un límite (H-01), el servidor fija el vencimiento.
- Accesibilidad: opciones como botones de radio con etiqueta, orden de tabulación lógico, contraste suficiente y la selección no se indica solo con color.

**W04 Estados (RF 008)**
- Cargando: controles deshabilitados hasta cargar; el mensaje se anuncia a lectores de pantalla. No hay límite de espera definido (PAR-20 pendiente).
- Error al guardar: se conserva la selección anterior (RNF06); error con texto e icono, no solo color. «Seguir sin guardar» es una propuesta: se elimina si Desarrollo exige guardado antes de avanzar.
- Reanudación (DEC-05): si se puede reanudar, desde qué ítem y con qué autorización lo define Psicología. Las respuestas guardadas se conservan (WEI-REG-019).

**W05 Cierre (RF 010)**
- Qué dispara el cierre (envío, último ítem, tiempo o evaluador) está abierto (DEC-09). El cierre es idempotente. El evaluado ve solo un mensaje de cierre mientras DEC-15 siga abierta.
- DOC-02 v04 registra que el docente indicó que se puede entregar con omitidos que valen 0; falta confirmarlo en el documento aprobado.

**W06 Resultados (RF 011–014)**
- Vista del profesional validador. Vacío significa sin cálculo, no cero (DOC-07, P07). Percentil, categoría y grupo cuando existan reglas aprobadas (H-02 a H-06).
- Validar, recalcular y publicar dejan evento de auditoría con actor, motivo y revisión. La clave y los baremos no viajan en esta vista ni en la del sujeto.

**W07 Administración (RF 001, 013)**
- Roles: Coordinador de Psicología, Evaluador autorizado. Una edición publicada no se modifica. «Publicar» se habilita solo con estructura completa, recursos autorizados (DOC-01), evidencia de validación e instrucciones con respaldo (H-10). La clave y el baremo se cargan en otro paso (E29–E31, H-03 abierto).

## 5. Consistencia con los componentes React comunes

El prototipo en código (`/weill/prototipo`) reutiliza `TestScreen`, `AnswerOption` y `SaveStatus` de `frontend/src/components`. Muestra inicio, instrucciones, los 60 reactivos con «Lámina n de 5 · posición n de 12», y cierre, sin llamar a la API. **No** implementa W04, W06 ni W07. No se pudo ejecutar `typecheck`, `lint` ni `test` en esa rama; hay que correrlos antes de abrir el PR.

## 6. Pendientes y decisiones abiertas

H-01 (tiempo límite), H-02 a H-06 (reglas de interpretación y grupo), H-08 (retroceso), H-09 (omitidos), H-10 (instrucciones); DEC-01, 03, 05, 07, 08, 09 y 15. Falta contrastar con DOC-02 v04, DOC-05, DOC-08 y los componentes React comunes. Falta la revisión funcional y técnica independiente.

## 7. Fuentes

Texto de la tarea S02-WEI-DOC-10 en ClickUp; DOC-07 (modelo de datos y diccionario) y DOC-04 (casos de uso) en Drive; DOC-02 v03 (borrador) citado por DOC-07; `frontend/src/components` y `frontend/src/features/weill/README.md` del repositorio.
