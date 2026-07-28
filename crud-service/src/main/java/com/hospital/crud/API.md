# API reference — crud-service

All endpoints are prefixed `/api/v1`. All responses use the standard
envelope (see [Response envelope](#response-envelope)). All endpoints
except `/actuator/health` and `/actuator/info` require a valid `Bearer`
JWT issued by `auth-service`.

Live interactive docs: `GET /swagger-ui.html` (springdoc-openapi).

---

## Employee endpoints

### Create employee

```
POST /api/v1/employees
```

**Required role**: `HR` or `ADMIN`

**Request body**

```json
{
  "employeeCode": "EMP-1042",
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@hospital.org",
  "department": "Cardiology",
  "designation": "Nurse"
}
```

**Response**: `201 Created` — `EmployeeResponse`, status defaults to `PENDING_ACCOUNT`

**Side effects**: publishes `employee.onboarded` to the `employee-events` Kafka topic.

**Errors**: `409 CONFLICT` if `email` or `employeeCode` already exists.

---

### Get employee by ID

```
GET /api/v1/employees/{id}
```

**Required permission**: `EMPLOYEE_READ`

**Response**: `200 OK` — `EmployeeResponse`, or `404 NOT_FOUND`

---

### Get employee by code

```
GET /api/v1/employees/by-code/{code}
```

**Required permission**: `EMPLOYEE_READ`

**Response**: `200 OK` — `EmployeeResponse`, or `404 NOT_FOUND`

---

### List / search employees

```
GET /api/v1/employees?department={dept}&status={status}&page={n}&size={n}&sort={field,dir}
```

**Required permission**: `EMPLOYEE_READ`

**Query params** — all optional:

| Param | Type | Default |
|---|---|---|
| `department` | string | none — no filter |
| `status` | enum | none — no filter |
| `page` | int | `0` |
| `size` | int | `20` (max `100`) |
| `sort` | string | `lastName,asc` |

**Response**: `200 OK` — `Page<EmployeeResponse>`

---

### Update employee

```
PATCH /api/v1/employees/{id}
```

**Required role**: `HR` or `ADMIN`

**Request body** — all fields optional except `version`:

```json
{
  "firstName": "Janet",
  "department": "Oncology",
  "version": 3
}
```

**Response**: `200 OK` — `EmployeeResponse`

**Errors**:
- `409 CONFLICT` — `version` doesn't match the current record (optimistic lock failure)
- `409 CONFLICT` — new `email` already used by another employee
- `404 NOT_FOUND`

---

### Change employee status

```
PATCH /api/v1/employees/{id}/status
```

**Required role**: `HR` or `ADMIN`

**Request body**

```json
{
  "status": "ACTIVE",
  "reason": "Onboarding completed",
  "version": 0
}
```

**Response**: `200 OK` — `EmployeeResponse`

**Side effects**:
- Writes an `EmployeeStatusHistory` row
- Publishes `employee.status-changed` to `employee-events`

**Errors**:
- `422 UNPROCESSABLE_ENTITY` — illegal state transition (see `ARCHITECTURE.md` for the state machine)
- `409 CONFLICT` — stale `version`

---

### Get status history

```
GET /api/v1/employees/{id}/status-history?page={n}&size={n}
```

**Required permission**: `EMPLOYEE_READ`

**Response**: `200 OK` — `Page<EmployeeStatusHistoryResponse>`, newest first

---

### Delete employee

```
DELETE /api/v1/employees/{id}
```

**Required role**: `ADMIN`

**Response**: `204 NO_CONTENT`

**Errors**: `409 CONFLICT` — employee has one or more **verified** documents attached. Revoke verification first, or the deletion is blocked to protect compliance records. Unverified documents cascade-delete automatically.

---

## Employee document endpoints

### Upload document

```
POST /api/v1/employees/{employeeId}/documents
```

**Required role**: `HR` or `ADMIN`

**Request body**

```json
{
  "documentType": "MEDICAL_LICENSE",
  "fileRef": "s3://hospital-docs/emp-1042/license.pdf",
  "expiryDate": "2027-06-30"
}
```

**Response**: `201 Created` — `EmployeeDocumentResponse` (includes a short-lived presigned `downloadUrl`)

**Errors**: `409 CONFLICT` — a document of that `documentType` already exists for this employee (delete the existing one first).

---

### List documents for employee

```
GET /api/v1/employees/{employeeId}/documents
```

**Required permission**: `EMPLOYEE_READ`

**Response**: `200 OK` — `List<EmployeeDocumentResponse>`

---

### Get single document

```
GET /api/v1/employees/{employeeId}/documents/{documentId}
```

**Required permission**: `EMPLOYEE_READ`

**Response**: `200 OK` — `EmployeeDocumentResponse`, or `404 NOT_FOUND` (also returned if the document belongs to a different employee — prevents cross-employee document access via a guessed ID)

---

### Verify document

```
PATCH /api/v1/employees/{employeeId}/documents/{documentId}/verify
```

**Required role**: `ADMIN` only

**Request body**

```json
{ "verified": true }
```

**Response**: `200 OK` — `EmployeeDocumentResponse`

---

### Delete document

```
DELETE /api/v1/employees/{employeeId}/documents/{documentId}
```

**Required role**: `HR` or `ADMIN`

**Response**: `204 NO_CONTENT`

**Errors**: `409 CONFLICT` — verified documents cannot be deleted; revoke verification first.

---

### Documents expiring soon (compliance)

```
GET /api/v1/documents/expiring?withinDays=30
```

**Required role**: `ADMIN`

**Response**: `200 OK` — `List<EmployeeDocumentResponse>` across all employees, sorted by soonest expiry

---

## Response envelope

Every endpoint returns the same wrapper shape:

```json
{
  "success": true,
  "data": { },
  "timestamp": "2026-07-25T10:15:00Z"
}
```

On error:

```json
{
  "success": false,
  "error": {
    "code": "RESOURCE_NOT_FOUND",
    "message": "Employee with id 3a5f9e21 not found",
    "path": "/api/v1/employees/3a5f9e21"
  },
  "timestamp": "2026-07-25T10:16:12Z"
}
```

Validation errors use the richer `ValidationErrorResponse` shape with a
per-field `errors` array instead of a single `message`.

## Error codes

| Code | HTTP status | Meaning |
|---|---|---|
| `RESOURCE_NOT_FOUND` | 404 | Entity doesn't exist |
| `CONFLICT` | 409 | Duplicate, stale version, or blocked-by-guard |
| `DUPLICATE_RESOURCE` | 409 | Email or employee code already in use |
| `INVALID_STATUS_TRANSITION` | 422 | State machine rejected the move |
| `VALIDATION_ERROR` | 400 | Request body failed `@Valid` checks |
| `UNAUTHORIZED` | 401 | Missing or invalid JWT |
| `INTERNAL_ERROR` | 500 | Unexpected server error |

## Authentication

All endpoints (other than health checks) require:

```
Authorization: Bearer <JWT issued by auth-service>
```

Role and permission claims are read directly from the JWT — `roles`
(mapped to `ROLE_*` authorities) and `permissions` (mapped as-is). See
`ARCHITECTURE.md` for the full trust model.