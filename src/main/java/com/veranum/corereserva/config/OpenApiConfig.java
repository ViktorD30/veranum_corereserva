
package com.veranum.corereserva.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI y Swagger UI para el
 * microservicio de reservas de Veranum Core.
 *
 * Define el esquema de autenticación Bearer JWT
 * para documentar los endpoints protegidos.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("Veranum Core - Microservicio de Reservas")
                        .version("1.0")
                        .description(
                                "API REST para la gestión de reservas "
                                + "del sistema hotelero Veranum Core. "
                                + "Implementa autenticación JWT, "
                                + "autorización por roles y control "
                                + "de propiedad de reservas."
                        )
                )

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "Ingrese el token JWT obtenido "
                                                + "desde el microservicio "
                                                + "de usuarios."
                                        )
                        )
                );
    }
}
