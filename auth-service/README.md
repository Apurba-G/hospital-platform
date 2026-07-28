# auth-service

Identity & Access Management service for the Hospital Platform. Sole source of
truth for users, roles, permissions, and tokens. `crud-service` and any other
resource server trust identity asserted via signed JWTs and never call this
service synchronously except for the one profile-enrichment lookup below.

Stack: Java 21, Spring Boot 3.3, PostgreSQL, Redis, Kafka, Flyway.

## Running locally

```bash
docker compose up --build
```

Brings up Postgres, Redis, single-node Kafka (KRaft), and the service on
`:8081`. Swagger UI at `http://localhost:8081/swagger-ui.html`.

Seeded roles: `NURSE`, `DOCTOR`, `HR_ADMIN`, `SYSTEM_ADMIN`, `SERVICE_ACCOUNT`
(see `V12__seed_roles_permissions.sql`). No seed users are created — insert one
manually or drive creation through the `employee.onboarded` consumer flow.

## Endpoints

| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/v1/auth/login` | public | Issue access + refresh token |
| POST | `/api/v1/auth/refresh` | public | Rotate a refresh token for a new access token |
| POST | `/api/v1/auth/logout` | bearer | Revoke a refresh token |
| POST | `/api/v1/auth/password-reset/request` | public | Request a reset link (also used to complete an invite) |
| POST | `/api/v1/auth/password-reset/confirm` | public | Set a new password from a reset token |
| POST | `/api/v1/auth/change-password` | bearer | Change password while authenticated |
| GET | `/api/v1/users/{userId}` | bearer (self, `USER_READ`, or `SERVICE_INTROSPECT`) | Profile lookup — this is the Feign target from Architecture Doc s.6 |
| PATCH | `/api/v1/admin/users/{id}/deactivate` | `USER_DEACTIVATE` | Saga trigger, Architecture Doc s.8.2 |
| GET | `/.well-known/jwks.json` | public | Public signing keys for resource servers |
| POST | `/api/v1/admin/keys/rotate` | `ROLE_MANAGE` | Manually trigger signing-key rotation |

Every response — success or error — uses the shared envelope from the
Architecture Doc (s.5.3): `{success, data|error, timestamp}`.

## How this addresses the risks flagged in the Architecture Bible

**JWT signing key blast radius.** Signing goes through `SigningKeyProvider`,
an interface, not a hardcoded key. The default `DatabaseSigningKeyProvider`
persists an RSA keypair per `kid`, publishes only public keys via
`/.well-known/jwks.json`, and supports rotation (`POST /admin/keys/rotate`)
with a configurable grace period so in-flight tokens don't fail validation
mid-rotation. In production, swap this implementation for one backed by a
KMS asymmetric key or Vault Transit engine — every caller already goes
through the interface, so nothing else changes. See the class-level comment
on `SigningKeyProvider` / `DatabaseSigningKeyProvider`.

**Retry storms from missing circuit breakers.** The Kafka listener container
(`KafkaConfig.kafkaErrorHandler`) uses bounded exponential backoff (1s → 30s,
gives up after ~2 min) and a `DeadLetterPublishingRecoverer`, so a
permanently-failing message goes to `employee-events.DLT` instead of being
retried forever or blocking its partition. Malformed payloads skip retries
entirely and go straight to the DLT.

**Stuck saga states.** `UserEventPublisher` writes to an `outbox_events`
table in the *same local transaction* as the business state change (e.g. the
`User.status = INACTIVE` update and the `user.deactivated` outbox row commit
together, or not at all). A separate `OutboxRelay` polls and ships rows to
Kafka every 2s, using `SELECT ... FOR UPDATE` so multiple replicas can run
the relay concurrently without double-publishing. A crash between "DB
commit" and "Kafka ack" can no longer strand a saga half-applied — the event
is durable the moment the transaction commits.

**Hot-partition locking / god-service fan-in.** Out of scope for this
service specifically (these were flagged against the platform's
higher-fan-in services), but two choices here support the platform-wide
mitigation: (1) `EmployeeEventConsumer` ignores event types it doesn't
recognize rather than erroring, so a schema addition on crud-service's side
can't wedge this consumer group, and (2) `JwtAuthenticationFilter` derives
the authenticated principal entirely from token claims — no per-request DB
read — so this service adds zero synchronous load to any other service's
hot path.

## What's intentionally not here

- **Sending actual emails** (invite/reset links) — `PasswordServiceImpl`
  generates and stores the token but only logs it at `debug`; a
  notification-service would own delivery.
- **KMS/Vault integration** — `DatabaseSigningKeyProvider` is the local/dev
  default; see the class comment for the production swap.
- **Testcontainers-based integration tests** — only focused unit tests
  (`JwtServiceImplTest`, `TokenHasherTest`, `PemUtilsTest`) are included here;
  a full integration suite would spin up Postgres/Redis/Kafka via
  Testcontainers and is a natural next step.
