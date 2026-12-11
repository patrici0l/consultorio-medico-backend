package ec.edu.ups.ingsoftware.consultorio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ConsultorioApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Fase 1: El endpoint /api/v1/estado responde HTTP 200 con estructura ResponseRest")
    void estadoSistemaRespondeConContratoResponseRest() throws Exception {
        mockMvc.perform(get("/api/v1/estado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].estado").value("OPERATIVO"))
                .andExpect(jsonPath("$.data[0].version").value("1.0.0"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    @DisplayName("Fase 1: La especificación OpenAPI 3 (/v3/api-docs) y Swagger UI están publicadas")
    void swaggerOpenApiEstaPublicado() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title")
                        .value("Sistema de Gestión de Citas para un Consultorio Médico — API REST"))
                .andExpect(jsonPath("$.paths['/api/v1/estado']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
