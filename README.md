# CaseFlow Document Platform

Java 21/Spring Boot case-management backend with PostgreSQL workflow state,
MinIO document storage, OpenSearch full-text search and cursor-based batch
reindexing. Run dependencies with `docker compose up -d`, then `./gradlew bootRun`.
The API listens on `8092`.

## Demonstrated flow

1. `POST /api/v1/cases` creates an optimistic-versioned case.
2. `POST /api/v1/cases/{id}/documents` streams a multipart file to MinIO.
3. A cursor-limited batch indexes case metadata and filenames in OpenSearch.
4. `GET /api/v1/search?q=...` queries title, description and filenames.
5. `GET /api/v1/documents/{id}` streams the original object back to the client.

The local OpenSearch security plugin is disabled only inside Compose. A real
deployment must enable TLS and authentication.
