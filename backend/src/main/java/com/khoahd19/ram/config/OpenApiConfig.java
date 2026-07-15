package com.khoahd19.ram.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("KhoaHD19 - Project Resource Allocation Management API")
                .description("Manage employees, projects, resource allocations, "
                             + "workload reports and AI-assisted recommendations.")
                .version("1.0.0"));
    }
}
