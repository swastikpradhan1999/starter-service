# Service Starter Template

A production-ready Java Spring Boot service template designed to serve as the foundation for backend microservices.

## How to Run

### Option 1: Using Docker (Recommended)

**Prerequisites:** Docker installed ([Get Docker](https://docs.docker.com/get-docker/))

```bash
# Using Docker Compose (easiest)
docker-compose up --build

# Or build and run manually
docker build -t service-starter .
docker run -p 8080:8080 service-starter
```

The service will be available at `http://localhost:8080`

**To stop:**
```bash
docker-compose down
# Or Ctrl+C if running manually
```

### Option 2: Running Locally (Requires Java + Maven)

**Prerequisites:**
- Java 17 (required - higher versions may have compatibility issues with Lombok)
- Maven 3.8+

**Installing Dependencies (macOS):**
```bash
# Install Java 17 and Maven via Homebrew
brew install openjdk@17 maven

# Add Java 17 to your shell profile (~/.zshrc or ~/.bash_profile)
echo 'export JAVA_HOME="/opt/homebrew/opt/openjdk@17"' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

**Running:**
```bash
# Set Java 17 (if not already in your profile)
export JAVA_HOME="/opt/homebrew/opt/openjdk@17"
export PATH="$JAVA_HOME/bin:$PATH"

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run
```

Or run the packaged JAR directly:
```bash
java -jar target/service-starter-1.0.0.jar
```

The service starts on port `8080` by default.

### Running Tests

```bash
# With Maven
mvn test

# With Docker (builds and runs tests)
docker build --target builder -t service-starter-test .
```

---

## API Endpoints

### Health Check
```bash
curl http://localhost:8080/health
```

Response:
```json
{
  "status": "UP",
  "version": "1.0.0",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Data Processor Example Endpoint (Idempotent)
```bash
curl -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "123", "value": 42}'
```

Response:
```json
{
  "status": "SUCCESS",
  "requestId": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Idempotency:** Sending the same `userId` + `value` combination will always return the same `requestId`.

---

## Test Cases & Expected Behavior

Below are test scenarios demonstrating the API behavior. These can be verified by running the service or reviewed as documentation of expected functionality.

### Test 1: Health Check Returns Service Status

```bash
curl -s http://localhost:8080/health
```

**Expected Response (HTTP 200):**
```json
{
  "status": "UP",
  "version": "1.0.0",
  "timestamp": "2026-02-13T12:48:48.123Z"
}
```

✅ **Validates:** Service is running and reporting version correctly.

---

### Test 2: Basic Example Request

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1", "value": 100}'
```

**Expected Response (HTTP 200):**
```json
{
  "status": "SUCCESS",
  "requestId": "54577c1f-ae35-4e5e-88ce-814f129aff02"
}
```

✅ **Validates:** Endpoint accepts valid input and returns a unique request ID.

---

### Test 3: Idempotency - Same Input Returns Same Request ID

**First Request:**
```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1", "value": 100}'
```
Response: `{"status":"SUCCESS","requestId":"54577c1f-ae35-4e5e-88ce-814f129aff02"}`

**Second Request (identical input):**
```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1", "value": 100}'
```
Response: `{"status":"SUCCESS","requestId":"54577c1f-ae35-4e5e-88ce-814f129aff02"}`

✅ **Validates:** Same `userId` + `value` returns **identical** `requestId` (idempotent behavior).

---

### Test 4: Different Value Returns New Request ID

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1", "value": 200}'
```

**Expected Response (HTTP 200):**
```json
{
  "status": "SUCCESS",
  "requestId": "6ad16538-dc9e-4188-aed4-5d87ef7de7cf"
}
```

✅ **Validates:** Different `value` generates a **new** `requestId`.

---

### Test 5: Different User ID Returns New Request ID

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user2", "value": 100}'
```

**Expected Response (HTTP 200):**
```json
{
  "status": "SUCCESS",
  "requestId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

✅ **Validates:** Different `userId` generates a **new** `requestId`.

---

### Test 6: Validation Error - Missing userId

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"value": 100}'
```

**Expected Response (HTTP 400):**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "requestId": "1ec6ba59-da91-4e1b-a947-bc5b5b30d536",
  "timestamp": "2026-02-13T14:28:52.780720881Z",
  "details": ["userId: userId is required"]
}
```

> **Note:** The `requestId` here is the **correlation ID** (set by the request filter for tracing), not the idempotency ID. It's always present in responses for debugging purposes.

✅ **Validates:** Missing required field returns 400 with descriptive error and correlation ID.

---

### Test 7: Validation Error - Missing value

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1"}'
```

**Expected Response (HTTP 400):**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "requestId": "def67890-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "timestamp": "2026-02-13T12:50:00Z",
  "details": ["value: value is required"]
}
```

✅ **Validates:** Missing required field returns 400 with descriptive error.

---

### Test 8: Validation Error - Empty Request Body

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{}'
```

**Expected Response (HTTP 400):**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "requestId": "ghi11111-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "timestamp": "2026-02-13T12:50:00Z",
  "details": ["userId: userId is required", "value: value is required"]
}
```

✅ **Validates:** Multiple validation errors are returned together.

---

### Test 9: Malformed JSON

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d 'not valid json'
```

**Expected Response (HTTP 400):**
```json
{
  "error": "INVALID_REQUEST",
  "message": "Malformed JSON request body",
  "requestId": "jkl22222-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "timestamp": "2026-02-13T12:50:00Z"
}
```

✅ **Validates:** Malformed JSON is handled gracefully with clear error message.

---

### Test 10: Request Correlation (X-Request-ID Header)

