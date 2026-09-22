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
                        .description("""
                                API backend do ServiceHub: plataforma para cadastro e gestão de serviços \
                                oferecidos por profissionais (ex.: encanamento, aula particular, consultoria).

                                Checkpoint: CRUD completo do recurso Serviço, com validação, códigos HTTP \
                                adequados e documentação OpenAPI.
                                """)
                        .contact(new Contact()
                                .name("Equipe ServiceHub")
                                .email("contato@servicehub.local")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Ambiente local")
                ));
    }
}
