# 2. Commit the OpenAPI spec, kept in sync by a test

Date: 2026-12-04

## Status

Accepted

## Context

Clients generate their API types from the backend's OpenAPI specification. The web client lives in a separate repository and should receive spec changes automatically: a scheduled CI job there downloads the spec from this repository's `main` branch and opens a pull request when it changed (see `docs/web-client-handover.md`). That needs the current spec as a file in this repository. Until now it only existed at runtime under `/v3/api-docs`.

## Decision

The spec is committed as `openapi.json` in the repository root. `OpenApiSpecTest` fetches `/v3/api-docs` through MockMvc and compares it with the file. If they differ, the test overwrites the file and fails. springdoc pretty-prints the spec and sorts its keys (`application.yaml`), so the file is stable between runs and readable in diffs.

## Rejected alternatives

- **springdoc-openapi-gradle-plugin** (`generateOpenApiDocs`). Starts the whole application, including Docker Compose, to download the spec. It is a separate manual step, so the file goes stale when someone forgets it, and its compatibility with Gradle 9 and Spring Boot 4 was not verified.
- **Clients read the spec from a running backend.** Generating client code would require a running backend, and API changes would not show up in any diff.
- **Clients pull the backend repository as a git submodule.** Pulls the whole repository for one file and needs manual updates. This concerns the client side, but it is the reason the spec has to be downloadable on its own.

## Consequences

- After every API change, the first test run fails on purpose. Review the diff of `openapi.json`, commit it and run the tests again.
- The diff of `openapi.json` shows what an API change means for clients.
- The test writes into the working tree, which is unusual for a test.
- The CI workflow runs the tests on every push to `main` and on pull requests, so a forgotten `openapi.json` shows up as a failed build. It only checks; committing the file stays a manual step.
- `servers` in the file says `http://localhost` because MockMvc runs without a real port. Clients ignore it and configure their own base URL.
- `/v3/api-docs` is also pretty-printed and sorted at runtime.
