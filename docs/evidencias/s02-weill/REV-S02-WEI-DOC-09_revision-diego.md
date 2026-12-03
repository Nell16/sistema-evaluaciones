# REV-S02-WEI-DOC-09 — Revisión cruzada independiente

| Campo | Valor |
| --- | --- |
| Documento revisado | S02-WEI-DOC-09 · Contratos API REST específicos de Weill · BORRADOR v02 (24/11/2026, Ivan Chavarría) |
| Versión revisada | https://docs.google.com/document/d/1ibpisceSEzyksY-psPy6g2zhRJIn_VdJQb4MrYAy2Yo/edit |
| Revisor | Diego Martínez (la tarea es de Diego, Javier y Samuel; el aporte de este archivo es de Diego) |
| Fecha | 26/11/2026 |
| Contraste hecho con | `docs/api/openapi.yaml` de `main` de Nell16/sistema-evaluaciones (consultado el 26/11/2026) |
| **Dictamen** | **CON OBSERVACIONES** (2 altas, 3 medias, 2 bajas). Sin autoaprobación: la aprobación final corresponde a la validación independiente (DOC-19) y a Backend e Integración. |

## 1. Alcance de la revisión

Se revisó el texto completo de la v02 (secciones 1 a 8 e historial). Las afirmaciones de la sección 8 sobre operaciones, esquemas y códigos se comprobaron una a una contra `openapi.yaml`. **No** se verificó contra el contenido de DOC-02 v04 ni DOC-06 v03 (borradores que no se tuvieron a la vista) ni contra el texto de DOC-05 en Drive.

## 2. Checklist

| Criterio | Resultado |
| --- | --- |
| Numeración E1–E31 y E24–E31 correcta | Cumple (E24 instrucciones; E25 a E31 versión, configuración, pregunta, opciones, clave, baremo, publicar) |
| Sin claves, reactivos ni valores reales de baremo | Cumple; el ejemplo de E9 está marcado como ficticio |
| Weill reutiliza operaciones comunes sin rutas propias | Cumple (coherente con el contrato) |
| Brechas B-2, B-4 y B-5 | Confirmadas en el contrato |
| B-1 | Cumple en lo esencial, con una imprecisión (H-05) |
| B-6 | **Incorrecta en parte** (H-02) |
| Brechas completas | **Falta una brecha importante** (H-01) |
| Coherencia interna del documento | **No cumple** (H-04) |
| Fuentes de los valores de estado | **Sin respaldo en el contrato** (H-03) |
| Trazabilidad a RF | Cumple (WEI-RF citados por operación) |

## 3. Hallazgos

