package ec.edu.ups.ingsoftware.consultorio.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "SessionTokenAuth";
    public static final String SESSION_HEADER_NAME = "X-Session-Token";

    @Bean
    public OpenAPI consultorioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Gestión de Citas para un Consultorio Médico — API REST")
                        .version("1.0.0")
                        .description("Backend por capas implementado conforme a la SRS (Tarea T02.01) y la SDD (Tarea T02.02) "
                                + "por el Grupo 2 de Ingeniería de Software — Universidad Politécnica Salesiana.")
                        .contact(new Contact()
                                .name("Grupo 2 — Ingeniería de Software UPS")
                                .url("https://github.com/patrici0l/consultorio-medico-backend")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SESSION_HEADER_NAME)
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .description("Token de sesión emitido al iniciar sesión (expira tras 15 min de inactividad según RNF-02).")));
    }
}
