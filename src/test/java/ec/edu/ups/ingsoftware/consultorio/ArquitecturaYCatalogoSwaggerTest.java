package ec.edu.ups.ingsoftware.consultorio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.controller.AuthRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.BitacoraRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.CitaAgendaRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.EstadoSistemaRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.MedicoAgendaRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.PacienteRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.ParametroRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.ReporteRecordatorioRestController;
import ec.edu.ups.ingsoftware.consultorio.controller.UsuarioRestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ArquitecturaYCatalogoSwaggerTest {

    private static final List<Class<?>> CONTROLADORES = List.of(
            EstadoSistemaRestController.class,
            AuthRestController.class,
            UsuarioRestController.class,
            ParametroRestController.class,
            PacienteRestController.class,
            MedicoAgendaRestController.class,
            CitaAgendaRestController.class,
            ReporteRecordatorioRestController.class,
            BitacoraRestController.class
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("ISS-12 (SOLID / Capas): Ningún controlador depende de *Repository y todos declaran @Tag OpenAPI")
    void verificaArquitecturaPorCapasYEtiquetasSwaggerEnControladores() {
        for (Class<?> controlador : CONTROLADORES) {
            assertTrue(controlador.isAnnotationPresent(Tag.class),
                    () -> "Falta anotación @Tag en " + controlador.getSimpleName());

            for (Field campo : controlador.getDeclaredFields()) {
                assertFalse(campo.getType().getSimpleName().endsWith("Repository"),
                        () -> "Violación de capas en " + controlador.getSimpleName() + ": campo " + campo.getName());
            }

            for (Constructor<?> constructor : controlador.getDeclaredConstructors()) {
                for (Class<?> paramType : constructor.getParameterTypes()) {
                    assertFalse(paramType.getSimpleName().endsWith("Repository"),
                            () -> "Violación de capas en constructor de " + controlador.getSimpleName()
                                    + ": " + paramType.getSimpleName());
                }
            }
        }
    }

    @Test
    @DisplayName("ISS-12 (Swagger / OpenAPI 3): El catálogo publica SessionTokenAuth y todas las rutas RF-01..RF-12")
    void catalogoSwaggerPublicaTodasLasRutasYEsquemaDeSeguridad() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.SessionTokenAuth.name")
                        .value(OpenApiConfig.SESSION_HEADER_NAME))
                .andExpect(jsonPath("$.paths['/api/v1/estado']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/login']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/usuarios']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/parametros']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/pacientes']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/medicos']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/medicos/{idMedico}/horarios']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/disponibilidad']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/confirmar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/reprogramar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/cancelar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/atencion']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/paciente/{cedula}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/recordatorios/dia-siguiente']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/recordatorios/{id}/revisar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/reportes/citas']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/bitacora']").exists());
    }

    @Test
    @DisplayName("ISS-12 (ErrorRest): Parámetros inválidos o faltantes retornan HTTP 400 estructurado y nunca 500")
    void parametrosInvalidosOFaltantesRetornanHttp400ConErrorRest() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"recepcion\",\"clave\":\"Recep2026*\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(login.getResponse().getContentAsString());
        String token = json.path("data").get(0).path("token").asText();

        mockMvc.perform(get("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, token)
                        .param("estado", "INVALIDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data").isEmpty())
                .andExpect(jsonPath("$.errors[0].codigo").value(400))
                .andExpect(jsonPath("$.errors[0].campo").value("estado"));

        mockMvc.perform(get("/api/v1/reportes/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data").isEmpty())
                .andExpect(jsonPath("$.errors[0].codigo").value(400))
                .andExpect(jsonPath("$.errors[0].campo").value("fechaInicio"));
    }
}
