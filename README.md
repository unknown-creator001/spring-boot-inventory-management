# Inventory Management API

Project 5 · Learn relational persistence, JPA entities, database constraints, transactional stock changes and audit history.

**Using IntelliJ IDEA Community Edition?** [Jump to the local setup and run guide](#run-locally-in-intellij-idea-community-edition).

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

## Run locally in IntelliJ IDEA Community Edition

### 1. Open the project and choose a branch

1. Install **IntelliJ IDEA Community Edition**, Git, and a JDK (Java 17 is the tested baseline; use it for the most reproducible experience). In IntelliJ, select **File → Project Structure → Project**, choose a JDK, and set the language level to 17 (or SDK default if it is 17).
2. On the Welcome screen, choose **Get from VCS / Clone Repository** (or **File → New → Project from Version Control**). Paste `https://github.com/unknown-creator001/spring-boot-inventory-management.git`, select a local directory, and click **Clone**. If already cloned, open the checked-out folder instead.
3. Start on **main** to run the working example. Use the Git branch widget to select `main`, then pull the latest changes. When ready to solve it yourself, select `starter` (or use the Terminal: `git switch starter`), create your own branch with `git switch -c my-learning`, and keep your changes there. If you already have uncommitted work, commit or stash it before switching. TODO methods and failing behavior/tests on starter are intentional.
4. If IntelliJ has not imported the Maven project, choose **File → Open**, select the repository's root `pom.xml`, and open as a project. Alternatively, right-click `pom.xml` and select **Add as Maven Project** if shown. Wait for indexing and dependency downloads. In the **Maven** tool window, click **Reload All Maven Projects** if dependencies are red. Set Maven importer/runner JDK to Java 17 in **Settings/Preferences → Build, Execution, Deployment → Build Tools → Maven** if necessary. Use bundled Maven from the tool window or install Maven 3.9+ for the `mvn` terminal commands (`mvn -version`).

### 2. Run from IntelliJ

Use a standard **Application** run configuration, not a Spring Boot-specific configuration. Community Edition supports running the Java entry point and debugging it without an Ultimate license. Open the entry point listed below and click the green triangle next to `public static void main(String[] args)` → **Run**. For a reusable configuration, choose **Run → Edit Configurations → + → Application**, select the listed Main class, the Java 17 SDK, and the module containing that class. Set **Working directory** to the repository root (the folder containing this README). If fields are hidden, use **Modify options**. The **Program arguments** field is for application/CLI arguments, not VM options.

No external database or Docker required. Embedded H2 starts automatically.

- Main class: `learning.inventory.Application`
- Program arguments: `--server.address=127.0.0.1`
- Environment variables: leave blank unless specified below.
- Press **Run**. Wait for the Spring Boot startup message in the Run console. Keep the Run session open while you send requests.

### 3. Try the application

Use IntelliJ's **Terminal** for the following curl examples (macOS/Linux/Git Bash syntax) or reproduce the method, URL, headers and JSON body in Postman. On Windows PowerShell use `curl.exe` rather than the legacy `curl` alias; you may prefer Postman for JSON quoting. A browser works for simple GET endpoints only. No paid IntelliJ HTTP Client plugin is required.

```bash
curl -i -X POST http://localhost:8080/api/products -H 'Content-Type: application/json' -d '{"sku":"NOTE-01","name":"Notebook","unitPrice":21.50,"initialStock":10}'
curl -i http://localhost:8080/api/products
```

Expect a 201 response and stock 10. Use the product ID to issue/receive stock as described in [API.md](API.md). H2 data disappears when stopped. You can optionally add `--spring.jpa.show-sql=true` in Program arguments to observe SQL in the Run console.

### 4. Test and debug

- In the Project window, expand `src/test/java` (or the listed service modules' test folders). Right-click the test class or test method and choose **Run**. Alternatively open the Maven tool window and run the root **Lifecycle → test**, or run `mvn test` / `mvn verify` in IntelliJ's Terminal from the root.
- Click the gutter beside a line of business logic to place a breakpoint. Run the Application configuration using **Debug** (bug icon). Trigger the same console action or HTTP request; inspect variables, step over/into methods and resume. Use Run/Stop to terminate. Tests on main should pass with any stated infrastructure running; tests on starter intentionally fail until the TODOs are implemented.

### 5. Troubleshooting and cleanup

- **Red imports / unresolved dependencies:** check the JDK, reload Maven and let dependency downloads finish; run `mvn clean test` from the repository root if Maven is installed.
- **Unexpected TODO / UnsupportedOperationException:** verify the branch. To play with the complete app, run `main`; do not delete or overwrite your learning branch.
- **Port 8080 already in use:** stop the previous project's Run configuration (red square) and any old Compose stack. Run one repository at a time. For a single service you can also set Program arguments to `--server.port=8085` and change your request URLs; keep the documented ports for multi-service labs.
- **Connection refused:** wait for startup to complete and check IntelliJ's Run console for exceptions (the application must be running when you send HTTP requests).
- Close the Run session with the Stop button when finished. This service is for local development only.


See also [JetBrains: Run applications](https://www.jetbrains.com/help/idea/running-applications.html) and [Run configuration arguments and environment variables](https://www.jetbrains.com/help/idea/program-arguments-and-environment-variables.html).
