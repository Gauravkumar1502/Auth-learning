# Security and Scalability Requirements for REST API (Mobile + Web) with JWT (Access/Refresh) and OAuth2 Providers

This document outlines what to add, modify, and improve in the project to harden security and prepare for scale. It is tailored for a Spring Boot/Spring Security stack and your current code structure.

## 1) Authentication and Authorization
- Adopt standard token model
  - Access token: short-lived (5–15 minutes) JWT.
  - Refresh token: long-lived, opaque or JWT, stored server-side for rotation/revocation checks.
  - Token scopes/authorities aligned with Role/Permission entities (RBAC). Consider ABAC for fine-grained policies.
- JWT content and validation
  - Use asymmetric signing (RS256/ES256) with key rotation. Maintain a JWK Set (/.well-known/jwks.json) and include `kid` in JWT header.
  - Minimal claims: `sub`, `iss`, `aud`, `exp`, `iat`, `jti`, and optionally `scope`/`authorities`, `sid` (session id), `ver` (token schema version).
  - Validate `iss` and `aud` strictly. Reject `none` algorithm, enforce algorithm allow-list.
- Refresh token rotation and reuse detection
  - On use, rotate refresh token and invalidate the old one; detect reuse and revoke the entire session family.
  - Store refresh tokens as hashed values (e.g., bcrypt/argon2) with metadata: device id, IP, user agent, createdAt, lastUsed, expiresAt, revokedAt, parentTokenId.
- Device/session binding
  - Bind refresh tokens to device id (mobile) and browser fingerprint (web, privacy-respecting), enforce per-device sessions, with session listing and remote logout.
- OAuth2/OIDC login with providers
  - Support Authorization Code + PKCE for web and mobile. Enforce `state` and `nonce`.
  - Use OIDC where possible to validate ID Tokens, but still create/issue your own API access tokens.
  - Map providers to internal accounts (account linking). First login -> create user record; subsequent logins resolve by provider id; allow linking multiple providers.
  - Restrict scopes to least privilege. Cache provider JWKS with TTL; validate `iss`, `aud`, `exp`, `nonce`.
- Password authentication (if applicable)
  - Hash with BCrypt (>=12) or Argon2id. Enforce password policy and breach check (HIBP k-anonymity). Add MFA (TOTP/WebAuthn) for sensitive actions.

## 2) Token Storage and Delivery
- Web clients
  - Prefer server-set, httpOnly, Secure, SameSite=strict/lax cookies for refresh tokens. Store access token in memory only; never in localStorage.
  - CSRF: If you use cookies for auth, enable CSRF protection and use double-submit or SameSite with CSRF tokens for unsafe methods.
- Mobile clients
  - Store refresh tokens in secure storage (Keychain/Keystore). Pin TLS and validate certificates (where applicable).
- Token introspection/revocation
  - Add endpoints: POST /auth/token, /auth/refresh, /auth/logout, /auth/sessions, /auth/revoke.
  - Maintain server-side token/session store (DB or Redis) for revocation and reuse detection.

## 3) Spring Security Configuration
- Filters and chains
  - Add a JWT authentication filter before UsernamePasswordAuthenticationFilter that validates access tokens on every request.
  - Separate filter chains for public, oauth2, and API endpoints with clear matchers and stateless sessions for API.
- CORS and headers
  - CORS: configure per-environment allow-lists and dynamic origins if needed; disallow wildcard credentials; validate `Vary: Origin`.
  - Security headers: HSTS, X-Content-Type-Options, X-Frame-Options (DENY unless required), Referrer-Policy, Permissions-Policy, Content-Security-Policy for web endpoints.
- Method security
  - Continue using @PreAuthorize with role/permission annotations. Provide a central PermissionEvaluator if ABAC needed.
- Exception handling
  - Implement AuthenticationEntryPoint and AccessDeniedHandler returning standardized JSON errors without stack traces.

## 4) API Design and Hardening
- Versioning: path-based (/api/v1) and plan for deprecation.
- Input validation: Bean Validation (JSR 380) + custom validators; reject unknown fields; size limits.
- Output filtering: Avoid over-exposing entities; use DTOs; never expose sensitive fields.
- Error model: standardized error response with trace id, error code, message, details. No internal messages in prod.
- Rate limiting and abuse prevention
  - Per IP, per user, and per token rate limits (e.g., Bucket4j/Redis). Separate tighter limits for auth endpoints.
  - Brute-force protection for login (progressive delays or captcha after N failures).
- Idempotency
  - For unsafe POSTs that can be retried, support Idempotency-Key header and store keys for a TTL.
- Pagination and limits
  - Enforce max page size; use cursors for large datasets; consistent ordering.
- File uploads
  - Enforce content-type allow-list, max size, antivirus scanning if needed, and store in object storage with pre-signed URLs.

## 5) Data Security
- Secrets management
  - Remove secrets from properties; use Spring Cloud Config/Vault or environment variables, with KMS-backed encryption.
- At-rest encryption
  - Encrypt sensitive columns (e.g., refresh tokens, recovery codes) with envelope encryption.
- Backups and key rotation
  - Backup schedules with restore testing; rotate JWT signing keys and database credentials regularly.

