# Literature Review Harness

A Java Spring Boot web application for managing literature reviews. Upload PDFs, extract metadata, tag and categorize papers, run keyword analysis, and generate literature review reports — all governed by a software engineering harness methodology with automated quality gates.

## Features

- **PDF Upload & Metadata Extraction** — Upload papers and auto-extract title, authors, and abstract via Apache PDFBox
- **Tag & Categorize** — Organize literature with tags and category assignment
- **Keyword Analysis** — Extract and analyze keywords from papers
- **Report Generation** — Generate literature review reports from analyzed papers
- **Quality Gates** — Integrated Checkstyle, SpotBugs, JaCoCo, and optional OWASP dependency scanning
- **CI/CD Ready** — GitHub Actions matrix build across Java 17 and 21

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.9+

### Build & Run

```bash
# Build with quality checks (legacy profile)
mvn clean verify

# Build with strict quality checks
mvn clean verify -Pharness-new

# Run the application
mvn spring-boot:run
```

The app runs on `http://localhost:8080`. H2 console available at `/h2-console`.

### Quality Profiles

| Profile | Checkstyle | JaCoCo | Behavior |
|---|---|---|---|
| `harness-legacy` (default) | Relaxed | 60% min | Warn only |
| `harness-new` | Strict | 80% min | Halts on failure |

### Additional Profiles

```bash
mvn clean verify -Parchunit        # Architecture tests
mvn clean verify -Psecurity-scan   # OWASP dependency check
```

## API Endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/literature/upload` | Upload a PDF |
| GET | `/api/literature` | List all (filter by `?tag=` or `?category=`) |
| GET | `/api/literature/{id}` | Get one paper |
| PUT | `/api/literature/{id}/tags` | Add tags |
| PUT | `/api/literature/{id}/category` | Set category |
| POST | `/api/literature/{id}/analyze` | Analyze a paper |
| POST | `/api/literature/report` | Generate review report |

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3.4 |
| Database | H2 (JPA/Hibernate) |
| PDF Parsing | Apache PDFBox 3.0.2 |
| Build | Maven |
| Quality | Checkstyle, SpotBugs, JaCoCo, OWASP Dependency Check |
| CI/CD | GitHub Actions |

## Project Structure

```
literature-review-harness/
├── src/main/java/com/example/literature/
│   ├── controller/     # REST API endpoints
│   ├── domain/         # JPA entities
│   ├── repository/     # Spring Data JPA repositories
│   └── service/        # Business logic (Import, Analysis, Report, etc.)
├── harness-collab/     # Software engineering methodology & governance
├── config/             # Checkstyle & SpotBugs rules
└── .github/workflows/  # CI/CD pipeline
```
