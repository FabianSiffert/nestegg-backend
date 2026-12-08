# Handover: accounts with Firebase Authentication

Starting point for adding accounts to the backend. Written from the web client side on 2026-12-08, after the first web client version (asset and price CRUD) was finished.

## Context

- The web client (`FabianSiffert/nestegg-web`) covers backend `TODO.md` items 4 to 6. Next on the roadmap: accounts, then deployment and a public portfolio demo, then holdings, collections and images.
- Accounts come before holdings and collections on purpose. Once data is scoped per user, every table needs an owner, every query a filter and every endpoint an ownership check. New tables built after this step get that from the start instead of being retrofitted.
- The developer explicitly does not want to write authentication code (no passwords, no session handling).

## Decision

- **Firebase Authentication, with Google as the only sign-in provider, used for auth only.** Spring and PostgreSQL stay; Firebase is not used for hosting, storage or the database.
- The Firebase SDK in the clients handles sign-in, token refresh and staying signed in. Clients send the Firebase ID token as `Authorization: Bearer <token>` on every request.
- The backend verifies that token on every request as an OAuth2 resource server. **No backend-issued sessions or tokens.**
- This replaces the plan in `TODO.md` item 15 (backend verifies a Google ID token once and issues its own session). Rejected because the browser gets no refresh token from Google Identity Services, so the backend would have to manage sessions, expiry and logout itself. Consider recording this as an ADR.
- The same Firebase SDK exists for Android, so a later mobile client authenticates the same way.

## Firebase project

- Project ID: `nestegg-siffertio` (Spark plan, Google Analytics off).
- Authentication enabled with the Google provider only. `localhost` is an authorized domain.
- Web app registered as `nestegg-web`. Its config (`apiKey`, `authDomain`, …) is public and lives in the web client's environment variables; the backend does not need it.

Firebase ID tokens are standard JWTs (RS256):

| Claim | Value |
| --- | --- |
| `iss` | `https://securetoken.google.com/nestegg-siffertio` |
| `aud` | `nestegg-siffertio` |
| `sub` | Firebase user ID (stable per user, use as the external key) |
| `email`, `email_verified` | From the Google account |
| `exp` | About 1 hour after issue; the client SDK refreshes automatically |

Public signing keys: `https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com`.

## Backend tasks

1. **Spring Security as OAuth2 resource server** (`spring-boot-starter-oauth2-resource-server`).
   - Validate issuer **and** audience. Setting only the issuer accepts tokens from other Firebase projects' users if the audience is not checked.
   - Either `issuer-uri` (OIDC discovery) or `jwk-set-uri` plus explicit issuer validation. Verify which works with Spring Boot 4 and the Firebase issuer before relying on discovery.
   - Stateless: no session, CSRF off (no cookies involved).
   - All `/api/**` endpoints require authentication. Keep Swagger UI, `/v3/api-docs` and health checks open as needed.
2. **CORS inside the security filter chain** (`TODO.md` item 14). Otherwise preflight `OPTIONS` requests are rejected with 401 before they reach the existing MVC CORS config in `common/CorsConfig.kt`.
3. **Users.** New table (e.g. `app_user`, since `user` is reserved in PostgreSQL) with ID, Firebase UID (`sub`, unique), email and `created_at`. Create the row on the first authenticated request (just-in-time provisioning).
4. **Ownership.** `owner_id` on `asset` (prices belong to an asset, so they are covered through it). Filter every query by the current user. Another user's asset returns **404, not 403**, so IDs of other users' assets cannot be probed.
5. **Existing data.** Current rows are test data (including invalid currencies like `NQN`). Delete them in the migration or assign them to the developer's user; ask the developer which.
6. **Error responses.** Missing or invalid token: 401 as `ProblemDetail` with `requestId`, like every other error.
7. **OpenAPI.** Add a bearer security scheme and the 401 response to the spec, so it documents the auth requirement. The web client regenerates its types from it.
8. **Tests.** At least: no token returns 401, a valid token creates the user, another user's asset returns 404. `spring-security-test` provides a `jwt()` request post-processor for MockMvc, so tests need no real Firebase tokens.
9. **Update `TODO.md` item 15** to describe this approach.

## What the web client will do afterwards

- Firebase JS SDK with Google sign-in, configured via `VITE_FIREBASE_*` environment variables.
- Login state in the TanStack Router context; a login page; a `beforeLoad` guard on all other routes.
- An openapi-fetch middleware adding `Authorization: Bearer <token>` (fresh token from the SDK on every request).
- Logout in the header; the query cache is cleared on logout so no data of the previous user stays visible.

It relies on: 401 for missing or invalid tokens, 404 for other users' resources, and CORS allowing the `Authorization` header from `http://localhost:5173`.

## Open questions for the developer

- Delete or keep the existing test data (task 5)?
- Store only the Firebase UID, or also email and display name? Less personal data means less to protect once the app is public.
- Record the auth decision as ADR 0003?
