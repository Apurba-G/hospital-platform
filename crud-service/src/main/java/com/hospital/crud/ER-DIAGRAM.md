# Entity relationship diagram — crud_db

```mermaid
erDiagram
    EMPLOYEES ||--o{ EMPLOYEE_STATUS_HISTORY : has
    EMPLOYEES ||--o{ EMPLOYEE_DOCUMENTS : has

    EMPLOYEES {
        uuid id PK
        string employee_code UK
        string first_name
        string last_name
        string email UK
        string department
        string designation
        string status
        uuid auth_user_id UK "soft ref to auth_db.users - no FK"
        uuid created_by
        uuid updated_by
        int version
        timestamp created_at
        timestamp updated_at
    }

    EMPLOYEE_STATUS_HISTORY {
        uuid id PK
        uuid employee_id FK
        string from_status
        string to_status
        string reason
        uuid changed_by
        timestamp changed_at
    }

    EMPLOYEE_DOCUMENTS {
        uuid id PK
        uuid employee_id FK
        string document_type
        string file_ref
        date expiry_date
        boolean verified
        timestamp uploaded_at
        uuid uploaded_by
    }

    PROCESSED_EVENTS {
        string event_id PK
        string event_type
        timestamp processed_at
    }
```

## Notes

- **`PROCESSED_EVENTS`** is intentionally disconnected from the other
  three tables — it's an idempotency ledger for inbound Kafka events, not
  part of the employee domain model. It has no foreign key to
  `EMPLOYEES` because a single event (e.g. `user.deactivated`) is
  identified by its own `eventId`, independent of which employee it ends
  up affecting.

- **`EMPLOYEES.auth_user_id`** is drawn as `UK` (unique key) rather than
  `FK` — it references a row in `auth_db.users`, a separate database
  owned by `auth-service`. PostgreSQL cannot enforce a foreign key across
  databases, so this link is maintained by application logic and kept
  eventually consistent via the `user.account-created` Kafka event. See
  `ARCHITECTURE.md` for how that Saga works.

- Both `EMPLOYEE_STATUS_HISTORY` and `EMPLOYEE_DOCUMENTS` cascade-delete
  when their parent `EMPLOYEES` row is deleted (`ON DELETE CASCADE`) —
  except that employee deletion itself is blocked at the application
  layer if any attached document is `verified = true` (see
  `DATABASE.md` and `API.md` for the exact guard behavior).

## Rendering

This diagram uses [Mermaid](https://mermaid.js.org) syntax. It renders
automatically on GitHub, GitLab, and most modern Markdown viewers. To
view it standalone, paste the code block content into the
[Mermaid Live Editor](https://mermaid.live).