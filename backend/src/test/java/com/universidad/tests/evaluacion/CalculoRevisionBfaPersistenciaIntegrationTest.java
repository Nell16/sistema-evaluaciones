package com.universidad.tests.evaluacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.universidad.tests.application.service.CalculoRevisionBfaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CalculoRevisionBfaPersistenciaIntegrationTest extends DatosCalculoBfaIntegration {
    @Autowired CalculoRevisionBfaService recalculo;

    @Test
    void recalculaRespuestasPersistidasConClaveYAsignacionNormativaReales() throws Exception {
        mvc.perform(post(ruta()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        long baremo =
                jdbc.queryForObject(
                        "insert into baremo_bfa(nombre,version,anio_norma) values ('ficticio','1',2026) returning id_baremo",
                        Long.class);
        jdbc.update(
                "insert into rango_baremo_bfa(id_baremo,id_factor,percentil,limite_inferior,limite_superior,estado_celda) values (?,'VOC1',50,1,1,'RANGO')",
                baremo);
        jdbc.update(
                "insert into asignacion_baremo_bfa(id_baremo,id_version_formulario,version_reglas,estado,evidencia_aprobacion) values (?,?,'R-DB','APROBADO','ficticia')",
                baremo,
                version);
        var calculo = recalculo.preparar(evaluacion, version, "R-DB", clave, baremo);
        assertThat(calculo.idClave()).isEqualTo(clave);
        assertThat(calculo.idBaremo()).isEqualTo(baremo);
        assertThat(calculo.factores())
                .filteredOn(f -> f.codigo().equals("VOCT"))
                .extracting(f -> f.puntuacionDirecta())
                .containsExactly(2);
        assertThat(calculo.factores())
                .filteredOn(f -> f.codigo().equals("VOC1"))
                .allSatisfy(
                        f -> {
                            assertThat(f.puntuacionDirecta()).isEqualTo(1);
                            assertThat(f.percentil()).isEqualTo(50);
                            assertThat(f.idRango()).isNotNull();
                        });
        assertThat(calculo.factores())
                .filteredOn(f -> f.codigo().equals("FV"))
                .allSatisfy(f -> assertThat(f.puntuacionDirecta()).isNull());
    }
}
