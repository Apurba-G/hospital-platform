# 🏥 Hospital Platform — Enterprise Microservices Architecture

An enterprise-grade, cloud-native Hospital Management Microservices Platform built using **Java 21**, **Spring Boot 3.3.4**, and **Spring Cloud 2023.0.3**.

## 🚀 Key Features & Highlights
- **API Gateway Layer**: Spring Cloud Gateway (Port 8080) with dynamic service discovery and centralized OpenAPI/Swagger UI.
- **Service Registry**: Netflix Eureka Server (Port 8761) for dynamic registration and load balancing.
- **IAM & Security**: Auth Service (Port 8081) featuring RSA 2048 signing key persistence, JWKS public key distribution, and RBAC authorization.
- **Distributed Revocation**: Shared Redis 7 denylist for instant token invalidation across microservices.
- **Event-Driven Saga**: Apache Kafka event streaming with Transactional Outbox pattern & Idempotent Consumer guards.
- **Data Persistence**: Isolated PostgreSQL 16 databases with Flyway SQL migrations.
- **Containerization**: Fully orchestration-ready via Docker Compose (9 containers).
