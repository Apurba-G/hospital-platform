# API Reference — auth-service

Base path: `/api/v1`

All responses are wrapped as:
```json
{ "success": true, "data": { ... }, "timestamp": "..." }
```
or on error:
```json
{ "success": false, "error": { "code": "...", "message": "...", "path": "..." }, "timestamp": "..." }
```

## Auth (`/api/v1/auth`) — public unless noted

| Method | Path | Description |
|---|---|---|
| POST | `/register` | Create a new user account |
| POST | `/login` | Authenticate, returns access + refresh token |
| POST | `/refresh` | Rotate a refresh token for a new pair |
| POST | `/logout` | Revoke a refresh token |
| POST | `/change-password` | **Auth required.** Change password for current user |
| POST | `/forgot-password` | Request a reset email (always 200, no account-existence leak) |
| POST | `/reset-password` | Reset password using a single-use token |

## Users (`/api/v1/users`) — auth required

| Method | Path | Permission | Description |
|---|---|---|---|
| GET | `/me` | any authenticated user | Current user's profile |
| GET | `/{userId}` | `USER_READ` | Get user by id |
| GET | `/` | `USER_READ` | Paginated list |
| PATCH | `/{userId}/roles` | `USER_WRITE` | Replace role assignments |
| PATCH | `/{userId}/deactivate` | `USER_WRITE` | Deactivate account |
| DELETE | `/{userId}` | `USER_DELETE` | Hard delete |

## Roles (`/api/v1/roles`) — auth required, `ROLE_READ` / `ROLE_WRITE`

Standard CRUD: `POST /`, `PUT /{id}`, `GET /{id}`, `GET /`, `DELETE /{id}`.

## Permissions (`/api/v1/permissions`) — auth required, `PERMISSION_READ` / `PERMISSION_WRITE`

Standard CRUD: `POST /`, `PUT /{id}`, `GET /{id}`, `GET /`, `DELETE /{id}`.

## Rate limits

- `/auth/login`: 5 requests / minute / client IP
- `/auth/forgot-password`: 3 requests / 15 minutes / client IP
- Account lockout: 5 consecutive failed logins locks the account for 15 minutes
  (independent of the IP-based rate limit above; tracked per-username on `User`)
