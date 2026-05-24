# Automated Business Report Engine

A Spring Boot application that connects to a database, runs scheduled configurable reports (Excel + PDF), and emails them to stakeholders.

## Requirements

- Java 17+
- Maven 3.8+

## Quick Start

```bash
# Install dependencies and run
mvn spring-boot:run --quiet
```

The server starts on port `8080` by default.

## Environment Variables

| Variable              | Default     | Description                          |
|-----------------------|-------------|--------------------------------------|
| `PORT`                | `8080`      | Server port                          |
| `SPRING_PROFILES_ACTIVE` | (none)  | Set to `test` for test mode          |
| `MAIL_HOST`           | `localhost` | SMTP host for email delivery         |
| `MAIL_PORT`           | `25`        | SMTP port                            |
| `MAIL_USER`           | (empty)     | SMTP username                        |
| `MAIL_PASS`           | (empty)     | SMTP password                        |

## API Endpoints

| Method | Endpoint                    | Description                          |
|--------|-----------------------------|--------------------------------------|
| GET    | `/actuator/health`          | Health check (must return 200)       |
| GET    | `/api/reports`              | List all report definitions          |
| POST   | `/api/reports`              | Create/update a report definition    |
| POST   | `/api/reports/run`          | Trigger a report run                 |
| GET    | `/api/reports/jobs/{id}`    | Get job status by ID                 |
| GET    | `/api/reports/schedule`     | Get scheduling configuration         |

### Create a Report
```json
POST /api/reports
{
  "reportId": "monthly_summary",
  "query": "SELECT * FROM sales WHERE month = CURRENT_MONTH",
  "format": "excel",
  "recipients": ["ceo@company.com", "finance@company.com"]
}
```

### Trigger a Report Run
```json
POST /api/reports/run
{
  "reportId": "monthly_summary"
}
```
Returns: `{ "jobId": "<uuid>", "status": "PENDING" }`

### Poll Job Status
```
GET /api/reports/jobs/{jobId}
```
Returns: `{ "jobId": "...", "status": "COMPLETED", "reportId": "monthly_summary", "errorMessage": null }`

Job statuses: `PENDING → RUNNING → COMPLETED | FAILED`

## Architecture

```
┌─────────────────────────────────────┐
│           REST Controllers           │
│   ReportController (/api/reports)    │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│         Service Layer                │
│  ReportExecutionService (async)      │
│  ExcelReportService (Apache POI)     │
│  PdfReportService (iText7)           │
│  EmailService (Spring Mail)          │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│         Persistence Layer            │
│  ReportDefinition (JPA Entity)       │
│  ReportJob (JPA Entity)              │
│  ScheduleConfig (JPA Entity)         │
│  H2 In-Memory DB (test/dev)          │
└─────────────────────────────────────┘
               │
┌──────────────▼──────────────────────┐
│         Scheduled Execution          │
│  ReportScheduler (@Scheduled)        │
│  ThreadPoolTaskExecutor (async jobs) │
└─────────────────────────────────────┘
```

## Running Tests

```bash
mvn test
```

## H2 Console (dev mode)

Visit `http://localhost:8080/h2-console`  
JDBC URL: `jdbc:h2:mem:reportdb`  
Username: `sa`, Password: (empty)

## Design Decisions

- **H2 in-memory DB**: Zero-config for evaluation. Swap `spring.datasource` for Postgres/MySQL in production.
- **Async job execution**: Jobs run in a `ThreadPoolTaskExecutor` pool so `POST /api/reports/run` returns `202 Accepted` immediately.
- **Stub email**: When `SPRING_PROFILES_ACTIVE=test`, mail auto-configuration is excluded and `EmailService` logs instead of sending.
- **camelCase field names**: All JSON fields use camelCase (`reportId`, `jobId`) to match Java conventions as specified.