```bash
curl -s -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -H "X-Request-ID: my-custom-trace-id-12345" \
  -d '{"userId": "user1", "value": 999}' \
  -i | grep -i x-request-id
```

**Expected Response Header:**
```
X-Request-ID: my-custom-trace-id-12345
```

✅ **Validates:** Custom correlation ID is propagated through the request/response cycle.

---

### Test Summary Table

| Test | Scenario | Expected Status | Key Assertion |
|------|----------|-----------------|---------------|
| 1 | Health check | 200 | Returns `status: UP` |
| 2 | Valid POST /example | 200 | Returns `requestId` |
| 3 | Idempotency (same input) | 200 | Same `requestId` returned |
| 4 | Different value | 200 | New `requestId` generated |
| 5 | Different userId | 200 | New `requestId` generated |
| 6 | Missing userId | 400 | Validation error with details |
| 7 | Missing value | 400 | Validation error with details |
| 8 | Empty body | 400 | Multiple validation errors |
| 9 | Malformed JSON | 400 | Graceful error handling |
| 10 | Custom X-Request-ID | 200 | Header propagated |

---

## Design Decisions

### Package Structure

```
com.sugarfit.starter
├── controller/     # REST endpoints - thin layer, delegates to services
├── service/        # Business logic - where the real work happens
├── model/          # DTOs for API request/response contracts
├── config/         # Spring configuration classes
├── filter/         # Servlet filters (request logging, correlation ID)
├── context/        # Thread-local request context
└── exception/      # Global exception handling
```

I chose this structure because it's straightforward and widely understood. Controllers stay thin - they handle HTTP concerns and delegate to services. Services contain business logic and are easy to unit test in isolation. This isn't novel, but that's the point: a template should be familiar to any engineer joining the team.

### Idempotency

The `/example` endpoint implements content-based idempotency:
- Same `userId` + `value` → Same `requestId` returned
- Uses atomic `computeIfAbsent()` to prevent race conditions
- In-memory cache with 10,000 entry limit (clears when exceeded)

This ensures duplicate requests (e.g., client retries) produce consistent responses.

### Request Correlation

Every request gets a unique ID (either from `X-Request-ID` header or auto-generated). This ID:
- Gets attached to all log entries via MDC
- Returns in the response header
- Includes in error responses

This is essential for debugging in distributed systems. When something goes wrong at 3 AM, you need to trace a request across services without guessing.

### Exception Handling

Centralized in `GlobalExceptionHandler`. All exceptions get converted to a consistent error format with the request ID included. This means:
- No leaking stack traces to clients
- Consistent error shape across all endpoints
- Proper HTTP status codes
- Request ID for correlation with logs

### Validation

Using Bean Validation (`@Valid`) for request validation. Keeps validation rules close to the DTOs and avoids scattering null checks throughout the service layer.

### Logging

Logs include request ID in every line. The format is human-readable for local dev but structured enough that it could be parsed. I kept it simple - no JSON logging by default, but the logback config is there to swap in when needed.

### Graceful Shutdown

Configured with `server.shutdown: graceful` and a 30-second timeout. In production, this prevents killing in-flight requests during deployments.

### Containerization

Multi-stage Dockerfile:
1. **Build stage:** Uses Maven image to compile and package
2. **Run stage:** Uses slim JRE Alpine image (~150MB vs ~500MB)

Features:
- Non-root user for security
- Health check built-in
- JVM tuned for containers (`-XX:+UseContainerSupport`)

---

## Assumptions

Given time constraints, I made these trade-offs:

1. **No database layer** - The template focuses on the HTTP/service structure. Adding JPA/JDBC would depend on the specific use case.

2. **No authentication** - Security requirements vary significantly between services. Adding Spring Security with a specific auth mechanism would be premature.

3. **Simple health check** - Returns static "UP" status. In production, you'd want to check database connections, downstream services, etc.

4. **No rate limiting** - Would typically be handled at the API gateway level, but could be added here if needed.

5. **No circuit breakers** - For a service making downstream calls, you'd want Resilience4j. Left out to keep the template minimal.

6. **In-memory idempotency cache** - Production would use Redis for persistence and horizontal scaling.

---

## Future Roadmap

If this were a real long-term project, I'd prioritize:

### Near-term
- **OpenAPI documentation** - Add springdoc-openapi for auto-generated API docs. Every service should have self-documenting APIs.
- **Integration tests** - Add `@SpringBootTest` tests that spin up the full context and hit real endpoints.
- **Redis for idempotency** - Replace in-memory cache with Redis for persistence and multi-instance support.

### Medium-term
- **Metrics** - Expose custom Micrometer metrics. Request counts, latencies, business metrics. Plug into Prometheus/Grafana.
- **Distributed tracing** - Add Micrometer Tracing (formerly Sleuth) for cross-service trace propagation.
- **Configuration profiles** - Separate configs for local, staging, production with appropriate defaults.
- **Kubernetes manifests** - Deployment, Service, ConfigMap, HPA for K8s deployment.

### Long-term
- **Database template** - Separate module showing JPA setup with migrations (Flyway/Liquibase).
- **Async processing** - Template for background jobs, message queue consumers.
- **API versioning strategy** - Document and implement the approach (URL path, header, or content negotiation).
- **Security template** - JWT validation, role-based access control with a pluggable approach.

---

## Configuration

Key configuration options in `application.yml`:

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | 8080 | HTTP port |
| `app.version` | 1.0.0 | Reported in health check |
| `logging.level.com.sugarfit` | DEBUG | Application log level |

Environment-specific overrides can be provided via:
- `application-{profile}.yml` files
- Environment variables (e.g., `SERVER_PORT=9090`)
- Command line args (e.g., `--server.port=9090`)
- Docker environment variables (e.g., `-e SERVER_PORT=9090`)