# Copilot / AI Agent Instructions — Order, Restaurant & Payment microservices

Purpose: Help an AI agent be immediately productive in this repo by describing the architecture, developer workflows, and concrete code patterns to follow.

Quick summary
- **Architecture:** Three Spring Boot microservices (Order, Restaurant, Payment) communicating via Kafka events, each with its own Postgres DB. Services run in Docker Compose (`docker-compose.yml`).
- **Main services:** `order-service/`, `restaurant-service/`, and `payment-service/`.

Big picture (what to know fast)
- **Order Service** creates orders, persists them and publishes `order.created` event. See `order-service/application/service/OrderService.java` where `eventPublisher.publishOrderCreatedEvent(savedOrder)` is called.
- **Restaurant Service** consumes `order.created` events, auto-approves orders, and publishes `order.approved` events. See `restaurant-service/infrastructure/kafka/OrderCreatedEventConsumer.java` for the consumer (group-id: `restaurant-service`).
- **Payment Service** consumes `order.created` messages and processes payments (basic implementation). See `payment-service/src/main/resources/application.yml` for the consumer `group-id` (`payment-service`).
- Docker Compose maps container ports: `order-service` uses internal `8080` (host `8081`), `restaurant-service` uses `8083`, and `payment-service` uses `8082`. Check `docker-compose.yml` ports.

Where to look first (key files)
- Service entrypoints: 
  - `order-service/src/main/java/com/orderservice/OrderServiceApplication.java`
  - `restaurant-service/src/main/java/com/restaurantservice/RestaurantServiceApplication.java`
  - `payment-service/src/main/java/com/paymentservice/PaymentServiceApplication.java`
- REST endpoints: 
  - `order-service/src/main/java/com/orderservice/presentation/controller/OrderController.java` (order CRUD)
  - `restaurant-service/src/main/java/com/restaurantservice/presentation/controller/RestaurantController.java` (approval history)
- Service logic & event emission: 
  - `order-service/src/main/java/com/orderservice/application/service/OrderService.java`
  - `restaurant-service/src/main/java/com/restaurantservice/application/service/OrderApprovalService.java` (approval workflow with idempotency)
- Domain model & rules: 
  - `order-service/src/main/java/com/orderservice/domain/entity/Order.java` (validation in constructor, domain methods)
  - `restaurant-service/src/main/java/com/restaurantservice/domain/entity/OrderApproval.java` (state machine: approve(), reject())
- Repository interfaces: `*/domain/repository/*Repository.java` (interfaces live in `domain`; adapters live under `infrastructure/persistence`)
- Kafka consumers/producers:
  - `order-service/src/main/java/com/orderservice/infrastructure/messaging/OrderEventPublisher.java` (publishes order.created)
  - `restaurant-service/src/main/java/com/restaurantservice/infrastructure/kafka/OrderCreatedEventConsumer.java` (consumes order.created)
  - `restaurant-service/src/main/java/com/restaurantservice/infrastructure/kafka/OrderApprovalEventPublisher.java` (publishes order.approved/rejected)
- Configs: `*/src/main/resources/application.yml` and `docker-compose.yml` (service ports, DB and Kafka environment variables)

Conventions & patterns observed (follow these)
- Domain-first design: domain entities contain validation and business methods (see `Order` constructor + `validateOrder`). Prefer domain logic in entities, not controllers.
- Ports-and-adapters: repository interfaces under `domain/repository` with concrete adapters under `infrastructure/persistence` (add adapters there when implementing persistence).
- Messaging: event publishers/consumers live under `infrastructure/messaging` or `infrastructure/kafka`. For new events, add a publisher in `order-service/infrastructure/messaging` and a consumer in `payment-service/infrastructure/kafka`.
- Transactions: service mutating workflows use `@Transactional` (see `OrderService#createOrder`). Keep DB write + event publish pattern intact (save then publish) to match existing flow.
- Logging: use SLF4J (`LoggerFactory.getLogger(...)`) and structured messages like existing code.

Build, run and test commands (concrete)
- Full stack with Docker Compose (recommended for integration testing):

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f order-service
docker compose logs -f restaurant-service
```

- Build/run a single service locally (uses Maven wrapper present in each service):

```bash
cd order-service
./mvnw spring-boot:run          # starts with local JVM (reads application.yml)
./mvnw test                     # run unit tests

cd ../restaurant-service
./mvnw spring-boot:run

cd ../payment-service
./mvnw spring-boot:run
```

- Run tests across a module: `./mvnw -f order-service/pom.xml test`.

Important env & config notes
- Docker Compose sets container-side DB URLs via `SPRING_DATASOURCE_URL` and Kafka bootstrap via `SPRING_KAFKA_BOOTSTRAP_SERVERS` — prefer overriding these env vars rather than editing `application.yml` for container runs.
- Local `application.yml` may point to `localhost` DBs; when running in Docker, `docker-compose.yml` uses service hostnames (e.g., `order-postgres`, `restaurant-postgres`, `payment-postgres`, `kafka`). Check `order-service/src/main/resources/application.yml`, `restaurant-service/src/main/resources/application.yml` and `payment-service/src/main/resources/application.yml`.

Testing & troubleshooting hints
- To exercise the event flow create an order via the controller: `POST /api/orders` (see `OrderController`) and confirm both order creation and `order.created` logs in `order-service`, approval logs in `restaurant-service`, and `order.approved` event publishing.
- Check approval history: `GET http://localhost:8083/api/approvals` to verify restaurant-service consumed and processed orders.
- Useful Docker commands are in the repo README; typical flows: `docker compose down -v` to reset DBs, `docker compose up --build -d` to start fresh.

When making code changes
- Keep domain rules in `domain/entity` classes. Do not move validation into controllers.
- Add repository adapter implementations under `infrastructure/persistence/adapter` and wire them as Spring components. The domain interface (e.g., `OrderRepository`, `OrderApprovalRepository`) is the contract.
- For new Kafka topics/events, add strongly-typed DTOs in `application/dto` and ensure producers/consumers serialize consistently (existing code uses StringSerializer/ObjectMapper in services).
- **Restaurant Service**: Currently auto-approves all orders because `order.created` event doesn't contain order items for validation. To implement real validation, order-service must include orderItems in the event payload.

What not to change without CI/run verification
- Ports and docker mappings in `docker-compose.yml` — changing these will affect local integration tests and the README examples.
- DB schema/hibernate DDL auto settings: current apps use `spring.jpa.hibernate.ddl-auto=update` in `application.yml`.

If you need more info / missing context
- Ask for: (1) any undocumented adapter classes, (2) the concrete `OrderEventPublisher` implementation if you need exact topic names/serialization, (3) expected message payload contract for `order.created` (use README as initial source).

End of instructions — please confirm any missing details you want included (examples, CI commands, or specific code patterns).
