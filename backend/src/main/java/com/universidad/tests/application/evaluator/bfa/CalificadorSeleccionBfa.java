package com.universidad.tests.application.evaluator.bfa;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Compara las respuestas de un bloque BFA de selección con su clave y cuenta aciertos, errores y
 * omisiones (preguntas sin contestar).
 *
 * <p>Sirve para R1, R2, N1-A, N1-B, N2-A y N2-B. No aplica fórmulas de factor (N1, N2, RT, NT): eso
 * corresponde a la consolidación. No consulta ni guarda datos.
 */
public final class CalificadorSeleccionBfa {

    /** Valida las referencias del catálogo aplicado antes de contar respuestas. */
    public ConteoBloqueBfa calificarConOpciones(
            Collection<RespuestaSeleccionBfa> respuestas,
            Map<Long, Long> clave,
            Collection<com.universidad.tests.domain.model.OpcionRespuesta> opciones) {
        Objects.requireNonNull(clave, "clave es obligatoria");
        Objects.requireNonNull(respuestas, "respuestas es obligatorio");
        Objects.requireNonNull(opciones, "opciones es obligatorio");
        Map<Long, java.util.Set<Long>> catalogo = new HashMap<>();
        java.util.Set<Long> ids = new java.util.HashSet<>();
        Map<Long, java.util.Set<String>> codigos = new HashMap<>();
        for (var opcion : opciones) {
            Objects.requireNonNull(opcion, "Una opción del catálogo es nula");
            if (opcion.getIdOpcion() == null
                    || !clave.containsKey(opcion.getIdPregunta())
                    || !ids.add(opcion.getIdOpcion())
                    || !codigos.computeIfAbsent(
                                    opcion.getIdPregunta(), k -> new java.util.HashSet<>())
                            .add(opcion.getCodigo())) {
                throw new IllegalArgumentException(
                        "El catálogo contiene opciones ajenas o duplicadas");
            }
            catalogo.computeIfAbsent(opcion.getIdPregunta(), k -> new java.util.HashSet<>())
                    .add(opcion.getIdOpcion());
        }
        for (var entrada : clave.entrySet()) {
            var permitidas = catalogo.get(entrada.getKey());
            if (permitidas == null
                    || entrada.getValue() == null
                    || !permitidas.contains(entrada.getValue()))
                throw new IllegalArgumentException("La clave no corresponde al catálogo aplicado");
        }
        for (var respuesta : respuestas) {
            Objects.requireNonNull(respuesta, "Una respuesta es nula");
            var permitidas = catalogo.get(respuesta.idPregunta());
            if (permitidas == null
                    || (respuesta.idOpcion() != null && !permitidas.contains(respuesta.idOpcion())))
                throw new IllegalArgumentException(
                        "La respuesta no pertenece a las opciones de su pregunta");
        }
        return calificar(respuestas, clave);
    }

    /**
     * Califica un bloque.
     *
     * @param respuestas respuestas registradas en el bloque
     * @param clave respuestas correctas del bloque: id de pregunta a id de opción correcta. Debe
     *     traer solo las preguntas de este bloque.
     * @return aciertos, errores y omisiones del bloque
     * @throws IllegalArgumentException si la clave está vacía, si hay una respuesta a una pregunta
     *     que no está en la clave o si una pregunta tiene más de una respuesta
     */
    public ConteoBloqueBfa calificar(
            Collection<RespuestaSeleccionBfa> respuestas, Map<Long, Long> clave) {
        Objects.requireNonNull(respuestas, "respuestas es obligatorio");
        Objects.requireNonNull(clave, "clave es obligatoria");
        if (clave.isEmpty()) {
            throw new IllegalArgumentException("La clave del bloque no tiene preguntas");
        }

        Map<Long, Long> opcionPorPregunta = new HashMap<>();
        for (RespuestaSeleccionBfa respuesta : respuestas) {
            Objects.requireNonNull(respuesta, "Una respuesta del bloque es nula");
            Long idPregunta = respuesta.idPregunta();
            if (!clave.containsKey(idPregunta)) {
                throw new IllegalArgumentException(
                        "La pregunta " + idPregunta + " no pertenece a la clave del bloque");
            }
            if (opcionPorPregunta.containsKey(idPregunta)) {
                throw new IllegalArgumentException(
                        "La pregunta " + idPregunta + " tiene más de una respuesta");
            }
            opcionPorPregunta.put(idPregunta, respuesta.idOpcion());
        }

        int aciertos = 0;
        int errores = 0;
        int omisiones = 0;
        for (Map.Entry<Long, Long> entrada : clave.entrySet()) {
            Long correcta =
                    Objects.requireNonNull(
                            entrada.getValue(),
                            "La clave no tiene opción correcta para la pregunta "
                                    + entrada.getKey());
            Long elegida = opcionPorPregunta.get(entrada.getKey());
            if (elegida == null) {
                omisiones++;
            } else if (elegida.equals(correcta)) {
                aciertos++;
            } else {
                errores++;
            }
        }
        return new ConteoBloqueBfa(aciertos, errores, omisiones);
    }
}
