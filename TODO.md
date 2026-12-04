# TODO

Ordered by dependency: work top to bottom.

## Before the frontend

1. [x] OpenAPI: unique `operationId` per endpoint and one `@Tag` per controller, so generated client code gets readable names
2. [x] Check `/v3/api-docs`: required/nullable fields are correct, `unitPrice` is documented as a string in requests and responses
3. [x] Add the latest price to `AssetResponse` (nullable), so the asset list does not need one price request per asset

## Frontend, first version

4. [ ] Set up the Vite project and generate the API client from the OpenAPI specification
5. [ ] Asset list and asset detail with a price history chart
6. [ ] Forms for assets and prices: map `errors[].code` to form fields, disable submit buttons while a request is running and show a loading indicator (prevents duplicate submissions from double clicks)

## Holdings

7. [ ] ADR: data model for holdings/transactions (quantity, purchase date, price paid, fees)
8. [ ] Migration, entity, service and endpoints for holdings
9. [ ] Calculate position value and portfolio total (endpoint), then revisit JPA relationships (`@ManyToOne`) for cross-asset queries
10. [ ] Frontend: record holdings, portfolio overview

## inv integration

See `docs/inv-integration.md`.

11. [ ] Agree on the URL contract with inv
12. [ ] Migration: `external_source`, `external_id`, `external_url`, `image_url` on `asset`, plus DTO fields
13. [ ] Frontend: `/assets/new` route that prefills the form from query parameters

## Production

14. [ ] Spring Security; enable CORS in the security filter chain (`http.cors { }`), otherwise preflight requests are rejected before reaching the MVC CORS config
15. [ ] Accounts with Google sign-in: the clients (web via Google Identity Services, Android via Credential Manager) send a Google ID token to the backend, which verifies it, creates the user and issues its own session or token. Scope assets and prices per user.
16. [ ] Dockerfile, production profile, add the web client's real origin to `nestegg.cors.allowed-origins` (e.g. via the `NESTEGG_CORS_ALLOWED_ORIGINS` environment variable)
17. [ ] Structured JSON logging (`logging.structured.format.console`)

## Anytime, small

- [ ] Add a `NOTICE` file for the Apache 2.0 license
- [ ] Set `createdAt` from the injected `Clock` instead of `Instant.now()`
- [ ] Validate `currency` against ISO 4217

## Done

- [x] Controller-level tests for the asset endpoints, including error cases handled by `GlobalExceptionHandler`: blank name, malformed JSON, missing field, unknown ID
- [x] Logging: request logging, log levels, correlation ID per request
- [x] Catch-all exception handler returning `ProblemDetail` for unexpected errors (500); it must log the exception itself, since handled exceptions are no longer logged by Spring
