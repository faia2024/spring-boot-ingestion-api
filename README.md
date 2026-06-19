# Spring Boot Event Ingestion API

A small, production-minded REST API built with Java 21 and Spring Boot 3. It accepts JSON events, records server-assigned metadata, and lets clients retrieve accepted events while the process is running.

## API

### Ingest an event

```http
POST /api/v1/events
Content-Type: application/json

{
  "source": "billing-service",
  "eventType": "invoice.created",
  "payload": {
    "invoiceId": "inv_123",
    "amount": 99.99
  }
}
```

The service returns `201 Created`, a `Location` header, and an event object including the generated UUID, UTC receipt time, and `accepted` status.

### Retrieve an event

```http
GET /api/v1/events/{id}
```

Unknown IDs return an RFC 9457 `ProblemDetail` response with HTTP `404`. Invalid request bodies return `400` responses with field-level error details.

## Run locally

Prerequisites: Java 21 and Maven 3.9+.

```bash
mvn spring-boot:run
```

The API listens on `http://localhost:8080` by default. Set `PORT` to override it:

```bash
PORT=9000 mvn spring-boot:run
```

On PowerShell:

```powershell
$env:PORT = 9000
mvn spring-boot:run
```

Try it:

```bash
curl -i -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{"source":"billing-service","eventType":"invoice.created","payload":{"invoiceId":"inv_123"}}'
```

## Test and build

```bash
mvn verify
mvn package
```

The suite contains unit tests with a fixed `Clock` and MVC integration tests for valid ingestion, validation failures, missing events, retrieval, and readiness.

## Operational endpoints

Spring Boot Actuator provides these endpoints:

- `GET /actuator/health` — overall application health.
- `GET /actuator/health/liveness` — whether the process is alive.
- `GET /actuator/health/readiness` — whether the instance is ready for traffic.
- `GET /actuator/metrics` — available JVM and HTTP metric names.

Only `health`, `info`, and `metrics` are exposed over HTTP. In a public production service, restrict `metrics` to an internal network or protect it with authentication.

## Docker

The multi-stage Dockerfile builds the JAR in a Maven image and runs it from a smaller Java 21 JRE image.

```bash
docker build -t ingestion-api .
docker run --rm -p 8080:8080 ingestion-api
```

Verify the container:

```bash
curl http://localhost:8080/actuator/health/readiness
```

## DigitalOcean App Platform deployment

1. Push this repository to GitHub and make `main` the deployment branch.
2. In DigitalOcean, create an **App** and select the GitHub repository.
3. Configure it to build from the `Dockerfile`, expose HTTP port `8080`, and deploy from `main`.
4. Set the health-check path to `/actuator/health/readiness`.
5. Put runtime secrets in DigitalOcean encrypted environment variables. Do not commit them to this repository.
6. Deploy, inspect deployment/runtime logs, then call the generated HTTPS URL's health and event endpoints.

The included GitHub Actions workflow runs `mvn verify` for every pull request and every push to `main`.

## Deliberate limitation

Events live only in a thread-safe in-memory map. They are lost when the application restarts, and separate instances do not share them. For durable production ingestion, replace the map with a repository backed by DigitalOcean Managed PostgreSQL and add database migrations.
