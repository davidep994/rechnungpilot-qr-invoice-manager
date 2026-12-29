package com.davidepinna.rechnungpilot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rechnungPilotOpenApi() {
        return new OpenAPI().info(new Info()
                .title("RechnungPilot API")
                .version("1.0.0")
                .description("Swiss QR-bill (QR-Rechnung) invoice manager"));
    }
}