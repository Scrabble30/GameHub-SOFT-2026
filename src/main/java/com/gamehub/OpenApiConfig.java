package com.gamehub;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "GameHub Database API",
        version = "1.0",
        description = "Database-backed endpoints for MySQL and Neo4j."))
public class OpenApiConfig {
}