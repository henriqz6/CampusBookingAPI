package br.com.henrique.campusbooking.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
    @Bean OpenAPI campusOpenApi() {
        return new OpenAPI().info(new Info().title("Campus Booking API").version("v1").description("Reservas de salas e laboratórios com regras de disponibilidade e aprovação").contact(new Contact().name("Henrique Pereira"))).addSecurityItem(new SecurityRequirement().addList("bearerAuth")).components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
