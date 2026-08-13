<p align="center">
  <img src="docs/screenshots/dashboard-desktop.png" alt="Workspace documental CaseFlow" width="820">
</p>

<h1 align="center">CaseFlow Document Platform</h1>

<p align="center"><i>Expedientes, archivos, transiciones e indexación full-text
con límites claros entre base de datos, objetos y buscador.</i></p>

<p align="center">
  <a href="https://github.com/danielyatacoblas/caseflow-document-platform/actions/workflows/ci.yml"><img src="https://github.com/danielyatacoblas/caseflow-document-platform/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/MinIO-object_storage-C72E49?logo=minio&logoColor=white" alt="MinIO">
  <img src="https://img.shields.io/badge/OpenSearch-full_text-005EB8?logo=opensearch&logoColor=white" alt="OpenSearch">
  <img src="https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black" alt="React 19">
  <img src="https://img.shields.io/badge/pruebas-3_aprobadas-2EAD33" alt="3 pruebas">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-MIT-blue" alt="MIT"></a>
</p>

---

## Qué es

Guardar un expediente completo como una fila o meter archivos binarios en la
misma base que el workflow vuelve costosa cada consulta y mezcla
responsabilidades. Al mismo tiempo, un buscador no debe convertirse en la
fuente de verdad de un caso.

**CaseFlow separa esas necesidades:** PostgreSQL conserva metadatos, estados y
versiones; MinIO almacena el contenido original; OpenSearch indexa texto y
nombres. Un lote con cursor reconstruye el índice sin cargar todo en memoria y
puede continuar desde un punto conocido.

---

## Probar el workspace sin infraestructura

```bash
git clone https://github.com/danielyatacoblas/caseflow-document-platform.git
cd caseflow-document-platform/frontend
npm ci
npm run dev
```

Abrir `http://localhost:5176`. La pantalla usa expedientes ficticios y
permanece funcional en modo demostración mientras la API de `8092` esté
apagada.

---

## Funcionalidades

1. Creación y consulta de expedientes con versión optimista.
2. Transiciones explícitas del workflow.
3. Upload multipart en streaming hacia MinIO.
4. Download del objeto original conservando tipo y tamaño.
5. Metadatos documentales en PostgreSQL, sin binarios en la tabla.
6. Búsqueda por título, descripción y nombre de archivo.
7. Reindexación por lotes limitada y reanudable mediante cursor.
8. Flyway, Docker Compose, health, CI y workspace React responsivo.

---

## Capturas

| Pantalla | Claro | Oscuro |
|---|---|---|
| Workspace | ![Workspace claro](docs/screenshots/01-workspace-light.png) | ![Workspace oscuro](docs/screenshots/01-workspace-dark.png) |
| Expedientes | ![Expedientes claro](docs/screenshots/02-expedientes-light.png) | ![Expedientes oscuro](docs/screenshots/02-expedientes-dark.png) |
| Documentos | ![Documentos claro](docs/screenshots/03-documentos-light.png) | ![Documentos oscuro](docs/screenshots/03-documentos-dark.png) |
| Aprobaciones | ![Aprobaciones claro](docs/screenshots/04-aprobaciones-light.png) | ![Aprobaciones oscuro](docs/screenshots/04-aprobaciones-dark.png) |
| Búsqueda | ![Búsqueda clara](docs/screenshots/05-busqueda-light.png) | ![Búsqueda oscura](docs/screenshots/05-busqueda-dark.png) |

<p align="center"><img src="docs/screenshots/dashboard-mobile.png" alt="CaseFlow móvil" width="230"></p>

---

## Arquitectura y flujo

<p align="center">
  <img src="diagrams/rendered/architecture.svg" alt="Arquitectura CaseFlow" width="820">
</p>

<p align="center">
  <img src="diagrams/rendered/flow.svg" alt="Flujo de revisión CaseFlow" width="820">
</p>

Los diagramas son reproducibles con `pwsh scripts/render-diagrams.ps1`.

---

## Decisiones de diseño

