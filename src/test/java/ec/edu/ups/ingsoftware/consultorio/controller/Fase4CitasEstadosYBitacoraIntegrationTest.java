package ec.edu.ups.ingsoftware.consultorio.controller;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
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
class Fase4CitasEstadosYBitacoraIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fase 4 (RF-04 a RF-08, RF-12, DA-01, DA-02): Disponibilidad, anti-cruce, estados, cierre médico, cédula y bitácora")
    void flujoCompletoDeCitasEstadosConsultaYBitacora() throws Exception {
        String tokenAdmin = autenticarYObtenerToken("admin", "Admin2026*");
        String tokenRecepcion = autenticarYObtenerToken("recepcion", "Recep2026*");
        String tokenMedico = autenticarYObtenerToken("dr.ortiz", "Medico2026*");

        // Obtener idMedico del medico inicial (dr.ortiz)
        MvcResult resMedicos = mockMvc.perform(get("/api/v1/medicos")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isOk())
                .andReturn();
        long idMedico = objectMapper.readTree(resMedicos.getResponse().getContentAsString())
                .path("data").get(0).path("idMedico").asLong();

        // Registrar dos pacientes distintos para verificar privacidad por cedula (RF-08)
        long idPacienteA = registrarPaciente(tokenRecepcion, "0107778899", "Sofía Elena León");
        long idPacienteB = registrarPaciente(tokenRecepcion, "0106665544", "Marco Vinicio Cruz");

        LocalDate proximoLunes = LocalDate.now().plusDays(7).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        LocalDate proximoMartes = proximoLunes.plusDays(1);

        // 1. Consultar disponibilidad inicial (lunes 08:00-12:00 en bloques de 30 min -> 8 bloques libres)
        mockMvc.perform(get("/api/v1/citas/disponibilidad")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .param("idMedico", String.valueOf(idMedico))
                        .param("fecha", proximoLunes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalLibres").value(8))
                .andExpect(jsonPath("$.data[0].totalOcupados").value(0));

        // 2. Agendar cita para Paciente A el lunes 08:00 -> 201 Created en PENDIENTE
        String crearCitaA = String.format("""
                {
                  "idPaciente": %d,
                  "idMedico": %d,
                  "fecha": "%s",
                  "horaInicio": "08:00",
                  "motivoConsulta": "Control anual preventivo"
                }
                """, idPacienteA, idMedico, proximoLunes);

        MvcResult resCitaA = mockMvc.perform(post("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearCitaA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].estado").value("PENDIENTE"))
                .andReturn();
        long idCitaA = objectMapper.readTree(resCitaA.getResponse().getContentAsString())
                .path("data").get(0).path("idCita").asLong();

        // 3. Intentar agendar otra cita en el mismo medico, fecha y hora (Paciente B) -> 409 Conflict (RF-05)
        String crearCruceB = String.format("""
                {
                  "idPaciente": %d,
                  "idMedico": %d,
                  "fecha": "%s",
                  "horaInicio": "08:00",
                  "motivoConsulta": "Intento de cruce"
                }
                """, idPacienteB, idMedico, proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearCruceB))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].codigo").value(409));

        // 4. Confirmar Cita A y reprogramar al martes 09:00 liberando lunes 08:00 (RF-06)
        mockMvc.perform(patch("/api/v1/citas/" + idCitaA + "/confirmar")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Confirmado vía llamada telefónica\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].estado").value("CONFIRMADA"));

        String reprogramarJson = String.format("""
                {
                  "nuevaFecha": "%s",
                  "nuevaHoraInicio": "09:00",
                  "motivo": "Paciente solicitó cambio para el martes"
                }
                """, proximoMartes);

        mockMvc.perform(patch("/api/v1/citas/" + idCitaA + "/reprogramar")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reprogramarJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.data[0].fecha").value(proximoMartes.toString()));

        // El lunes 08:00 vuelve a estar disponible y ahora Paciente B si puede agendar ahi
        mockMvc.perform(post("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearCruceB))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].estado").value("PENDIENTE"));

        // 5. Recepcionista no puede registrar cierre clinico (403); Medico asignado si marca ATENDIDA (RF-07)
        String cierreJson = "{\"estadoFinal\":\"ATENDIDA\",\"observacion\":\"Control normal, signos estables\"}";
        mockMvc.perform(patch("/api/v1/citas/" + idCitaA + "/atencion")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cierreJson))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/citas/" + idCitaA + "/atencion")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cierreJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].estado").value("ATENDIDA"))
                .andExpect(jsonPath("$.data[0].observacionAtencion").value("Control normal, signos estables"));

        // 6. Consulta por cedula (RF-08, RNF-03):
        // Recepcionista ve solo citas de Paciente A sin exponer observacionAtencion clinica ni citas de Paciente B
        mockMvc.perform(get("/api/v1/citas/paciente/0107778899")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].cedulaPaciente").value("0107778899"))
                .andExpect(jsonPath("$.data[0].observacionAtencion").value(nullValue()));

        // Medico ve la observacionAtencion de su propia cita
        mockMvc.perform(get("/api/v1/citas/paciente/0107778899")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].observacionAtencion").value("Control normal, signos estables"));

        // 7. Bitacora inmutable (RF-12): historial de Cita A conserva CREACION, CONFIRMACION, REPROGRAMACION, CIERRE_ATENCION y CONSULTA_CEDULA
        mockMvc.perform(get("/api/v1/bitacora/citas/" + idCitaA)
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(greaterThanOrEqualTo(5)));

        // Bitacora general solo accesible por ADMINISTRADOR (recepcion recibe 403)
        mockMvc.perform(get("/api/v1/bitacora")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isForbidden());

        // Swagger publica endpoints de Fase 4
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/citas/disponibilidad']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/confirmar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/reprogramar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/cancelar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{id}/atencion']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/paciente/{cedula}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/bitacora']").exists());
    }

    private long registrarPaciente(String token, String cedula, String nombres) throws Exception {
        String body = String.format("""
                {
                  "cedula": "%s",
                  "nombresCompletos": "%s",
                  "fechaNacimiento": "1995-04-12",
                  "telefono": "0991112233",
                  "correo": "%s@correo.ec"
                }
                """, cedula, nombres, cedula);
        MvcResult res = mockMvc.perform(post("/api/v1/pacientes")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").get(0).path("idPaciente").asLong();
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
