# Architecture — crud-service

## Role in the platform

`crud-service` is a resource server. It owns employee business data and
trusts identity asserted by `auth-service` via signed JWTs. It has:

- **No shared database** with `auth-service` — `crud_db` is exclusive.
- **No synchronous hard dependency** on `auth-service` for routine reads
  or writes — a JWT is self-contained and locally verifiable.
- **One synchronous call** to `auth-service`, wrapped in a circuit
  breaker: fetching a full user profile when the JWT's claims aren't
  enough (see [Feign client](#feign-client--fetching-full-user-profile)).
- **Two Kafka topics** for everything else: `employee-events` (outbound)
  and `user-events` (inbound).

## JWT trust model

`crud-service` never issues, stores, or validates passwords. It validates
JWTs as a stateless OAuth2 resource server:

1. On startup, it fetches `auth-service`'s public key set from
   `AUTH_JWK_SET_URI` (`/.well-known/jwks.json`).
2. Every request's `Authorization: Bearer <token>` is verified against
   that key — signature, expiry, and issuer (`AUTH_ISSUER_URI`).
3. `roles` and `permissions` claims are read directly from the token and
   mapped to Spring Security authorities (`JwtClaimsConverter`) — no
   database lookup needed to authorize a request.
4. The JWT subject (`sub`) claim is the acting user's UUID, used for
   `created_by`/`updated_by`/`changed_by` audit columns.

This means `crud-service` stays fully operational for reads and writes
even if `auth-service` is temporarily degraded — as long as its cached
JWK set is still valid, tokens keep verifying locally with no network
call.

## Kafka event contracts

### Outbound — `employee-events` topic

| Event | Trigger | Consumer |
|---|---|---|
| `employee.onboarded` | `POST /employees` succeeds | `auth-service` — creates a pending user account |
| `employee.status-changed` | `PATCH /employees/{id}/status` succeeds | any interested consumer (analytics, audit) |

Both events are keyed by `employeeId`, guaranteeing all events for one
employee land on the same partition and are consumed in order.

**Publish timing**: always *after* the local database commit, never
before. If the employee record didn't actually save, no event should
claim it did. Publish failures are logged, not thrown — the HTTP
response already succeeded locally and shouldn't be coupled to Kafka's
momentary availability. See [Delivery guarantees](#delivery-guarantees)
below for the production hardening path.

### Inbound — `user-events` topic

| Event | Source | Effect in crud-service |
|---|---|---|
| `user.deactivated` | `auth-service` | Locks the matching employee (`status → INACTIVE`), writes a history row |
| `user.account-created` | `auth-service` | Links `auth_user_id`, flips employee `PENDING_ACCOUNT → ACTIVE` |

Every inbound event carries an `eventId`. Before applying any change, the
consumer checks `processed_events` for that ID — if found, the event is a
replay and is skipped. This makes the consumer safe under Kafka's
at-least-once delivery guarantee.

## Saga — employee onboarding

There's no distributed transaction coordinator across `auth_db` and
`crud_db`. Cross-service consistency for onboarding is a
choreography-based Saga:

```
1. HR Admin creates employee         → crud-service commits (PENDING_ACCOUNT)
2. crud-service publishes            → employee.onboarded
3. auth-service creates User          → commits locally (PENDING_ACTIVATION)
4a. Success → auth-service publishes  → user.account-created
    → crud-service flips employee to ACTIVE
4b. Failure → auth-service publishes  → user.account-creation-failed
    → crud-service flips employee to ONBOARDING_FAILED (compensating action)
```

Each step commits locally and independently. Failure at step 3 doesn't
roll back step 1 — instead it triggers a compensating status change in
`crud-service`, visible to HR as `ONBOARDING_FAILED` for manual follow-up.

## Saga — user deactivation

```
1. Admin deactivates a user in auth-service → commits locally (INACTIVE)
2. auth-service publishes                    → user.deactivated
3. crud-service locks the employee            → status → INACTIVE
                                                 + EmployeeStatusHistory row
```

Idempotent on `eventId` — safe to replay.

## Employee status state machine

Enforced centrally by `StatusTransitionValidator` — every legal move is
declared explicitly; anything not listed is rejected with
`InvalidStatusTransitionException` (HTTP `422`).

```
PENDING_ACCOUNT ──► ACTIVE ──► INACTIVE ──► ACTIVE
       │               │           │
       ▼               ▼           ▼
ONBOARDING_FAILED  ON_LEAVE    TERMINATED
       │               │
       ▼               ▼
PENDING_ACCOUNT    ACTIVE / INACTIVE / TERMINATED
```

`TERMINATED` is a terminal state with no outbound transitions.

## Feign client — fetching full user profile

The one synchronous cross-service call: when `crud-service` needs data
beyond what's in the JWT (e.g. the user's current account status at the
moment of the call, not at token-issue time), it calls
`GET /api/v1/users/{userId}` on `auth-service` via a Feign client.

This call is wrapped with Resilience4j:

- **Circuit breaker** — opens after 50% failures in a 10-call sliding
  window; stays open 10 seconds before allowing test traffic through.
- **Retry** — up to 3 attempts on transient failures
  (`ServiceUnavailable`, `IOException`).
- **Fallback** — returns a minimal "unknown" profile shell rather than
  failing the whole request. The caller degrades gracefully instead of
  hard-failing when `auth-service` is unhealthy.

## Delivery guarantees

The current Kafka publisher is fire-and-forget with logging on failure —
appropriate for this stage, but not maximally durable. The
production-hardened version of this is the **Transactional Outbox
pattern**: write the event to a local `outbox` table in the *same*
transaction as the business change, then relay it to Kafka via a
separate background poller. This guarantees the event is never lost even
if the Kafka broker is unreachable at commit time — it's a follow-up
improvement, not yet implemented.

## Idempotency

Every inbound Kafka consumer is idempotent by design:
`processed_events.event_id` is the primary key, and every handler checks
it before applying a change and writes to it after applying one — inside
the same local transaction. This is required because Kafka guarantees
at-least-once delivery, not exactly-once; redelivery is a normal
operating condition, not an edge case.

## Optimistic concurrency

`employees.version` (JPA `@Version`) protects against lost updates when
two requests modify the same employee concurrently. Every `PATCH`
request must echo the `version` it last read; a mismatch returns `409
CONFLICT` before touching the row, with a clear "reload and retry"
message rather than a raw database exception.