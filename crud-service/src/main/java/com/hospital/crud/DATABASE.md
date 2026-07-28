# Database reference — crud_db

`crud-service` owns one PostgreSQL database, `crud_db`, with no shared
schema or cross-database foreign keys. Schema is managed exclusively by
Flyway migrations in `src/main/resources/db/migration/` — Hibernate's
`ddl-auto` is set to `validate` only, so the app fails fast at startup if
the entity model and the real schema ever drift apart.

## Tables

### `employees`

The core aggregate. One row per employee.

| Column | Type | Constraints |
|---|---|---|
| `id` | UUID | PK, default `gen_random_uuid()` |
| `employee_code` | VARCHAR(50) | UNIQUE, NOT NULL |
| `first_name` | VARCHAR(100) | NOT NULL |
| `last_name` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(150) | UNIQUE, NOT NULL |
| `department` | VARCHAR(100) | nullable |
| `designation` | VARCHAR(100) | nullable |
| `status` | VARCHAR(30) | NOT NULL, default `PENDING_ACCOUNT`, CHECK constrained to the 6 valid enum values |
| `auth_user_id` | UUID | UNIQUE, nullable — soft reference to `auth_db.users`, **not** a foreign key |
| `created_by` / `updated_by` | UUID | NOT NULL |
| `version` | INTEGER | NOT NULL, default `0` — optimistic lock counter |
| `created_at` / `updated_at` | TIMESTAMPTZ | NOT NULL |

**Indexes**: `status`, `department` (partial, `WHERE department IS NOT NULL`), `auth_user_id` (partial), `created_at DESC`.

**Why `auth_user_id` has no FK**: it points into `auth_db`, a different
database owned by a different service. Cross-database foreign keys aren't
possible in PostgreSQL, and even if they were, they'd violate the
database-per-service boundary. Consistency between the two is achieved
asynchronously via Kafka (`user.account-created` populates this column).

---

### `employee_status_history`

Append-only audit log. One row per status transition — never updated,
never deleted (except via `ON DELETE CASCADE` if the parent employee is
removed).

| Column | Type | Constraints |
|---|---|---|
| `id` | UUID | PK |
| `employee_id` | UUID | FK → `employees.id`, `ON DELETE CASCADE` |
| `from_status` / `to_status` | VARCHAR(30) | NOT NULL, CHECK constrained; `from_status <> to_status` enforced |
| `reason` | VARCHAR(255) | nullable — free text, prefixed `AUTH_ACCOUNT_*` for system-triggered rows |
| `changed_by` | UUID | NOT NULL — actor UUID, or the sentinel `00000000-0000-0000-0000-000000000000` for Kafka-consumer-triggered changes |
| `changed_at` | TIMESTAMPTZ | NOT NULL |

**Indexes**: `(employee_id, changed_at DESC)` for the primary access pattern (one employee's full history); `(to_status, changed_at DESC)` for cross-employee audit queries ("show me every termination this month").

---

### `employee_documents`

Documents attached to an employee (licenses, contracts, IDs).

| Column | Type | Constraints |
|---|---|---|
| `id` | UUID | PK |
| `employee_id` | UUID | FK → `employees.id`, `ON DELETE CASCADE` |
| `document_type` | VARCHAR(80) | NOT NULL — e.g. `PASSPORT`, `MEDICAL_LICENSE` |
| `file_ref` | VARCHAR(512) | NOT NULL — storage key (e.g. S3 object key), **never** a public URL |
| `expiry_date` | DATE | nullable — `NULL` means the document doesn't expire |
| `verified` | BOOLEAN | NOT NULL, default `FALSE` |
| `uploaded_at` | TIMESTAMPTZ | NOT NULL |
| `uploaded_by` | UUID | NOT NULL |

**Unique constraint**: `(employee_id, document_type)` — one document of each type per employee. Remove this if you need version history instead of overwrite-by-delete.

**Indexes**: `employee_id`; `expiry_date` (partial, for compliance sweeps); `verified` (partial, `WHERE verified = FALSE`, for finding unverified backlog).

**Why `file_ref` is a storage key, not a URL**: presigned URLs expire and shouldn't be persisted. The API layer (`StorageService.generateDownloadUrl`) mints a fresh short-lived URL on every read.

---

### `processed_events`

Idempotency ledger for inbound Kafka events. One row per successfully
processed `eventId`.

| Column | Type | Constraints |
|---|---|---|
| `event_id` | VARCHAR(100) | PK — copied verbatim from the event envelope |
| `event_type` | VARCHAR(100) | NOT NULL |
| `processed_at` | TIMESTAMPTZ | NOT NULL |

**Index**: `(event_type, processed_at DESC)` for ops/debugging queries.

**Why this table exists**: Kafka delivery is at-least-once. Without a
dedup ledger, a redelivered `user.deactivated` event could double-write
an `EmployeeStatusHistory` row or attempt an already-completed status
transition. Every consumer checks this table first (`existsByEventId`)
before applying any change, and writes to it only after a successful
apply — all inside the same local transaction as the business change.

**Retention**: rows can be purged after a window at least as long as the
Kafka topic's retention period plus a safety buffer (see the comment in
`V4__create_processed_events_table.sql` for the suggested `DELETE`
statement). Don't purge sooner — replays within the Kafka retention
window must still be deduplicated.

---

## Migration order

```
V1  employees                  base aggregate, no dependencies
V2  employee_status_history    FK → employees
V3  employee_documents         FK → employees
V4  processed_events           standalone, no FK
V5  seed_system_actor          documentation-only, no DDL
```

Flyway applies these in order on every startup. Never edit an already-applied
migration file — add a new `V{n}__description.sql` instead.

## Design principles applied

- **Database-per-service**: `crud_db` is exclusive to this service. No other
  service reads or writes it directly.
- **Optimistic locking everywhere it matters**: `employees.version`
  prevents lost updates on concurrent `PATCH` requests.
- **Append-only audit trail**: `employee_status_history` is never mutated —
  it's the source of truth for "how did this employee get to this status".
- **Soft cross-service references**: `auth_user_id` links to another
  service's data without a hard FK, kept eventually consistent via Kafka.
- **Idempotent consumers**: `processed_events` makes the Kafka consumer
  side safe against redelivery, which is a real and expected occurrence
  with at-least-once delivery semantics.