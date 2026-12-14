# DevConnect

A Spring Boot REST API for connecting developers, managing technical skills, and collaborating on software projects.

## Tech Stack

- Java 17
- Spring Boot 4.1.2 (Web MVC, Data JPA, Validation)
- PostgreSQL
- Maven (`./mvnw`)

## Project Structure

```text
src/main/java/com/devconnect/DevConnect/
├── controller/   # REST controllers (Developer, Project, Health)
├── dto/          # Request/response DTO contracts (developer, project, skill)
├── exception/    # HTTP status exceptions (400, 404, 409)
├── model/        # JPA entities and enums
├── repository/   # Spring Data JPA repositories
└── service/      # Service interfaces and transactional implementations
```

## Quick Start

1. Start PostgreSQL and create a database (default name: `devconnect`):
   ```bash
   createdb devconnect
   ```
2. Run the application with environment variables for your local database:
   ```bash
   DB_URL=jdbc:postgresql://localhost:5432/devconnect \
   DB_USERNAME=<your_pg_user> \
   DB_PASSWORD=<your_pg_password> \
   ./mvnw spring-boot:run
   ```
3. Run tests:
   ```bash
   DB_URL=jdbc:postgresql://localhost:5432/devconnect \
   DB_USERNAME=<your_pg_user> \
   DB_PASSWORD=<your_pg_password> \
   ./mvnw test
   ```

## Documentation

- API endpoints, DTO contracts, PATCH behavior, and Lab 01 verification notes: [docs/README.md](./docs/README.md)
- Postman collection: [DevConnect.postman_collection.json](./DevConnect.postman_collection.json)
