# JWT Claim Contract — auth-service → crud-service

This is the versioned contract crud-service (and any other resource server)
relies on to trust access tokens issued by auth-service, without a
synchronous call back to this service on the request path.

## Signing

- Algorithm: **HS256**
- Shared secret: `security.jwt.secret` — must be identical (out-of-band,
  securely distributed) between auth-service and every resource server that
  validates these tokens.
- Issuer (`iss`): `hospital-auth-service`

## Claims

| Claim | Type | Description |
|---|---|---|
| `sub` | string | username |
| `userId` | string (UUID) | canonical user id — this is what crud-service stores as `Employee.auth_user_id` |
| `username` | string | duplicate of `sub`, for convenience |
| `email` | string | user's email at time of token issuance |
| `roles` | string[] | role names, e.g. `["NURSE"]` (without the `ROLE_` prefix) |
| `permissions` | string[] | flattened, de-duplicated permission names across all roles |
| `tokenType` | string | always `"ACCESS"` for tokens issued via login/refresh |
| `iat` / `exp` | number (epoch seconds) | standard JWT claims |

## Compatibility rules

- **Additive-only**: new claims may be added without a version bump; a
  resource server should never fail on an unrecognized claim.
- **No breaking renames**: `userId`, `roles`, `permissions` are load-bearing
  for crud-service's `@PreAuthorize` checks and its `Employee.auth_user_id`
  linkage — renaming or restructuring any of them requires coordinated
  deployment across both services.
- Refresh tokens are **opaque** (not JWTs) and are never sent to, or
  validated by, crud-service — they only ever go to auth-service's
  `/auth/refresh` and `/auth/logout` endpoints.
