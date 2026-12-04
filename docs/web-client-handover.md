# Handover: nestegg web client

Starting point for building the nestegg web client in its own repository. Written from the backend side; everything about the API below is verified against the backend as of 2026-12-04.

## Context

- nestegg is a personal investment tracker (securities, crypto, collectibles, real estate, cash). Prices are entered by hand; their history is shown as a chart.
- Backend: Spring Boot REST API in `FabianSiffert/nestegg-backend` (Kotlin, PostgreSQL). Web and mobile clients live in separate repositories.
- The developer is an experienced Android developer with React experience, learning backend and full-stack development. This is a learning project, built by pair programming: explain non-obvious concepts, prefer understandable solutions over magic.

## Decisions already made

- **React + TypeScript + Vite**, with **TanStack Query** for server state (loading, caching, mutations). React was chosen over Vue/Svelte to keep the number of new things small.
- **Generated types, hand-written calls.** Types come from the backend's OpenAPI spec, so a backend change shows up as TypeScript compile errors instead of runtime bugs.
  - Recommended stack, confirm with the developer before installing: `openapi-typescript` (types only), `openapi-fetch` (thin typed `fetch` wrapper) and `openapi-react-query` (TanStack Query bindings from the same project).
- **The spec reaches the frontend automatically via CI**, not by copying and not via a git submodule (rejected: pulls the whole backend repo for one file, manual updates, easy to forget `--recurse-submodules`).

## Spec sync plan

1. The backend commits its spec as `openapi.json` in the repository root. A backend test regenerates it and fails when it is outdated, so `main` always has the current spec.
2. Frontend scripts:
   - `api:update`: download `openapi.json` from the backend's `main` branch (raw GitHub URL) into the frontend repo, e.g. `openapi/openapi.json`. Committed.
   - `api:generate`: run `openapi-typescript` on it, e.g. into `src/api/schema.d.ts`. Committed, so API changes are visible in diffs.
3. Workflow `api-spec-sync`: runs on a schedule (e.g. daily) and on `workflow_dispatch`. Runs both scripts and, if anything changed, opens a PR "Update API spec" (e.g. with `peter-evans/create-pull-request`).
4. CI on every PR: `npm ci`, check that `api:generate` produces no diff, `tsc --noEmit`, lint, tests, build. A red build on the sync PR shows exactly which code a backend change breaks.
5. Document the flow and the reasoning in the frontend README. This setup is also meant as a portfolio showcase.

Pitfall: PRs opened with the default `GITHUB_TOKEN` do not trigger other workflows, so CI would not run on the sync PR. Use a fine-grained PAT or a GitHub App token for the PR step, or run the type check inside the sync workflow itself.

Open: whether the backend repo is public. If private, the download needs a token stored as a secret.

## API essentials

Full contract: `openapi.json`, or Swagger UI at `http://localhost:8080/swagger-ui.html` while the backend runs.

- Base path `/api/v1`. Local backend: `http://localhost:8080`. Ignore `servers` in the spec (it says `http://localhost`); configure the base URL via an env variable such as `VITE_API_BASE_URL`.
- CORS allows `http://localhost:5173`, the Vite default port. Keep that port or ask for the backend config to be extended.
- No authentication yet, no pagination.

Endpoints:

| Method | Path | Notes |
| --- | --- | --- |
| `GET` | `/assets` | Newest first. Each asset includes `latestPrice` (`unitPrice`, `recordedAt`) or `null` |
| `POST` | `/assets` | `201` with the created asset |
| `GET` / `PUT` / `DELETE` | `/assets/{assetId}` | `DELETE` also deletes the asset's prices |
| `GET` | `/assets/{assetId}/prices` | Oldest first, ready for a chart |
| `POST` | `/assets/{assetId}/prices` | `201` with the created price |
| `GET` / `PUT` / `DELETE` | `/assets/{assetId}/prices/{priceId}` | |

Data rules:

- **Prices are strings** in responses (e.g. `"340.5"`) to avoid floating point loss. Send them as strings too; the spec documents them as strings. Convert to `number` only for display and charts, never for money arithmetic.
- **`PUT` replaces the whole resource.** Send every field; an omitted optional field becomes `null`.
- Nullable fields (`notes`, `note`, `latestPrice`) are always present in responses, as a value or `null`. The generated types reflect that (`string | null`, not optional).
- Timestamps are ISO-8601 instants. A price's `recordedAt` in the future (beyond a few minutes of tolerance) is rejected.
- `AssetType`: `SECURITY`, `CRYPTO`, `COLLECTIBLE`, `REAL_ESTATE`, `CASH`, `OTHER`.
- Validation: `name` not blank, max 200; `currency` three uppercase letters (`^[A-Z]{3}$`); `notes` / `note` max 2000; `unitPrice` ≥ 0, max 16 integer and 8 fraction digits.

Errors (`application/problem+json`, RFC 9457):

- Every error has `status`, `title`, `detail` and `requestId`. Show `requestId` in generic error messages; it matches the backend logs.
- `404`: unknown asset or price.
- `400`: `errors[]` with `field`, `code` and `message`. Map `field` to the form field and show your own text based on `code`; `message` is for debugging only. `field: null` means a form-level error.
- Codes: Bean Validation names (`NotBlank`, `Size`, `Pattern`, `PositiveOrZero`, `Digits`), `InvalidValue` (missing or wrongly typed field, invalid UUID in the path), `MalformedBody` (invalid JSON), `PastOrPresent` (`recordedAt` in the future).

## First tasks

From the backend's `TODO.md`:

1. Set up the Vite project, the spec sync and the generated API client.
2. Asset list and asset detail with a price history chart.
3. Forms for assets and prices: map `errors[].code` to form fields, disable submit buttons while a request runs and show a loading indicator, which prevents duplicate submissions from double clicks.

Later: holdings and portfolio overview, once the backend has them; a `/assets/new` route that prefills the asset form from query parameters for the inv integration (see `docs/inv-integration.md` in the backend repo; the URL contract is not agreed yet).

## Open questions for the developer

- Repository name (e.g. `nestegg-web`).
- Is the backend repo public?
- Routing (React Router or TanStack Router), styling or component library, chart library (e.g. Recharts), testing setup (e.g. Vitest, Testing Library, MSW).

## Prerequisite in the backend

`openapi.json` must be committed and pushed to `main` before the sync can download it.
