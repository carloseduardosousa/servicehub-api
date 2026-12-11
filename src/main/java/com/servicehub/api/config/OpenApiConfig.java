package com.servicehub.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI serviceHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ServiceHub API")
                        .version("1.0.0")
                        .description("API do ServiceHub no contrato do Mapa: autenticação, serviços, ordens e avaliações.")
                        .contact(new Contact()
                                .name("Equipe ServiceHub")
                                .email("contato@servicehub.local")))
                .servers(List.of(
                        new Server().url("http://localhost:8090").description("Docker Compose")
                ));
    }
}
