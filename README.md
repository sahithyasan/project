# Insurance Claims Management API

A Java 17 / Spring Boot REST backend for reporting and managing insurance claims, backed by PostgreSQL.

## Run locally

Requirements: Java 17+, Maven 3.9+, and Docker Compose.

Set `DB_PASSWORD` in your environment before running the application with the
default profile. For local development, store datasource settings in
`src/main/resources/application-local.properties`; this file is ignored by Git
so local credentials are not committed.

```shell
docker compose up -d postgres
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. PostgreSQL connection settings can be overridden with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The application uses Hibernate `ddl-auto=update` for local development.

## Claim workflow

`NEW` → `ASSIGNED` → `UNDER_REVIEW` → `APPROVED` → `SETTLED`, with `ADDITIONAL_INFO_REQUIRED` and `REJECTED` as alternate paths. Customers can submit additional information when requested. Staff can assign, assess, request information, decide, and settle. Managers can retrieve pending-claim and liability totals.

### Example requests

Submit a claim:

```shell
curl -X POST http://localhost:8080/api/claims \
  -H "Content-Type: application/json" \
  -d "{\"customerName\":\"Alex Customer\",\"customerEmail\":\"alex@example.com\",\"policyNumber\":\"POL-1001\",\"incidentDate\":\"2026-01-15\",\"incidentDescription\":\"Water damage in kitchen\",\"incidentLocation\":\"Springfield\",\"estimatedLoss\":2500.00}"
```

Then use the returned `id` for customer, staff, and manager operations:

```text
GET    /api/claims?customerEmail=alex@example.com
GET    /api/claims/{id}
POST   /api/claims/{id}/additional-information
GET    /api/staff/claims?status=NEW
PATCH  /api/staff/claims/{id}/assignment
PATCH  /api/staff/claims/{id}/assessment
POST   /api/staff/claims/{id}/request-information
POST   /api/staff/claims/{id}/decision
POST   /api/staff/claims/{id}/settlement
GET    /api/manager/summary
```

This starter intentionally has no authentication or authorization; add identity and role-based access controls before exposing it beyond a trusted local environment.
