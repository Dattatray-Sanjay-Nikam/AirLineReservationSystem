# Airline Reservation System

Spring Boot Maven application for managing passengers, flights, and reservations.

## Project Layout

- `lab2/` - Main Spring Boot application module.
- `lab2/src/main/java/edu/sjsu/cmpe275/controller/` - HTTP controllers for passengers, flights, and reservations.
- `lab2/src/main/java/edu/sjsu/cmpe275/service/` - Business logic layer.
- `lab2/src/main/java/edu/sjsu/cmpe275/repository/` - Spring Data JPA repositories.
- `lab2/src/main/java/edu/sjsu/cmpe275/model/` - JPA entities and API response models.
- `lab2/src/main/java/edu/sjsu/cmpe275/config/` - Application configuration, including Swagger.
- `lab2/src/main/java/edu/sjsu/cmpe275/exception/` - Centralized API error handling.
- `lab2/src/main/java/edu/sjsu/cmpe275/utils/` - Shared helper utilities.
- `lab2/src/main/resources/application.properties` - Runtime configuration.
- `lab2/Dockerfile` - Container build for deployment.

## Requirements

- Java 8
- Maven Wrapper or Maven 3.9+
- MySQL 8+

## Local Setup

1. Create a MySQL database:

```sql
CREATE DATABASE lab2;
```

2. Set environment variables or edit `lab2/src/main/resources/application.properties`:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/lab2?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="root"
$env:PORT="8080"
```

3. Build and run from the `lab2` directory:

```powershell
./mvnw.cmd clean test-compile
./mvnw.cmd spring-boot:run
```

4. Open the application:

- API base: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Database Notes

The application uses Hibernate `ddl-auto=update`, so tables are created or updated automatically on startup when the database exists and credentials are correct.

If you want to reset the schema during development, drop the database and recreate it before starting the app again.

## Render Deployment

Render can run this project as a Docker service.

### Required environment variables

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `PORT` - Render injects this automatically, but `8080` is used as the local default.

### Docker build

Use the `lab2/Dockerfile` file and configure the service to expose port `8080`.

### Suggested Render settings

- Runtime: Docker
- Health check path: `/`
- Start command: handled by Dockerfile

## API Documentation

Swagger is enabled at `/swagger-ui.html`.

## Verification

To verify the project builds locally:

```powershell
cd lab2
./mvnw.cmd test-compile
```

## Notes

- The application now runs on HTTP port `8080` by default.
- Legacy HTTPS-only startup behavior was removed so the service can run locally and on Render without a keystore.
- Business rules for reservations, flights, and passengers are now handled in the service layer.
