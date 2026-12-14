package com.example.taskassignment.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Task Assignment Management System API (FSD-18)")
                        .version("1.0.0")
                        .description("Spring Boot + MongoDB + JWT HttpOnly Cookie + CSRF backend for MANAGER and MEMBER task management."))
                .components(new Components().addSecuritySchemes(
                        "csrfToken",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-XSRF-TOKEN")
                                .description("Read from XSRF-TOKEN cookie or GET /api/auth/csrf")));
    }
}
