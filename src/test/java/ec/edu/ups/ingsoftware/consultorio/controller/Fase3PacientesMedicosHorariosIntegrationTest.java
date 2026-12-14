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
class Fase3PacientesMedicosHorariosIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fase 3 (RF-02, RF-03, RNF-05): Flujo integral de pacientes sin duplicar cedula, medicos y horarios NO_OVERLAP")
    void flujoIntegralDePacientesMedicosYHorarios() throws Exception {
        String tokenAdmin = autenticarYObtenerToken("admin", "Admin2026*");
        String tokenRecepcion = autenticarYObtenerToken("recepcion", "Recep2026*");
        String tokenMedico = autenticarYObtenerToken("dr.ortiz", "Medico2026*");

        // 1. Recepcionista registra paciente -> 201 Created; medico no puede -> 403
        String pacienteJson = """
                {
                  "cedula": "0105554433",
                  "nombresCompletos": "Lucía Carmen Andrade",
                  "fechaNacimiento": "1994-07-19",
                  "telefono": "0994433221",
                  "correo": "landrade@correo.ec"
                }
                """;

        mockMvc.perform(post("/api/v1/pacientes")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pacienteJson))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/pacientes")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pacienteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].cedula").value("0105554433"))
                .andExpect(jsonPath("$.data[0].nombresCompletos").value("Lucía Carmen Andrade"));

        // 2. Cedula duplicada rechazada con 409 indicando el paciente encontrado
        mockMvc.perform(post("/api/v1/pacientes")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pacienteJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].codigo").value(409))
                .andExpect(jsonPath("$.errors[0].campo").value("cedula"));

        // 3. Busqueda por cedula exitosa
        mockMvc.perform(get("/api/v1/pacientes/cedula/0105554433")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].nombresCompletos").value("Lucía Carmen Andrade"));

        // 4. Administrador crea usuario MEDICO y registra Medico; recepcionista recibe 403
        String nuevoUsuarioMedico = """
                {
                  "nombreUsuario": "dra.salinas",
                  "nombreCompleto": "Dra. Paola Salinas",
                  "correo": "psalinas@consultorio-ups.edu.ec",
                  "clave": "Doctor2026*",
                  "rol": "MEDICO"
                }
                """;

        MvcResult resUsr = mockMvc.perform(post("/api/v1/usuarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoUsuarioMedico))
                .andExpect(status().isCreated())
                .andReturn();
        long idUsuarioMedico = objectMapper.readTree(resUsr.getResponse().getContentAsString())
                .path("data").get(0).path("idUsuario").asLong();

        String medicoJson = String.format("""
                {
                  "idUsuario": %d,
                  "codigoRegistro": "MSP-2026-077",
                  "nombresCompletos": "Dra. Paola Salinas",
                  "especialidad": "Ginecología"
                }
                """, idUsuarioMedico);

        mockMvc.perform(post("/api/v1/medicos")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(medicoJson))
                .andExpect(status().isForbidden());

        MvcResult resMed = mockMvc.perform(post("/api/v1/medicos")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(medicoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].codigoRegistro").value("MSP-2026-077"))
                .andReturn();
        long idMedico = objectMapper.readTree(resMed.getResponse().getContentAsString())
                .path("data").get(0).path("idMedico").asLong();

        // 5. Configurar horario 08:00-12:00 (201), rechazar solapamiento 10:00-14:00 (409) y permitir 12:00-16:00 (201)
        mockMvc.perform(post("/api/v1/medicos/" + idMedico + "/horarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diaSemana\":\"TUESDAY\",\"horaInicio\":\"08:00\",\"horaFin\":\"12:00\",\"duracionBloqueMin\":30}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].diaSemana").value("TUESDAY"));

        mockMvc.perform(post("/api/v1/medicos/" + idMedico + "/horarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diaSemana\":\"TUESDAY\",\"horaInicio\":\"10:00\",\"horaFin\":\"14:00\",\"duracionBloqueMin\":30}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].codigo").value(409));

        MvcResult resHorario2 = mockMvc.perform(post("/api/v1/medicos/" + idMedico + "/horarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diaSemana\":\"TUESDAY\",\"horaInicio\":\"12:00\",\"horaFin\":\"16:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].duracionBloqueMin").value(30))
                .andReturn();
        long idHorario2 = objectMapper.readTree(resHorario2.getResponse().getContentAsString())
                .path("data").get(0).path("idHorario").asLong();

        // Modificacion de horario existente (PUT /api/v1/medicos/horarios/{idHorario})
        mockMvc.perform(put("/api/v1/medicos/horarios/" + idHorario2)
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diaSemana\":\"TUESDAY\",\"horaInicio\":\"13:00\",\"horaFin\":\"17:00\",\"duracionBloqueMin\":30,\"activo\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].horaInicio").value("13:00:00"))
                .andExpect(jsonPath("$.data[0].horaFin").value("17:00:00"));

        // 6. Swagger publica endpoints de Fase 3
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/pacientes']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/pacientes/cedula/{cedula}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/medicos']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/medicos/{idMedico}/horarios']").exists());
    }

    private String autenticarYObtenerToken(String usuario, String clave) throws Exception {
        String payload = String.format("{\"nombreUsuario\":\"%s\",\"clave\":\"%s\"}", usuario, clave);
        MvcResult resultado = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return json.path("data").get(0).path("token").asText();
    }
}
