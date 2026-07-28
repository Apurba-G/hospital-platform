# crud-service documentation

This folder contains the internal design and reference documentation for
`crud-service` — the Employee domain microservice of the Hospital Platform.

`crud-service` owns employee business records (identity, department,
designation, status, documents) and trusts identity asserted by
`auth-service` via signed JWTs. It holds no user credentials and makes no
synchronous call on the request path to `auth-service` for routine
operations — the two services are coupled only through a versioned JWT
contract and a Kafka event bus.

## Contents

| Doc | What's in it |
|---|---|
| [`ARCHITECTURE.md`](./ARCHITECTURE.md) | System design — Saga pattern, Kafka event contracts, JWT trust model, resilience strategy |
| [`API.md`](./API.md) | Full REST endpoint reference — routes, request/response shapes, required roles |
| [`DATABASE.md`](./DATABASE.md) | Schema reference — all four tables, constraints, indexes, and the reasoning behind each |
| [`ER-DIAGRAM.md`](./ER-DIAGRAM.md) | Entity relationship diagram (Mermaid) |

## Quick facts

- **Stack**: Java 21, Spring Boot 3.3, PostgreSQL 16, Kafka (KRaft mode)
- **Port**: `8082`
- **Database**: `crud_db` — owned exclusively by this service, no shared schema
- **Auth model**: stateless JWT resource server — no session state, no local user store
- **Async integration**: Kafka topics `employee-events` (outbound) and `user-events` (inbound)
- **API docs (live)**: `http://localhost:8082/swagger-ui.html` once the service is running

## Where to start

If you're new to this service, read `ARCHITECTURE.md` first — it explains
*why* the service is shaped the way it is (database-per-service, Saga
choreography, JWT as the sync contract). `API.md` and `DATABASE.md` are
reference material to come back to once you're changing or calling
specific endpoints.