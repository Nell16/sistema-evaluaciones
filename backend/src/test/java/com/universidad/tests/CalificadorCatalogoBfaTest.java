package com.universidad.tests;

import static org.assertj.core.api.Assertions.*;

import com.universidad.tests.application.evaluator.bfa.*;
import com.universidad.tests.domain.model.OpcionRespuesta;
import java.util.*;
import org.junit.jupiter.api.Test;

class CalificadorCatalogoBfaTest {
    CalificadorSeleccionBfa calificador = new CalificadorSeleccionBfa();
    Map<Long, Long> clave = Map.of(1L, 11L, 2L, 21L);

    OpcionRespuesta opcion(long id, long pregunta, String codigo) {
        return new OpcionRespuesta(id, pregunta, codigo, 1, "ficticia", null);
    }

    List<OpcionRespuesta> opciones() {
        return List.of(
                opcion(11, 1, "A"), opcion(12, 1, "B"), opcion(21, 2, "A"), opcion(22, 2, "B"));
    }

    @Test
    void cuentaAciertoErrorYOmisionesSinPerderElCero() {
        var r =
                calificador.calificarConOpciones(
                        List.of(new RespuestaSeleccionBfa(1L, 12L)), clave, opciones());
        assertThat(r.aciertos()).isZero();
        assertThat(r.errores()).isEqualTo(1);
        assertThat(r.omisiones()).isEqualTo(1);
        assertThat(
                        calificador
                                .calificarConOpciones(
                                        List.of(new RespuestaSeleccionBfa(1L, 11L)),
                                        clave,
                                        opciones())
                                .aciertos())
                .isEqualTo(1);
    }

    @Test
    void rechazaOpcionDeOtraPreguntaAunqueExistaEnElCatalogo() {
        assertThatThrownBy(
                        () ->
                                calificador.calificarConOpciones(
                                        List.of(new RespuestaSeleccionBfa(1L, 21L)),
                                        clave,
                                        opciones()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaClaveAjenaALaPregunta() {
        assertThatThrownBy(
                        () ->
                                calificador.calificarConOpciones(
                                        List.of(), Map.of(1L, 21L, 2L, 21L), opciones()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaIdentificadoresDeOpcionDuplicados() {
        var opciones = new ArrayList<>(opciones());
        opciones.add(opcion(11, 2, "C"));
        assertThatThrownBy(() -> calificador.calificarConOpciones(List.of(), clave, opciones))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaCodigosDuplicadosDentroDeUnaPregunta() {
        var opciones = new ArrayList<>(opciones());
        opciones.add(opcion(13, 1, "A"));
        assertThatThrownBy(() -> calificador.calificarConOpciones(List.of(), clave, opciones))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaRespuestasDuplicadasInclusoSiUnaEsOmision() {
        assertThatThrownBy(
                        () ->
                                calificador.calificarConOpciones(
                                        List.of(
                                                new RespuestaSeleccionBfa(1L, null),
                                                new RespuestaSeleccionBfa(1L, 11L)),
                                        clave,
                                        opciones()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaClaveSinCatalogoOpcionCorrecta() {
        assertThatThrownBy(
                        () ->
                                calificador.calificarConOpciones(
                                        List.of(),
                                        clave,
                                        List.of(opcion(12, 1, "B"), opcion(22, 2, "B"))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
