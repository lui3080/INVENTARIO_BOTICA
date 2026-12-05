package com.upn.botica.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Botica UPN",
                version = "1.0",
                description = "API REST para la gestion de medicamentos y medicamentos vencidos. "
                        + "Proyecto del curso Soluciones Web y Aplicaciones Distribuidas - UPN"
        ),
        servers = {
                @Server(url = "/", description = "Servidor actual (local o Codespaces)")
        }
)
public class OpenAPIConfig {
}
