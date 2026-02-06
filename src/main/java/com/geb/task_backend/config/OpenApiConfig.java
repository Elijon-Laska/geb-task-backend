package com.geb.task_backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * CONFIGURAZIONE SWAGGER / OPENAPI
 *
 * Questa classe configura l'interfaccia grafica di documentazione.
 * La parte CRUCIALE è la configurazione della sicurezza:
 * Istruiamo Swagger a mostrare il pulsante "Authorize" (il lucchetto) e a
 * permettere l'inserimento del Token JWT (Bearer Token).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // 1. Aggiungiamo il requisito di sicurezza globale
                // Dice a Swagger: "Tutte le chiamate API di questo progetto richiedono questo tipo di autenticazione"
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))

                // 2. Definiamo i componenti di sicurezza
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP) // È autenticazione HTTP
                                        .scheme("bearer")               // Schema standard "Bearer"
                                        .bearerFormat("JWT")            // Formato atteso (solo visuale, aiuta lo sviluppatore)
                        ));
    }
}