## 6) Observability and Audit
- Structured logging (JSON) with correlation IDs (traceId) propagated via headers (traceparent/b3). Mask PII.
- Metrics: HTTP latency, error rates, auth success/failure, token issuance, cache hit rate, DB pool stats.
- Tracing: OpenTelemetry instrumentation for controllers, service, repository layers.
- Audit trail
  - Record security-sensitive events: login, logout, token refresh, password/OAuth link changes, permission changes, admin actions.

## 7) Performance and Scale
- Stateless API nodes; externalize session/token state to Redis/DB for revocation and rate limiting.
- Caching
  - Use cache for reference data and permission checks; configure eviction and stampede protection.
- Database
  - Connection pooling (HikariCP) tuned; add indexes for lookup fields (user identifiers, token tables, foreign keys).
  - Prevent N+1 with fetch strategies and projections; paginate heavy lists.
- HTTP
  - GZIP/Brotli compression; ETag/Cache-Control for GETs; conditional requests.
- Concurrency and resilience
  - Apply timeouts, retries with jitter where safe, and circuit breakers (Resilience4j) for downstream calls.

## 8) OAuth2/OIDC Provider Integration Details
- Support providers (Google, Apple, GitHub, etc.) via Spring Security oauth2-client.
- Enforce strict redirect URI allow-list; use PKCE for public clients; rotate client secrets and store securely.
- Account linking flow
  - After provider callback, if email matches an existing verified account, prompt/link securely (verify email ownership).
  - Provide UI and endpoints to manage linked identities.

## 9) Testing and Quality Gates
- Security tests
  - Unit/integration tests for JWT filter, token rotation, revocation, and permission checks.
  - Fuzz tests for inputs; tests for rate limiting and CSRF behavior (if cookies are used).
- E2E tests for OAuth2 login flows and logout/refresh flows on web and mobile.
- Static analysis: SpotBugs, Sonar (security hotspots), dependency scanning (OWASP Dependency-Check/Snyk), container image scanning.

## 10) Deployment and Operations
- Containers
  - Minimal base image (distroless/alpine), non-root user, read-only FS, pinned versions. Health/liveness/readiness probes.
- Config per environment with feature flags for risky rollouts.
- Blue/green or canary deployments; rollout strategies with metrics guardrails.
- Horizontal scaling behind a gateway (NGINX/API Gateway) with TLS termination and WAF/DoS protection.
- Database migrations with Flyway/Liquibase and automated rollback plans.
- DR/BCP: RTO/RPO targets defined; regular game-days to test recovery.

## 11) Concrete Action Items for This Repository
- SecurityConfig
  - Add JWT authentication filter and configure stateless API chain.
  - Add custom AuthenticationEntryPoint and AccessDeniedHandler returning JSON.
  - Tighten CORS to environment-driven allow-list; add security headers.
- Token service
  - Implement JwtService with asymmetric keys and JWK endpoint; schedule for key rotation.
  - Implement RefreshToken entity/store with rotation + reuse detection, tied to device sessions.
- AuthController
  - Add endpoints: /auth/login, /auth/refresh, /auth/logout, /auth/sessions, /auth/revoke, /auth/keys (JWKS read-only).
  - Standardize response bodies and error codes.
- OAuth2
  - Configure spring-security oauth2-client for providers; implement success/failure handlers; account linking.
- Rate limiting
  - Integrate Bucket4j or Spring Cloud Gateway rate limits (Redis backend).
- Exception handling
  - Global @ControllerAdvice to standardize error responses and hide internals in prod.
- Auditing
  - Add audit events for authentication and authorization changes.
- Documentation
  - Provide OpenAPI/Swagger docs with security schemes (bearer, oauth2), and examples; publish postman collection.
- CI/CD
  - Add tests and static analysis; disallow merging on failing security gates.

## 12) Data Model Additions (suggested)
- refresh_tokens table: id, user_id, hashed_token, device_id, user_agent, ip, created_at, last_used_at, expires_at, revoked_at, parent_id, session_family_id, jti.
- oauth_identities table: id, user_id, provider, provider_user_id, email_verified, linked_at, last_login_at.

## 13) Threats and Mitigations
- Token theft: httpOnly cookies (web), secure storage (mobile), short-lived access tokens, rotation + reuse detection.
- CSRF: enable and validate if cookies used; SameSite and CSRF tokens.
- Replay: include `jti` and maintain a short-lived replay cache for critical actions if needed.
- Misconfiguration: strict `aud`/`iss` checks; alg allow-list; deny `none`.
- DoS: rate limiting, timeouts, input size limits, WAF.
- SSRF/XXE: disable entity expansion; validate outbound calls; use allow-lists.

---

Checklist (short):
- [ ] JWT with RS256 + JWKs + rotation + strict validation.
- [ ] Refresh token rotation + reuse detection + server-side store.
- [ ] OAuth2/OIDC with PKCE, strict redirect URIs, account linking.
- [ ] Harden SecurityConfig (filters, headers, CORS, exception handlers).
- [ ] Rate limiting and brute-force protection.
- [ ] Centralized error handling and standardized responses.
- [ ] Observability: logs, metrics, tracing, audit.
- [ ] DB indexes, pagination, caching; resilience patterns.
- [ ] OpenAPI with security schemes; CI security gates.
- [ ] Secrets management and per-env configs.
