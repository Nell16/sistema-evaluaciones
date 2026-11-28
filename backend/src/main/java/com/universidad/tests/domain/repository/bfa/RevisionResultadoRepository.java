package com.universidad.tests.domain.repository.bfa;

import com.universidad.tests.domain.model.bfa.RevisionResultado;
import java.util.Optional;

public interface RevisionResultadoRepository {

    Optional<RevisionResultado> buscarPorId(Long idRevision);

    Optional<RevisionResultado> buscarPorSolicitud(Long idResultado, String idSolicitud);

    /** Última revisión creada del resultado (mayor número), no la vigente. */
    Optional<RevisionResultado> buscarUltima(Long idResultado);

    String resolverReglas(Long idResultado, String versionPedida);

    default ReglaAplicable resolverRegla(Long resultado, String versionPedida) {
        return new ReglaAplicable(
                resolverReglas(resultado, versionPedida),
                com.universidad.tests.domain.port.PreparacionRevisionBfaPort.IMPLEMENTACION);
    }

    record ReglaAplicable(String version, String implementacion) {
        public ReglaAplicable {
            java.util.Objects.requireNonNull(version);
            java.util.Objects.requireNonNull(implementacion);
        }
    }

    boolean estaValidada(Long idRevision);

    void guardarFactores(
            Long idRevision,
            java.util.List<com.universidad.tests.domain.model.ResultadoFactor> factores);

    /** Asigna el siguiente número de revisión del resultado y la guarda. */
    RevisionResultado guardarNueva(RevisionResultado revision);
}