- **PostgreSQL es la fuente de verdad** de estados y metadatos.
- **MinIO recibe streams**, evitando copiar el documento completo varias veces
  dentro de la JVM.
- **OpenSearch es una proyección reconstruible**, no el registro oficial.
- **Las transiciones reciben versión esperada** para no pisar revisiones
  concurrentes.
- **La reindexación usa cursor y límite**, por lo que reiniciar el proceso no
  exige comenzar desde cero ni leer todos los casos.
- **El plugin de seguridad de OpenSearch solo se desactiva en Compose**; no es
  una recomendación de producción.

Los ADR están indexados en [`docs/README.md`](docs/README.md).

---

## Instalación completa

Requiere Java 21, Docker y Node.js 24.

```bash
docker compose up -d
./gradlew bootRun
```

La API escucha en `http://localhost:8092`; Compose inicia PostgreSQL, MinIO y
OpenSearch.

```bash
curl -X POST http://localhost:8092/api/v1/cases +  -H "Content-Type: application/json" +  -d '{"title":"Revisión contractual","description":"Expediente sintético"}'

curl -X POST http://localhost:8092/api/v1/cases/{caseId}/documents +  -F "file=@contrato.pdf"

curl "http://localhost:8092/api/v1/search?q=contrato&limit=10"
```

---

## API

| Método | Ruta | Uso |
|---|---|---|
| `POST` | `/api/v1/cases` | Crear expediente |
| `GET` | `/api/v1/cases/{id}` | Consultar estado y versión |
| `POST` | `/api/v1/cases/{id}/transitions` | Cambiar estado |
| `POST` | `/api/v1/cases/{id}/documents` | Subir documento |
| `GET` | `/api/v1/documents/{id}` | Descargar original |
| `GET` | `/api/v1/search?q=...` | Búsqueda full-text |

---

## Pruebas, comandos y stack

```bash
./gradlew clean test
cd frontend && npm ci && npm test && npm run build
```

| Comando | Resultado |
|---|---|
| `docker compose up -d` | PostgreSQL, MinIO y OpenSearch |
| `./gradlew bootRun` | API documental |
| `./gradlew clean test` | Workflow y límites de aplicación |
| `npm test` | Workspace y modo demostración |
| `pwsh scripts/verify.ps1` | Verificación integral |

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4.1 |
| Metadatos | PostgreSQL, JPA, Flyway |
| Objetos | MinIO |
| Búsqueda | OpenSearch |
| Frontend | React 19, TypeScript 7, Vite 8 |
| Pruebas | JUnit, Spring Boot Test, Vitest |

---

## GitFlow

El gráfico representa el historial real hasta `v0.3.0`, con ramas, merges
`--no-ff`, hotfix, releases, tags y retorno hacia `develop`.

<p align="center">
  <img src="diagrams/rendered/gitflow.svg" alt="GitFlow CaseFlow" width="760">
</p>

`main` contiene releases; `develop` integra; las ramas `feature/*`,
`docs/*`, `fix/*`, `hotfix/*` y `release/*` preservan la intención del
cambio. Los merges son `--no-ff` y cada release tiene tag.

---

## Estructura

```text
caseflow-document-platform/
├── src/main/java/              # Casos, documentos, búsqueda y API
├── src/main/resources/         # Configuración y Flyway
├── src/test/                   # Pruebas del servicio de aplicación
├── frontend/                   # Workspace React
├── docs/adr/                   # Límites e indexación reanudable
├── docs/screenshots/           # Evidencia desktop/móvil
├── diagrams/                   # Mermaid y renders
├── scripts/                    # Verificación y diagramas
├── compose.yaml                # PostgreSQL, MinIO y OpenSearch
└── .github/workflows/ci.yml    # CI backend + frontend
```

---

## Autor

[Daniel Yataco Blas](https://github.com/danielyatacoblas) — autor principal
del diseño, implementación, pruebas y documentación.

## Licencia

[MIT](LICENSE) · Daniel Yataco Blas
