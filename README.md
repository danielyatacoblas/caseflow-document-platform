# CaseFlow Document Platform

## Objetivo del proyecto

Demostrar un workspace documental Full Stack para expedientes, archivos,
búsqueda y aprobaciones. El backend Java 21 coordina PostgreSQL, MinIO y
OpenSearch; la consola React presenta el ciclo de revisión, los SLA y la
indexación desde una interfaz responsiva.

## Evidencia visual

![Workspace CaseFlow](docs/screenshots/dashboard-desktop.png)

| Arquitectura | Flujo funcional | GitFlow |
|---|---|---|
| ![Arquitectura](diagrams/rendered/architecture.svg) | ![Flujo](diagrams/rendered/flow.svg) | ![GitFlow](diagrams/rendered/gitflow.svg) |

Disponible también la [vista móvil](docs/screenshots/dashboard-mobile.png).

## Consola web

```bash
cd frontend
npm ci
npm run dev
```

La UI abre en `http://localhost:5176` y enruta la API hacia
`http://localhost:8092`.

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
