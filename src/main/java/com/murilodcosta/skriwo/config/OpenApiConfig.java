package com.murilodcosta.skriwo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI skriwoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Skriwo API")
                        .version("v1")
                        .description("Open-source real-time collaborative notepad API with optimistic locking and Server-Sent Events (SSE).")
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")));
    }
}
