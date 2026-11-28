package com.universidad.tests;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * BUG-06: los mensajes de error deben poder mostrarse tal cual. Falla si algún fuente del backend
 * tiene texto en UTF-8 que se leyó como Latin-1 y se volvió a guardar (p. ej. «estÃ¡» en vez de
 * «está»).
 */
class CodificacionFuentesTest {

    private static final List<String> SECUENCIAS_ROTAS = List.of("Ã", "Â");

    @Test
    void losFuentesDelBackendNoTienenTextoConCodificacionRota() throws IOException {
        List<String> hallazgos = new ArrayList<>();
        for (Path raiz : List.of(Path.of("src/main"), Path.of("src/test"))) {
            if (!Files.isDirectory(raiz)) {
                continue;
            }
            try (Stream<Path> archivos = Files.walk(raiz)) {
                for (Path archivo : archivos.filter(CodificacionFuentesTest::esTexto).toList()) {
                    List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
                    for (int i = 0; i < lineas.size(); i++) {
                        String linea = lineas.get(i);
                        if (SECUENCIAS_ROTAS.stream().anyMatch(linea::contains)) {
                            hallazgos.add(archivo + ":" + (i + 1));
                        }
                    }
                }
            }
        }
        assertThat(hallazgos).as("Líneas con codificación rota").isEmpty();
    }

    private static boolean esTexto(Path archivo) {
        String nombre = archivo.getFileName().toString();
        return Files.isRegularFile(archivo)
                && !nombre.equals("CodificacionFuentesTest.java")
                && (nombre.endsWith(".java")
                        || nombre.endsWith(".properties")
                        || nombre.endsWith(".yml")
                        || nombre.endsWith(".yaml")
                        || nombre.endsWith(".sql"));
    }
}
