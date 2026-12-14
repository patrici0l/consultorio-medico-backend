package ec.edu.ups.ingsoftware.consultorio.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class Fase2SeguridadUsuariosIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fase 2 (RF-01, RNF-02, RNF-03, Regla 3.4): Flujo integral de sesiones, RBAC, cuentas y parámetros")
    void flujoIntegralDeSeguridadUsuariosYParametros() throws Exception {
        // 1. Login de recepcionista: verifica modulos habilitados y bloqueo RBAC 403 sobre /usuarios
        String tokenRecepcion = autenticarYObtenerToken("recepcion", "Recep2026*");

        mockMvc.perform(get("/api/v1/usuarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errors[0].codigo").value(403));

        mockMvc.perform(put("/api/v1/parametros/ANTICIPACION_MIN_CANCELACION_HRS")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valorParametro\":\"4\"}"))
                .andExpect(status().isForbidden());

        // 2. Login de administrador: crea nuevo médico, verifica privacidad sin passwordHash y rechaza duplicado 409
        String tokenAdmin = autenticarYObtenerToken("admin", "Admin2026*");

        String nuevoMedicoJson = """
                {
                  "nombreUsuario": "dr.fernandez",
                  "nombreCompleto": "Dr. Juan Carlos Fernández",
                  "correo": "jfernandez@consultorio-ups.edu.ec",
                  "clave": "Doctor2026*",
                  "rol": "MEDICO"
                }
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoMedicoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].nombreUsuario").value("dr.fernandez"))
                .andExpect(jsonPath("$.data[0].rol").value("MEDICO"))
                .andExpect(jsonPath("$.data[0].passwordHash").doesNotExist());

        mockMvc.perform(post("/api/v1/usuarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoMedicoJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].codigo").value(409));

        // 3. Administrador actualiza parametro operativo y consulta catalogo completo
        mockMvc.perform(put("/api/v1/parametros/DURACION_BLOQUE_MIN")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valorParametro\":\"20\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].valorParametro").value("20"))
                .andExpect(jsonPath("$.data[0].actualizadoPor").value("admin"));

        // 4. Logout invalida inmediatamente el token de recepcion
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/auth/sesion")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isUnauthorized());

        // 5. Swagger / OpenAPI publica los endpoints de Fase 2
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/auth/login']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/usuarios']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/parametros/{clave}']").exists());
    }

    private String autenticarYObtenerToken(String usuario, String clave) throws Exception {
        String payload = String.format("{\"nombreUsuario\":\"%s\",\"clave\":\"%s\"}", usuario, clave);
        MvcResult resultado = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return json.path("data").get(0).path("token").asText();
    }
}
