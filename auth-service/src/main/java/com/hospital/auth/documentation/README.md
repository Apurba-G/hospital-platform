# auth-service

Identity and access management microservice for the Hospital Platform.
Owns users, roles, permissions, refresh tokens, and password lifecycle
(change / forgot / reset), and is the sole issuer of the signed JWTs that
`crud-service` and other resource servers trust.

## Responsibilities

- User registration & authentication (username/password)
- RBAC: roles and permissions, many-to-many, seeded on boot
- JWT access tokens (short-lived, self-contained: userId, roles, permissions)
- Opaque, rotating refresh tokens (hashed at rest, revocable individually or in bulk)
- Password change / forgot / reset, with reuse prevention (last 5 passwords)
- Account lockout after repeated failed logins, with rate limiting on
  `/auth/login` and `/auth/forgot-password`

## Running locally

```bash
docker-compose up -d          # postgres + redis + mailhog
./mvnw spring-boot:run
```

Swagger UI: http://localhost:8081/swagger-ui.html

## Configuration

See `application.yml` for the full list of environment variables
(`DB_URL`, `JWT_SECRET`, `REDIS_HOST`, `MAIL_HOST`, etc). Nothing
security-sensitive has a real default in `prod`.

## Related documents

- `API.md` — endpoint reference
- `SECURITY.md` — auth/session/lockout model
- `JWT-CONTRACT.md` — claim shape contract consumed by crud-service
