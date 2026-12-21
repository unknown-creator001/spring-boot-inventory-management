# Project 5 — Inventory Management API

## Learn first (60 minutes)

Read pom.xml and application.properties. Spring Boot configures a DataSource, Hibernate (JPA provider) and the repository implementations. H2 runs embedded in the process. A relational table contains rows and columns, a primary key identifies a row, and a foreign key links rows. A unique constraint applies even when concurrent requests bypass a preliminary exists check.

Compare Product (entity) with ProductResponse (DTO). @Entity identifies persistent Java objects, @Id marks the primary key, @GeneratedValue delegates ID generation, and @Column describes storage. In StockMovement, @ManyToOne maps multiple movements to one product. LAZY means related data may be loaded later; we map responses inside the service transaction to avoid leaking lazy entities.

## Milestone 1 — Register and query products (60–90 min)

Read ProductRepository's derived query names. Implement InventoryService.create, get and list. Normalize SKU with Locale.ROOT and strip name. Use BigDecimal with scale 2. Reject duplicate normalized SKU with 409, unknown ID with 404 and negative low-stock threshold with 400. Use saveAndFlush and map results. Run mvn -Dtest=InventoryApiTest#createFindAndNormalizeSku test.

Observe SQL by enabling spring.jpa.show-sql=true. Identify INSERT, SELECT and WHERE. Disable afterward.

## Milestone 2 — Stock movements and transactions (90 minutes)

Read Product.changeStock and StockMovement. Implement adjust. Lock product via findForUpdate; validate before mutation. For RECEIVE, use Math.addExact to catch overflow. For ISSUE, reject insufficient stock. Update the managed product and save a movement with quantity, reason, resulting balance. @Transactional ensures both writes commit together; unchecked exceptions roll back. Never use two separate transactions for this operation.

Trace a request issuing 3 from stock 10. Why is returning stockAfter useful? What happens if a DB constraint fails after changing the entity? Run the movement and rejected-issue tests. Implement history ordered newest first.

## Milestone 3 — Concurrent requests and integrity (60–90 min)

Without a lock: A reads stock=5, B reads stock=5; each issues 4, each thinks it succeeded. With a row lock: A locks and updates to 1, B waits then sees 1 and fails. Read the concurrent test; each worker calls the Spring service proxy with a new transaction. Do not remove the lock while developing real applications. Run mvn test.

Learn dirty checking: a managed entity changed inside a transaction is flushed by Hibernate. Repository.saveAndFlush triggers SQL earlier than commit; flush is not a commit. Explore SQL and trace save/flush/commit in the debugger.

## Milestone 4 — Error handling and tests (60 min)

Use API.md to manually reproduce 201, 200, 400, 404 and 409. Explain DTO validation versus service business rules versus database constraints. Add tests for exact-stock issue and overflow. Reset H2 by restarting the app; write down what gets lost.

## Independent extensions (2–3 hours)

- Add pagination and sort by SKU, with stable ordering.
- Add an explicit idempotency key to movements with a unique database constraint and defined replay response.
- Introduce Flyway migrations and a local PostgreSQL database. Verify lock behavior on PostgreSQL, not just H2.
- Add an operator actor and reason policy to history (fictional data).
- Add unit tests for arithmetic rules without starting Spring.

## Completion gate

- [ ] Explain the entity lifecycle, JPA repository, primary/foreign keys and constraints.
- [ ] Explain transaction boundaries, dirty checking, rollback and the lost-update race.
- [ ] All supplied tests pass, and one extension is implemented independently.
- [ ] Demonstrate failed issue leaves both stock and history unchanged.

Limitations: H2 is in-memory and not a substitute for production database verification. API is unauthenticated, no migrations, pagination, idempotency, auth, or real inventory integrations. Initial opening stock is a starting value; changes thereafter are audited.
