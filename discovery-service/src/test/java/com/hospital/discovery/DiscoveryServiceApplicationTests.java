package com.hospital.discovery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DiscoveryServiceApplicationTests {
    @LocalServerPort
    private int port;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private TestRestTemplate restTemplate;
    @Test
    @DisplayName("Context loads successfully and Spring ApplicationContext is active")
    void contextLoads() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.containsBean("eurekaServerBootstrap")).isTrue();
    }
    @Test
    @DisplayName("Eureka Dashboard / Status endpoint is reachable")
    void registryDashboardIsReachable() {
ResponseEntity<String> response = restTemplate.getForEntity("http://localhost:" + port + "/", String.class);
assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
assertThat(response.getBody()).contains("System Status");
    }
@Test
@DisplayName("Actuator health check endpoint reports UP status")
void actuatorHealthIsUp() {
    ResponseEntity<String> response = restTemplate.getForEntity("http://localhost:" + port + "/actuator/health", String.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).contains("\"status\":\"UP\"");
}
@Test
@DisplayName("Swagger UI & OpenAPI Docs endpoints are reachable")
void swaggerUiIsReachable() {
    ResponseEntity<String> docsResponse = restTemplate.getForEntity("http://localhost:" + port + "/v3/api-docs", String.class);
    assertThat(docsResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(docsResponse.getBody()).contains("Hospital Platform — Discovery Service API");
    ResponseEntity<String> uiResponse = restTemplate.getForEntity("http://localhost:" + port + "/swagger-ui.html", String.class);
    assertThat(uiResponse.getStatusCode().is2xxSuccessful() || uiResponse.getStatusCode().is3xxRedirection()).isTrue();
}
}
