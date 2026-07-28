package com.hospital.discovery.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * OpenAPI / Swagger UI Configuration for Hospital Platform Discovery Service.
 */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI discoveryServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hospital Platform — Discovery Service API")
                        .description("Service Registry, Lease Management, and Actuator API documentation for Netflix Eureka Server.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Hospital Platform Engineering Team")
                                .email("engineering@hospital-platform.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}