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
class Fase5AgendaRecordatoriosYReportesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fase 5 (RF-09, RF-10, RF-11, DA-04): Filtros de agenda, recordatorios del día siguiente y reportes consolidados")
    void flujoCompletoDeAgendaRecordatoriosYReportes() throws Exception {
        String tokenAdmin = autenticarYObtenerToken("admin", "Admin2026*");
        String tokenRecepcion = autenticarYObtenerToken("recepcion", "Recep2026*");
        String tokenMedico = autenticarYObtenerToken("dr.ortiz", "Medico2026*");

        MvcResult resMedicos = mockMvc.perform(get("/api/v1/medicos")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isOk())
                .andReturn();
        long idMedico1 = objectMapper.readTree(resMedicos.getResponse().getContentAsString())
                .path("data").get(0).path("idMedico").asLong();

        // Registrar segundo médico y configurar horario en lunes y martes
        MvcResult resMedico2 = mockMvc.perform(post("/api/v1/medicos")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoRegistro": "MSP-F5-002",
                                  "nombresCompletos": "Dra. Sofía Andrade Vega",
                                  "especialidad": "Pediatría"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long idMedico2 = objectMapper.readTree(resMedico2.getResponse().getContentAsString())
                .path("data").get(0).path("idMedico").asLong();

        configurarHorario(tokenAdmin, idMedico2, DayOfWeek.MONDAY);
        configurarHorario(tokenAdmin, idMedico2, DayOfWeek.TUESDAY);

        long idPaciente1 = registrarPaciente(tokenRecepcion, "0108889900", "Valeria Morales");
        long idPaciente2 = registrarPaciente(tokenRecepcion, "0108889911", "Mateo Quizhpe");

        LocalDate proximoLunes = LocalDate.now().plusDays(7).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        LocalDate proximoMartes = proximoLunes.plusDays(1);

        // Agendar 4 citas: 3 el lunes y 1 el martes
        long idCitaPendiente = agendarCita(tokenRecepcion, idPaciente1, idMedico1, proximoLunes, "08:00", "Chequeo general");
        long idCitaConfirmada = agendarCita(tokenRecepcion, idPaciente2, idMedico1, proximoLunes, "08:30", "Seguimiento");
        long idCitaCancelada = agendarCita(tokenRecepcion, idPaciente1, idMedico2, proximoLunes, "09:00", "Control pediátrico");
        long idCitaAtendida = agendarCita(tokenRecepcion, idPaciente2, idMedico1, proximoMartes, "09:00", "Evaluación");

        mockMvc.perform(patch("/api/v1/citas/" + idCitaConfirmada + "/confirmar")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Confirmada por paciente\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/citas/" + idCitaCancelada + "/cancelar")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Paciente canceló con anticipación\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/citas/" + idCitaAtendida + "/atencion")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoFinal\":\"ATENDIDA\",\"observacion\":\"Atención completada\"}"))
                .andExpect(status().isOk());

        // 1. RF-09: Filtros combinados de agenda y restricción de médico
        mockMvc.perform(get("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .param("fecha", proximoLunes.toString())
                        .param("idMedico", String.valueOf(idMedico1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalResultados").value(2))
                .andExpect(jsonPath("$.data[0].citas", hasSize(2)));

        mockMvc.perform(get("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .param("fecha", proximoLunes.toString())
                        .param("estado", "CANCELADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalResultados").value(1))
                .andExpect(jsonPath("$.data[0].citas[0].idCita").value(idCitaCancelada));

        // Médico puede consultar su propia agenda, pero recibe 403 si solicita la de otro médico
        mockMvc.perform(get("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico)
                        .param("fecha", proximoLunes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalResultados").value(2));

        mockMvc.perform(get("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico)
                        .param("idMedico", String.valueOf(idMedico2)))
                .andExpect(status().isForbidden());

        // 2. RF-10 y DA-04: Recordatorios del día siguiente (para proximoLunes solo deben salir PENDIENTE y CONFIRMADA -> 2)
        MvcResult resRecordatorios = mockMvc.perform(get("/api/v1/recordatorios/dia-siguiente")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .param("fechaObjetivo", proximoLunes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[*].estadoCita", containsInAnyOrder("PENDIENTE", "CONFIRMADA")))
                .andReturn();

        long idRecordatorioPendiente = -1;
        for (JsonNode nodo : objectMapper.readTree(resRecordatorios.getResponse().getContentAsString()).path("data")) {
            if (nodo.path("idCita").asLong() == idCitaPendiente) {
                idRecordatorioPendiente = nodo.path("idRecordatorio").asLong();
            }
        }

        // Marcar recordatorio como revisado
        mockMvc.perform(patch("/api/v1/recordatorios/" + idRecordatorioPendiente + "/revisar")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].revisado").value(true))
                .andExpect(jsonPath("$.data[0].usuarioRevisa").value("recepcion"))
                .andExpect(jsonPath("$.data[0].fechaRevision").isNotEmpty());

        // Reprogramar cita al martes 10:00 -> sincroniza el recordatorio al martes y reinicia revisado=false
        mockMvc.perform(patch("/api/v1/citas/" + idCitaPendiente + "/reprogramar")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "nuevaFecha": "%s",
                                  "nuevaHoraInicio": "10:00",
                                  "motivo": "Cambio de turno al martes"
                                }
                                """, proximoMartes)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/recordatorios/dia-siguiente")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenRecepcion)
                        .param("fechaObjetivo", proximoMartes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].idCita").value(idCitaPendiente))
                .andExpect(jsonPath("$.data[0].revisado").value(false));

        // Médico no accede a recordatorios ni reportes (HTTP 403)
        mockMvc.perform(get("/api/v1/recordatorios/dia-siguiente")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/reportes/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenMedico)
                        .param("fechaInicio", proximoLunes.toString())
                        .param("fechaFin", proximoMartes.toString()))
                .andExpect(status().isForbidden());

        // 3. RF-11: Reporte consolidado con totales verificados
        mockMvc.perform(get("/api/v1/reportes/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .param("fechaInicio", proximoLunes.toString())
                        .param("fechaFin", proximoMartes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalCitas").value(4))
                .andExpect(jsonPath("$.data[0].totalPendientes").value(1))
                .andExpect(jsonPath("$.data[0].totalConfirmadas").value(1))
                .andExpect(jsonPath("$.data[0].totalAtendidas").value(1))
                .andExpect(jsonPath("$.data[0].totalCanceladas").value(1))
                .andExpect(jsonPath("$.data[0].totalNoAsistio").value(0))
                .andExpect(jsonPath("$.data[0].resumenPorMedico", hasSize(2)))
                .andExpect(jsonPath("$.data[0].detalleCitas", hasSize(4)));

        // Verificar endpoints publicados en Swagger / OpenAPI 3
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/citas']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/recordatorios/dia-siguiente']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/recordatorios/{id}/revisar']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/reportes/citas']").exists());
    }

    private void configurarHorario(String tokenAdmin, long idMedico, DayOfWeek dia) throws Exception {
        mockMvc.perform(post("/api/v1/medicos/" + idMedico + "/horarios")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "diaSemana": "%s",
                                  "horaInicio": "08:00",
                                  "horaFin": "12:00",
                                  "duracionBloqueMin": 30
                                }
                                """, dia.name())))
                .andExpect(status().isCreated());
    }

    private long registrarPaciente(String token, String cedula, String nombres) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/pacientes")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "cedula": "%s",
                                  "nombresCompletos": "%s",
                                  "fechaNacimiento": "1996-05-14",
                                  "telefono": "0998877665",
                                  "correo": "%s@correo.ec"
                                }
                                """, cedula, nombres, cedula)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").get(0).path("idPaciente").asLong();
    }

    private long agendarCita(
            String token,
            long idPaciente,
            long idMedico,
            LocalDate fecha,
            String horaInicio,
            String motivo
    ) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/citas")
                        .header(OpenApiConfig.SESSION_HEADER_NAME, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "idPaciente": %d,
                                  "idMedico": %d,
                                  "fecha": "%s",
                                  "horaInicio": "%s",
                                  "motivoConsulta": "%s"
                                }
                                """, idPaciente, idMedico, fecha, horaInicio, motivo)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").get(0).path("idCita").asLong();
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
