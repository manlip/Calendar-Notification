# Calendar Service

A Spring Boot REST API service for managing calendar reminders and fetching public holidays. Built following Domain-Driven Design (DDD) principles with clean architecture patterns.

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build

```bash
# Build the project
mvn clean install

# Skip tests
mvn clean install -DSkipTests
```

### Run

```bash
# Run using Maven
mvn spring-boot:run

# Or run the JAR directly
java -jar target/calendar-service-0.0.1-SNAPSHOT.jar
```

The service starts on **http://localhost:8080**


## API Endpoints

### Reminders

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/reminders` | Get all reminders (filtered by date) |
| `GET` | `/api/reminders/paged` | Get reminders with pagination |
| `POST` | `/api/reminders` | Create a new reminder |
| `PUT` | `/api/reminders/{id}` | Update an existing reminder |
| `DELETE` | `/api/reminders/{id}` | Delete a reminder |

### Holidays

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/holidays` | Get upcoming public holidays |

### Example Requests

**Create a Reminder:**
```bash
curl -X POST http://localhost:8080/api/reminders \
  -H "Content-Type: application/json" \
  -d '{
    "date": "2025-12-25",
    "time": "10:00",
    "note": "Christmas celebration"
  }'
```

**Get Reminders with Date Filter:**
```bash
curl "http://localhost:8080/api/reminders?date=2025-11-26"
```

**Get Paginated Reminders:**
```bash
curl "http://localhost:8080/api/reminders/paged?page=0&size=10&sort=date,asc"
```

**Get Holidays:**
```bash
curl http://localhost:8080/api/holidays
```

For comprehensive API examples, see [API_TEST_REQUESTS.md](API_TEST_REQUESTS.md).

## Configuration

Key configuration properties in `application.properties`:

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:h2:mem:reminders
spring.h2.console.enabled=true

# Holiday API
holiday.api.base-url=https://date.nager.at/api/v3
holiday.api.country-code=LT

# Circuit Breaker
resilience4j.circuitbreaker.instances.holidayApi.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.holidayApi.wait-duration-in-open-state=30s

# Retry
resilience4j.retry.instances.holidayApi.max-attempts=3
resilience4j.retry.instances.holidayApi.wait-duration=500ms
```

## Data Validation

- **Date Format**: `yyyy-MM-dd` (e.g., `2025-12-25`)
- **Time Format**: `HH:mm` (e.g., `14:30`)
- **Date Constraint**: Must be today or in the future
- **Date Range**: Reminders are filtered within 1 year from the query date

## Error Handling

The service returns structured error responses:

```json
{
  "timestamp": "2025-11-26T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Date must be today or in the future"
}
```

| Status Code | Description |
|-------------|-------------|
| 200 | Success |
| 201 | Created |
| 204 | No Content (successful delete) |
| 400 | Validation error |
| 404 | Resource not found |
| 500 | Internal server error |
