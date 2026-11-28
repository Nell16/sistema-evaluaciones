package com.universidad.tests.domain.port;

import com.universidad.tests.domain.model.ResultadoFactor;
import java.util.List;

public interface PreparacionRevisionBfaPort {
    String IMPLEMENTACION = "bfa-verbal-v1";
    String IMPLEMENTACION_RAZONAMIENTO = "bfa-verbal-razonamiento-v2";

    Calculo preparar(
            Long evaluacion, Long version, String reglas, Long clavePedida, Long baremoPedido);

    default Calculo preparar(
            Long evaluacion,
            Long version,
            String reglas,
            Long clave,
            Long baremo,
            String implementacion) {
        if (!IMPLEMENTACION.equals(implementacion))
            throw new com.universidad.tests.domain.exception.bfa.RevisionBfaException(
                    com.universidad.tests.domain.exception.bfa.RevisionBfaException.Codigo
                            .SOLICITUD_INVALIDA,
                    "La implementación solicitada no está soportada.");
        return preparar(evaluacion, version, reglas, clave, baremo);
    }

    record Calculo(Long idClave, Long idBaremo, List<ResultadoFactor> factores) {
        public Calculo {
            factores = List.copyOf(factores);
        }
    }
}
