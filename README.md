# Inventory Management API

Project 5 · Learn relational persistence, JPA entities, database constraints, transactional stock changes and audit history.

## Starter branch

The service implementation contains intentional TODOs. Start with LEARNING.md; do not copy the complete reference until you have attempted the milestones.

## How to learn

The **main** branch is a complete reference. Switch to **starter** for TODOs in the service layer and implement it yourself. Read [LEARNING.md](LEARNING.md) and [API.md](API.md). Tests intentionally fail in starter until you implement the rules. Code comments explain classes, annotations, methods and important design decisions.

### Requirements

- JDK 17 or newer (check java -version).
- Apache Maven 3.6.3+ (recommend 3.9; check mvn -version).
- Git, a Java IDE, and a terminal or API client. Maven downloads dependencies on first build.

    git clone https://github.com/unknown-creator001/spring-boot-inventory-management.git
    cd spring-boot-inventory-management
    git switch starter
    git switch -c my-learning
    mvn test

Start the app:

    mvn spring-boot:run

API: http://localhost:8080. In another terminal, send the requests from API.md. Stop the server with Ctrl+C. Run the reference on main and compare after attempting the milestones.

Build an executable jar:

    mvn clean verify
    java -jar target/spring-boot-inventory-management-0.0.1-SNAPSHOT.jar

## API summary

| Method | Path | Purpose |
|---|---|---|
| POST | /api/products | Register a product (201) |
| GET | /api/products | List; optional ?lowStock=5 |
| GET | /api/products/{id} | Read a product |
| POST | /api/products/{id}/movements | Receive or issue stock (201) |
| GET | /api/products/{id}/movements | List stock movements (newest first) |

SKUs are unique and normalized to uppercase. RECEIVE increases and ISSUE decreases stock; an issue cannot overdraw. Stock changes and their audit records commit together.

## Architecture

    HTTP request -> Controller -> Service -> Repository
                                  |
                                 DTOs / domain model
    HTTP response <- Controller <- Service

Controllers translate HTTP into Java calls, services apply business rules, and repositories store/retrieve data. Request DTOs validate incoming JSON; response DTOs keep the HTTP contract stable and avoid serializing mutable persistence entities. A controller advice maps expected failures to consistent JSON errors.

This project uses an in-memory H2 database and Spring Data JPA. All data is erased on shutdown. No authentication, authorization or deployment configuration is included. This is a localhost educational application: do not expose it publicly or use real personal data.

## Verification

Run mvn test or mvn verify. GitHub Actions verifies the main branch. Starter compiles, but tests for incomplete methods are expected to fail.
