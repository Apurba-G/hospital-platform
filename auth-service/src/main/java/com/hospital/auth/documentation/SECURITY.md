# Security Model — auth-service

## Password storage

BCrypt (strength 12). Passwords must be 10-128 chars and include upper,
lower, digit, and special character (see `PasswordConstants.PATTERN`).
Last 5 password hashes are retained (`password_history`) and checked on
change/reset to block reuse.

## Tokens

- **Access token**: JWT (HS256), 15 min default validity. Carries `userId`,
  `username`, `email`, `roles`, `permissions`. Stateless — resource servers
  (crud-service) validate the signature locally, no call back to auth-service
  needed on the hot path.
- **Refresh token**: opaque random value, SHA-256 hashed before storage,
  7 day default validity, rotated on every use (`/auth/refresh` revokes the
  old one and issues a new one). Individually revocable (`/auth/logout`) or
  bulk-revocable (`RefreshTokenService.revokeAllForUser`), which is invoked
  automatically on password change and password reset so other sessions are
  logged out immediately.

## Account lockout & rate limiting

Two independent layers:

1. **Per-account lockout** (`LoginAttemptService`) — 5 consecutive failed
   logins locks the account (`users.locked_until`) for 15 minutes, and sends
   an account-locked notification email. Cleared on next successful login.
2. **Per-IP rate limiting** (`RateLimitFilter`, Bucket4j token buckets) —
   throttles `/auth/login` and `/auth/forgot-password` regardless of which
   account is targeted, to slow down credential-stuffing / enumeration.

## Authorization

Spring Security method security (`@PreAuthorize`) on controllers, checking
`hasAuthority(...)` against permission names embedded in the JWT (and, for
requests originating inside this service, resolved fresh from the DB via
`CustomUserDetailsService`). Role names are also exposed as
`ROLE_<name>` authorities for coarser `hasRole(...)` checks if needed.

## Transport / headers

- CORS is explicit allowlist (`security.cors.allowed-origins`), not wildcard.
- CSRF disabled — this is a stateless, token-authenticated API, not
  cookie/session-based.
- Standard security headers via Spring Security defaults (HSTS, X-Content-Type-Options, etc).
