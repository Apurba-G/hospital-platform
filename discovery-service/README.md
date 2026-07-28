
# Hospital Platform — Discovery Service (`discovery-service`)
The **Discovery Service** acts as the central Service Registry and Discovery Server for the Hospital Microservices Architecture. Built with **Spring Boot 3.3.5**, **Spring Cloud Netflix Eureka Server**, and **Java 21**, it enables dynamic client registration, heartbeating, lease management, and load balanced routing across services (such as `auth-service` and `crud-service`).
---
## 🚀 Key Features
1. **Single Annotation Setup**: Uses `@EnableEurekaServer` over Spring Boot 3.3.x for full registry capabilities, dashboard UI, and REST API.
2. **Self-Registration Disabled**: Standalone discovery node with `eureka.client.register-with-eureka: false` and `eureka.client.fetch-registry: false`.
3. **Profile-Aware Configuration**:
    - `application-dev.yml`: Disabled self-preservation (`enable-self-preservation: false`) and aggressive 5-second eviction timer for seamless local development & testing.
    - `application-docker.yml`: Container networking configuration using service hostnames and `prefer-ip-address: true`.
4. **Health & Monitoring**: Integrated Spring Boot Actuator exposing health (`/actuator/health`), metrics, and Eureka status endpoints.
5. **Multi-Stage Docker Support**: Optimized Dockerfile utilizing Maven 3.9 + Java 21 Alpine for lightweight, secure non-root runtime image.
---
## 📁 Directory Structure
```
discovery-service
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com/hospital/discovery
│   │   │       └── DiscoveryServiceApplication.java   # Main entrypoint + @EnableEurekaServer
│   │   └── resources
│   │       ├── application.yml              # Base production/default settings
│   │       ├── application-dev.yml           # Local dev profile settings
│   │       ├── application-docker.yml        # Docker environment settings
│   │       ├── banner.txt                    # Custom ASCII Startup Banner
│   │       └── logback-spring.xml            # Profile-aware logging configuration
│   └── test
│       └── java
│           └── com/hospital/discovery
│               └── DiscoveryServiceApplicationTests.java   # Smoke & Context test suite
├── Dockerfile
├── .dockerignore
├── .gitignore
├── pom.xml
└── README.md
```
---
## ⚙️ Running Locally
### Prerequisites
- **Java 21** or higher installed (`java -version`)
- **Maven 3.8+** installed (`mvn -version`)
### Run with Maven
```bash
# Run using the development profile (recommended for local testing)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Once started, open your browser to access the Eureka Dashboard:
👉 **[http://localhost:8761](http://localhost:8761)**
---
## 🐳 Running with Docker
### Build Docker Image
```bash
docker build -t hospital/discovery-service:latest .
```
### Run Container
```bash
docker run -d -p 8761:8761 --name discovery-service hospital/discovery-service:latest
```
---
## 📡 Endpoints Overview
|
Endpoint
|
Description
|
|
---
|
---
|
|
`GET /`
|
Eureka Dashboard UI
|
|
`GET /eureka/apps`
|
Service Registry XML/JSON Data
|
|
`GET /actuator/health`
|
Spring Boot Health Check
|
|
`GET /actuator/info`
|
Application Info
|
---
## 🤝 Inter-Service Integration
Client services (`auth-service`, `crud-service`) register with this server by including `spring-cloud-starter-netflix-eureka-client` and adding the following configuration in their `application.yml`:
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
```