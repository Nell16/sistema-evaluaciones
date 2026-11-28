package com.universidad.tests.evaluacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.universidad.tests.application.service.CalculoRevisionBfaService;
import com.universidad.tests.domain.port.PreparacionRevisionBfaPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** catálogo sintético: prueba el cableado sin incorporar reactivos ni normas clínicas. */
class RazonamientoPersistidoBfaIntegrationTest extends DatosCalculoBfaIntegration {
    @Autowired CalculoRevisionBfaService recalculo;
    long preguntaR1;

    @Override
    void prepararExtras(long test) {
        for (int i = 1; i <= 2; i++) {
            String codigo = "R" + i;
            long sp =
                    jdbc.queryForObject(
                            "insert into subprueba(id_test,codigo,nombre) values (?,?,'ficticio') returning id_subprueba",
                            Long.class,
                            test,
                            codigo);
            long config =
                    jdbc.queryForObject(
                            "insert into configuracion_subprueba(id_version_formulario,id_subprueba,orden_aplicacion,tipo_respuesta,instrucciones_ref,tiempo_limite_segundos) values (?,?,?,'SELECCION','FICTICIA',300) returning id_configuracion_subprueba",
                            Long.class,
                            version,
                            sp,
                            i + 2);
            jdbc.update(
                    "insert into evaluacion_subprueba(id_evaluacion,id_configuracion_subprueba,codigo,nombre,orden,duracion_segundos,estado) values (?,?,?,'ficticio',?,300,'PENDIENTE')",
                    evaluacion,
                    config,
                    codigo,
                    i + 2);
            long pregunta =
                    jdbc.queryForObject(
                            "insert into pregunta(id_configuracion_subprueba,numero_visible,orden_presentacion,enunciado) values (?,'1',1,'ficticia') returning id_pregunta",
                            Long.class,
                            config);
            long correcta =
                    jdbc.queryForObject(
                            "insert into opcion_respuesta(id_pregunta,codigo,orden_presentacion,texto) values (?,'A',1,'ficticia') returning id_opcion",
                            Long.class,
                            pregunta);
            jdbc.update(
                    "insert into entrada_clave_bfa(id_clave,id_pregunta,id_opcion_correcta) values (?,?,?)",
                    clave,
                    pregunta,
                    correcta);
            jdbc.update(
                    "insert into respuesta_evaluacion(id_evaluacion,subprueba_codigo,id_pregunta,id_opcion,orden_entrada) values (?,?,?,?,1)",
                    evaluacion,
                    codigo,
                    pregunta,
                    correcta);
            if (i == 1) preguntaR1 = pregunta;
        }
    }

    @Test
    void finalizaConRazonamientoYConservaElAlcanceDeReglasVerbales() throws Exception {
        mvc.perform(post(ruta()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        assertThat(pd("R1")).isEqualTo(1);
        assertThat(pd("R2")).isEqualTo(1);
        assertThat(pd("RT")).isEqualTo(2);
        var anterior = recalculo.preparar(evaluacion, version, "ficticia", clave, null);
        assertThat(anterior.factores())
                .filteredOn(f -> f.codigo().equals("RT"))
                .allSatisfy(f -> assertThat(f.puntuacionDirecta()).isNull());
        var nueva =
                recalculo.preparar(
                        evaluacion,
                        version,
                        "ficticia",
                        clave,
                        null,
                        PreparacionRevisionBfaPort.IMPLEMENTACION_RAZONAMIENTO);
        assertThat(nueva.factores())
                .filteredOn(f -> f.codigo().equals("RT"))
                .allSatisfy(
                        f -> {
                            assertThat(f.puntuacionDirecta()).isEqualTo(2);
                            assertThat(f.percentil()).isNull();
                        });
    }

    @Test
    void claveIncompletaImpidePrepararUnResultadoParcial() {
        jdbc.update(
                "delete from entrada_clave_bfa where id_clave=? and id_pregunta=?",
                clave,
                preguntaR1);
        assertThatThrownBy(
                        () ->
                                recalculo.preparar(
                                        evaluacion,
                                        version,
                                        "ficticia",
                                        clave,
                                        null,
                                        PreparacionRevisionBfaPort.IMPLEMENTACION_RAZONAMIENTO))
                .hasRootCauseInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Clave aprobada incompleta");
        assertThat(
                        jdbc.queryForObject(
                                "select count(*) from resultado where id_evaluacion=?",
                                Integer.class,
                                evaluacion))
                .isZero();
    }
}