| Id | Severidad | Hallazgo | Evidencia | Responsable | Corrección propuesta |
| --- | --- | --- | --- | --- | --- |
| H-01 | Alta | **Falta una brecha:** sin límite de tiempo (H-01 de Psicología) no hay forma de cerrar la subprueba. El contrato solo cierra una subprueba ACTIVA por vencimiento de `finLimite`; E8 responde 409 `SUBPRUEBAS_PENDIENTES` si hay una ACTIVA sin vencer, y no existe operación para cerrar una subprueba. Con `tiempoLimiteSegundos` nulo, `WEI-A` nunca vence y E8 nunca podría finalizar. B-1 pide aceptar nulo en E26/E5/E6, pero no menciona esta consecuencia. | E8: descripción y 409; estado CERRADA y `cerradaEn` solo «para cierre por vencimiento»; ausencia de operación de cierre | Ivan, Backend | Agregar B-7: definir cómo se cierra una subprueba sin límite (operación de cierre, o que E8 cierre la subprueba ACTIVA cuando no hay límite) |
| H-02 | Alta | **B-6 es incorrecta en parte.** El documento dice que E28 solo acepta letra y texto. E28 usa `OpcionVersionadaRequest`, que **sí acepta `recursoRef`** (imagen) por opción; exige `letra` y al menos `texto` o `recursoRef`. E6 ya devuelve `opciones[].recursoUrl`. `OpcionRespuesta` (letra, texto) es otro esquema. Lo que sí queda es la observación de nombres de BFA. | `OpcionVersionadaRequest` (anyOf texto/recursoRef) y `PreguntasSubpruebaResponse.opciones.recursoUrl` | Ivan | Reescribir B-6: retirar la parte de imagen por opción (o convertirla en «confirmar con Backend que `recursoRef` sirve para opciones»); dejar solo la de nombres BFA (`CONFIGURAR_BFA`, `EntradaClaveBFA`, `BaremoBFA`, `RangoBaremoBFA`, confirmados en el contrato) |
| H-03 | Media | Los valores `NO_APLICA`, `CONVERTIDO`, `SIN_COINCIDENCIA`, `SIN_BAREMO_VALIDADO` y `CALCULADO` aparecen como si fueran del contrato. En `openapi.yaml`, `estadoNormativo` y `estadoCalculo` son `string` sin lista de valores, y esos nombres no figuran. | `ResultadoResponse.factores`; búsqueda de los valores en el archivo, sin coincidencias | Ivan | Citar la fuente exacta (DOC-05 o Documento general) o marcarlos como **propuesta** |
| H-04 | Media | **Incoherencia interna.** Las secciones 2 a 7 no se actualizaron: la sección 2 dice no usar el OpenAPI local y la sección 8 lo toma como base; la matriz de la sección 3 cita `E25` como catálogo (GEN-07) y 8.1 usa E25 como «crear versión»; «Bloqueado por DOC-06» y los criterios de la sección 7 siguen sin marcar; «Fuentes consultadas» solo lista DOC-02 v03, aunque la sección 8 usa DOC-02 v04 y DOC-06 v03. | Texto del documento, secciones 2, 3, 7, 8 y control del documento | Ivan, Fernando | Actualizar o tachar las secciones 2 a 7 según lo resuelto en 8; actualizar «Fuentes consultadas»; confirmar que la contradicción entre `openapi.yaml` y `DOC-05-API.md` se resolvió |
| H-05 | Media | **B-1 impreciso.** `finLimite` y `segundosRestantes` no son obligatorios en el esquema (no hay `required`); son no nulos. Tampoco `tiempoLimiteSegundos` es obligatorio en E26: omitirlo podría ya significar «sin límite». Hay que confirmarlo con Backend antes de pedir cambio de contrato. | `SubpruebaActivaResponse`, `ConfiguracionSubpruebaRequest` (sin `required` en ambos) | Ivan, Backend | Reformular B-1: «no nulos; falta definir qué significa omitir el límite» |
| H-06 | Baja | «Los omitidos valen 0 (H-09)»: para selección el contrato no dice cómo se tratan; solo indica que no se convierten faltantes en cero por decisiones FV o insumos. Depende de DOC-02 v04 (borrador). | Descripción de E8 | Ivan, Psicología | Marcarlo como propuesta pendiente de H-09 y pedir a Backend que lo confirme |
| H-07 | Baja | El código `WEI-A` es de tipo string y funcionaría, pero la descripción del parámetro lista solo códigos de BFA. | `parameters.CodigoSubprueba` | Backend | Pedir actualizar la lista de códigos o aclarar que es abierta |

## 4. Puntos confirmados

- E24 a E31 y su numeración coinciden con el contrato.
- B-2 (`poblacionReferencia` es texto libre), B-4 (no existe `permitirRetroceso`) y B-5 (no hay `ci` ni `categoria` en factores) están confirmadas.
- E30 responde 422 `BAREMO_INVALIDO` con «rangos superpuestos o incompletos». `BaremoRequest` ya admite `estadoCelda` SIN_DATO y `valorOriginal`, lo que respalda la salida propuesta en B-3.
- E7 responde 422 `RESPUESTA_INVALIDA` si la opción no pertenece a la pregunta.
- La fórmula «lámina = techo(numeroVisible / 12)» coincide con la usada en el prototipo de DOC-10.

## 5. No verificado

- La afirmación de B-3 de que las columnas de 7 y 9 años no son monótonas: depende de la tabla de baremos de DOC-06, que no se tuvo a la vista.
- El 422 de E31 «sin clave o configuración completa».
- Los contenidos de DOC-02 v04, DOC-06 v03 y DOC-05 en Drive.

## 6. Siguiente paso

Que los autores apliquen H-01 a H-05 y publiquen la v03. La revisión pasa a «comprobar correcciones»; el resultado final (APROBADO, CON OBSERVACIONES o BLOQUEADO) se registra después, con fecha y revisores.
