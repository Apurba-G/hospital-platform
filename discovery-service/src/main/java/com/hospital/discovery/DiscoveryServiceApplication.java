package com.hospital.discovery;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
/**
 * Hospital Platform Discovery Service Application.
 * <p>
 * Annotated with {@link EnableEurekaServer} to spin up Netflix Eureka Service Registry.
 * This annotation configures registry, lease manager, dashboard, and REST API endpoints.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}