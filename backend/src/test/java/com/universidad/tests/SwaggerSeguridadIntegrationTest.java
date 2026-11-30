package com.universidad.tests;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

// GEN-33-BE: Swagger publica el esquema bearerAuth (boton «Authorize») sin exigir token
@SpringBootTest
@AutoConfigureMockMvc
class SwaggerSeguridadIntegrationTest {

    @Autowired private MockMvc mvc;

    @Test
    void elContratoGeneradoDeclaraBearerAuthComoSeguridadGlobal() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(
                        jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.security[0].bearerAuth").isArray());
    }

    @Test
    void elContratoGeneradoUsaUnServidorRelativo() throws Exception {
        mvc.perform(get("/v3/api-docs").header("Host", "backend:8080"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servers.length()").value(1))
                .andExpect(jsonPath("$.servers[0].url").value("/"));
    }

    @Test
    void elContratoEscritoSePublicaSinToken() throws Exception {
        mvc.perform(get("/contrato/openapi.yaml"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/v1/evaluaciones:")));
    }

    @Test
    void laInterfazDeSwaggerNoExigeToken() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
