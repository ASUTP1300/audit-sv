# Security Audit MVP

## Project Purpose
A monolithic security audit application designed to perform passive and active security checks on target URLs. It provides a REST API to initiate audits and retrieve reports.

## Non-Goals
- No distributed microservices.
- No reactive programming (WebFlux/Reactor).
- No complex notification systems.

## Architecture
Layered Monolith:
- **Controller**: Handles HTTP requests.
- **Service**: Business logic orchestration.
- **Domain**: Pure business rules and models.
- **Persistence**: Database access via JPA.

Dependencies flow downwards: Controller -> Service -> Domain/Persistence.

## How to run
1. Ensure Java 17 and Docker are installed.
2. Create a local `.env` file with database credentials (see `.gitignore`).
3. Start the database:
   ```bash
   docker compose up -d
   ```
4. Run the application:
   ```bash
   ./gradlew bootRun
   ```

## API overview
- `POST /audits`: Create a new audit.
- `GET /audits/{id}`: Get audit status and findings.
- `GET /audits/{id}/report`: Get the full report (HTML/Markdown).

## Clean Code rules
- One class = one responsibility.
- Methods should be small (10-30 lines).
- No "god classes".
- Descriptive naming.
- No commented-out code.

## Manual E2E Checklist
1. Start the application and database.
2. Create a new audit:
   ```bash
   curl -X POST -H "Content-Type: application/json" -d '{"url": "https://example.com"}' http://localhost:8080/audits
   ```
   - Note the `auditId` from the response.
3. Wait for the worker to pick up the job (check application logs for "Audit job finished").
4. Get the audit status:
   ```bash
   curl http://localhost:8080/audits/{your-audit-id}
   ```
   - Verify the status is `DONE` and there are findings.
5. Get the report:
   ```bash
   curl http://localhost:8080/audits/{your-audit-id}/report
   ```
   - Verify you get an HTML report.
6. Get the report in Markdown:
   ```bash
   curl "http://localhost:8080/audits/{your-audit-id}/report?format=MARKDOWN"
   ```
   - Verify you get a Markdown report.
