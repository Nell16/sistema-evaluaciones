# bfa-be-38: razonamiento persistido y compatibilidad de reglas

fecha: 28 de noviembre de 2026. tarea: bfa-be-38, cu-1k5fzqb0fu5.

## cambio verificable

- el lector incorpora únicamente r1/r2 de bloques de selección cerrados, con la clave aprobada de la versión aplicada.
- el calificador existente cuenta aciertos, errores y omisiones. la nueva validación rechaza opciones ajenas a una pregunta y catálogos ambiguos.
- e8 persiste r1/r2 y el compuesto rt; conserva el resultado pendiente de validación y la consulta del sujeto sin puntajes privados.
- e11 resuelve la implementación del registro aprobado: `bfa-verbal-v1` conserva únicamente verbal; `bfa-verbal-razonamiento-v2` añade r1/r2. no se activan familias por el simple hecho de existir un dato.
- no se crea ninguna regla aprobada automáticamente, ni migración ni baremo. una implementación desconocida o una selección ambigua se rechazan.

## pruebas y límites

sobre el código `02a8dedc344e141260473a256360903e3352b4d5`: `mvn -f backend/pom.xml verify` terminó correctamente con 601 pruebas, cero fallos, errores y omitidas. base nueva `bfa_razonamiento_final28`, utf8 y migraciones flyway completas. el commit posterior modifica exclusivamente este informe.

frontend: lint, format:check, typecheck, 150 pruebas y build correctos; dependencias reutilizadas después de comparar package.json y package-lock.json sin diferencias. no hubo cambios de interfaz en esta entrega.

catálogo, preguntas, respuestas, claves y evidencias completamente ficticias. el caso persistido inicia sesión por e14 y finaliza por e8; r1=1, r2=1 y rt=2. la revisión verbal conserva rt no calculable; la ampliada conserva rt=2 sin percentil cuando falta baremo compatible.

el caso de clave incompleta verifica rechazo al preparar el cálculo desde postgres. usa una transacción de prueba y no se presenta como prueba independiente de rollback por http. la concurrencia y rollback reales de publicación siguen cubiertos por `PublicacionBfaConcurrenciaIntegrationTest` en la cadena anterior.

la selección del registro se prueba en postgres: ambas implementaciones conocidas pueden elegirse explícitamente; dos aprobadas sin versión pedida son ambiguas; una implementación desconocida no se selecciona ni permite guardar una revisión.

el entorno local usa java 17 y postgresql 16 en una base utf8 creada desde template0. ci usa postgresql 17; ese resultado debe verificarse por separado sobre cada sha publicado. no se certifica una url desplegada mediante las pruebas locales.

## contraste con el repositorio de referencia

referencia inspeccionada: [proyecto-final-bfa, revisión 5b10190](https://github.com/Nell16/proyecto-final-BFA/tree/5b10190ef86dd9e5d769f76ec735b27eb1c51dd6). se examinó el código y la documentación; no se ejecutó su despliegue. no se copiaron materiales de pruebas reales.

su guion documenta sesiones, administración, revisión y reportes. también declara pendientes la exportación pdf/excel/csv y la restauración real de respaldos. la presencia de rutas y una cifra de avance en documentación no constituyen aceptación funcional.

para considerar nuestra entrega terminada se requiere evidencia de funcionamiento, no una comparación por cantidad de líneas o commits:

| criterio | evidencia disponible | pendiente |
| --- | --- | --- |
| cálculo desde respuestas | e8 con clave privada y r1/r2 persistidos | integrar la cadena y probar el sha desplegado |
| compatibilidad histórica | v1 excluye razonamiento; v2 lo habilita expresamente | aprobación documental del registro que se vaya a usar |
| resultados publicados | revisión, audiencia y snapshot común en #221–#229 | revisión independiente y testing del flujo completo |
| interfaz real | servicios de evaluación y resultados con `VITE_USAR_MOCKS=false` | aceptación navegador contra api real para cada pantalla |
| normas y otras familias | faltantes conservados como no calculables | reglas y fuentes aprobadas para familias pendientes |
| operación | migraciones y pruebas sobre base vacía | evidencia de despliegue, respaldo y restauración según alcance acordado |

## integración

orden: #229, validación de selección, selección por implementación y lector de razonamiento. fusionar cada base primero, incorporar main y retargetear la siguiente entrega a main. las migraciones comunes pertenecen a la cadena anterior y no deben duplicarse. conservar la revisión independiente y testing-ok exigidos por la tarea.
