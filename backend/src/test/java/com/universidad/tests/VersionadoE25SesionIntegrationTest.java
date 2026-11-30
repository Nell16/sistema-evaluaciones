package com.universidad.tests;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.tests.domain.model.Cuenta;
import com.universidad.tests.domain.model.EstadoCuenta;
import com.universidad.tests.domain.model.Rol;
import com.universidad.tests.domain.port.HashContrasenasPort;
import com.universidad.tests.domain.repository.CuentaRepository;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * BUG-05: E25 de punta a punta, sin dobles. Sesión Bearer emitida por E14 con AutenticacionService
 * real, permisos de MatrizPermisos.aprobada() y PostgreSQL migrado por Flyway. Datos ficticios.
 */
@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@Transactional
class VersionadoE25SesionIntegrationTest {
    private static final String CLAVE = "solo-fixture-sintetico-123";
    private static final String CUERPO =
            "{\"codigoVersion\":\"v-ficticia\",\"descripcion\":\"Versión ficticia BUG-05\","
                    + "\"fuenteRef\":\"FICTICIO-BUG-05\"}";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private CuentaRepository cuentas;
    @Autowired private HashContrasenasPort hash;

    private String iniciarSesion(Rol rol) throws Exception {
        String correo = "bug05-" + UUID.randomUUID() + "@ejemplo.test";
        cuentas.guardar(
                new Cuenta(
                        null,
                        correo,
                        hash.crear(CLAVE.toCharArray()),
                        "Persona",
                        "Ficticia",
                        EstadoCuenta.ACTIVA,
                        Set.of(rol)));
        String respuesta =
                mvc.perform(
                                post("/api/v1/auth/sesion")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                json.writeValueAsString(
                                                        Map.of(
                                                                "correo",
                                                                correo,
                                                                "contrasena",
                                                                CLAVE))))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.rolActivo").value(rol.name()))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return "Bearer " + json.readTree(respuesta).path("token").asText();
    }

    private long testFicticio() {
        return jdbc.queryForObject(
                "insert into test(codigo,nombre) values (?, 'Ficticio BUG-05') returning id_test",
                Long.class,
                "BUG05-" + UUID.randomUUID());
    }

    private long testInexistente() {
        Long maximo = jdbc.queryForObject("select coalesce(max(id_test), 0) from test", Long.class);
        return maximo + 1_000_000;
    }

    @Test
    void coordinadorConTestInexistenteRecibeTestNoEncontrado() throws Exception {
        String bearer = iniciarSesion(Rol.COORDINADOR);
        mvc.perform(
                        post("/api/v1/tests/{id}/versiones", testInexistente())
                                .header("Authorization", bearer)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CUERPO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("TEST_NO_ENCONTRADO"));
    }

    @Test
    void coordinadorConTestExistenteCreaElBorrador() throws Exception {
        String bearer = iniciarSesion(Rol.COORDINADOR);
        long testId = testFicticio();
        mvc.perform(
                        post("/api/v1/tests/{id}/versiones", testId)
                                .header("Authorization", bearer)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CUERPO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.testId").value(testId))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));
    }

    @Test
    void sesionValidaSinConfigurarBfaRecibeSinPermiso() throws Exception {
        String bearer = iniciarSesion(Rol.SUJETO);
        mvc.perform(
                        post("/api/v1/tests/{id}/versiones", testFicticio())
                                .header("Authorization", bearer)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CUERPO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("SIN_PERMISO"));
    }

    @Test
    void sinTokenRecibeNoAutenticado() throws Exception {
        mvc.perform(
                        post("/api/v1/tests/{id}/versiones", testFicticio())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CUERPO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }
}
