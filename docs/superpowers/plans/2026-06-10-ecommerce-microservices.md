# E-Commerce Microservices Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a 100% functional 5-module Spring Boot microservices e-commerce system (DDD + hexagonal), runnable via `docker-compose up --build`.

**Architecture:** Maven multi-module. `discovery-server` (Eureka) + `api-gateway` (reactive, JWT) as infra; `product-service`, `order-service`, `user-service` as business contexts. Sync via Feign+Resilience4j, async via RabbitMQ topic exchange. Domain is pure POJO; JPA/DTO mapping via MapStruct.

**Tech Stack:** Spring Boot 3.2.5, Spring Cloud 2023.0.1, Java 17, jjwt 0.12.3, MapStruct 1.5.5, Lombok, springdoc 2.5.0, H2/PostgreSQL, RabbitMQ.

**Spec:** `docs/superpowers/specs/2026-06-10-ecommerce-microservices-design.md`

---

## Global conventions

- **Every Maven command** runs with Java 17:
  `JAVA_HOME=C:/Users/Fratt/.jdks/corretto-17.0.16 mvn ...`
- **Root:** `C:/Users/Fratt/Documents/Proyectos/e-commerce`
- **Commit cadence:** one commit per completed Task (after its verify gate passes).
- **Domain purity rule:** no Lombok / no JPA / no Spring annotations in `domain/model`.
- **TDD for domain & use-cases:** write the test first, watch it fail, implement, watch it pass. Infrastructure/config (POMs, yml, Dockerfiles) is verified by compilation/boot, not unit tests.

---

# MILESTONE 0 — Repo & parent POM

### Task 0.1: Initialize repo + parent POM

**Files:**
- Create: `.gitignore` (Java/Maven/IDE standard: `target/`, `*.class`, `.idea/`, `*.iml`, `.vscode/`)
- Create: `pom.xml` (parent, packaging `pom`)

- [ ] **Step 1: `git init`** in project root; add `.gitignore`.
- [ ] **Step 2: Write parent `pom.xml`.** `spring-boot-starter-parent` 3.2.5 as parent. Properties: `java.version=17`, `spring-cloud.version=2023.0.1`, `mapstruct.version=1.5.5.Final`, `lombok.version=1.18.30`, `jjwt.version=0.12.3`, `springdoc.version=2.5.0`. `<dependencyManagement>` importing `spring-cloud-dependencies` BOM (pom, import). `<modules>`: discovery-server, api-gateway, product-service, order-service, user-service. `<build>` pins `maven-compiler-plugin` with annotation processor paths for Lombok + MapStruct + `lombok-mapstruct-binding:0.2.0`.
- [ ] **Step 3: Verify** `JAVA_HOME=... mvn -N validate` → BUILD SUCCESS.
- [ ] **Step 4: Commit** `chore: maven multi-module parent pom`.

---

# MILESTONE 1 — discovery-server (Eureka)

### Task 1.1: Eureka server

**Files:**
- Create: `discovery-server/pom.xml` (dep: `spring-cloud-starter-netflix-eureka-server`)
- Create: `discovery-server/src/main/java/com/ecommerce/discovery/DiscoveryServerApplication.java` (`@SpringBootApplication @EnableEurekaServer`)
- Create: `discovery-server/src/main/resources/application.yml`
- Create: `discovery-server/Dockerfile`

- [ ] **Step 1:** Write POM, application class, and `application.yml`:
```yaml
server:
  port: 8761
spring:
  application:
    name: discovery-server
eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
  instance:
    hostname: ${EUREKA_HOST:localhost}
```
- [ ] **Step 2:** Multi-stage Dockerfile (`eclipse-temurin:17-jdk` build via `mvn -pl discovery-server -am package -DskipTests`, run on `17-jre`, `EXPOSE 8761`).
- [ ] **Step 3: Verify** `JAVA_HOME=... mvn -pl discovery-server -am package -DskipTests` → SUCCESS; quick boot check (`mvn -pl discovery-server spring-boot:run` in background, curl `http://localhost:8761/actuator/health` or eureka home, stop).
- [ ] **Step 4: Commit** `feat(discovery): eureka server`.

---

# MILESTONE 2 — product-service

> Build order within service: domain → application → infrastructure → presentation → tests.
> `com.ecommerce.product` base package.

### Task 2.1: POM + Application + config

**Files:**
- Create: `product-service/pom.xml` — deps: web, data-jpa, validation, amqp, eureka-client, h2, postgresql, mapstruct, lombok, springdoc-openapi-starter-webmvc-ui, test (spring-boot-starter-test).
- Create: `.../ProductServiceApplication.java`
- Create: `src/main/resources/application.yml` (profiles dev=H2+seed, prod=postgres; eureka client; rabbit; springdoc), `application-dev.yml`, `application-prod.yml`.

- [ ] Write POM, app class, yml. **Verify** `mvn -pl product-service -am package -DskipTests` compiles (empty app boots). **Commit** `chore(product): module skeleton`.

### Task 2.2: Domain value objects (TDD)

**Files:**
- Create: `domain/model/ProductId.java`, `Money.java`, `Stock.java`, `Category.java` (enum), `ProductStatus.java` (enum)
- Test: `src/test/java/.../domain/model/MoneyTest.java`, `StockTest.java`

- [ ] **Step 1: Failing tests.** `MoneyTest`: rejects null/zero/negative amount (`IllegalArgumentException`), requires currency, `multiply(int)` scales amount. `StockTest`: rejects negative quantity; `decrease(n)` throws when `n>quantity`; `increase(n)` adds; `isZero()`.
```java
@Test void money_rejects_non_positive() {
    assertThatThrownBy(() -> new Money(BigDecimal.ZERO, "USD"))
        .isInstanceOf(IllegalArgumentException.class);
}
@Test void stock_decrease_beyond_available_throws() {
    assertThatThrownBy(() -> new Stock(2).decrease(3))
        .isInstanceOf(IllegalArgumentException.class);
}
```
- [ ] **Step 2:** Run → FAIL (classes absent).
- [ ] **Step 3: Implement** as Java `record`s with compact-constructor validation. `ProductId(UUID value)` with static `newId()`/`of(String)`. `Money(BigDecimal amount, String currency)` validates `amount > 0` & currency non-blank; `add`, `multiply(int)`. `Stock(int quantity)` validates `>=0`; `decrease`, `increase`, `isZero`. Enums plain.
- [ ] **Step 4:** Run `mvn -pl product-service test -Dtest='MoneyTest,StockTest'` → PASS.
- [ ] **Step 5: Commit** `feat(product): domain value objects`.

### Task 2.3: Product aggregate (TDD)

**Files:**
- Create: `domain/model/Product.java` (pure POJO aggregate root)
- Create: `domain/exception/StockInsufficientException.java`, `ProductNotFoundException.java`
- Create: `domain/event/StockUpdatedEvent.java` (record)
- Test: `domain/model/ProductTest.java`

- [ ] **Step 1: Failing tests** covering all rules:
  - `reserve(qty)` reduces stock; throws `StockInsufficientException` when `qty>stock`.
  - `release(qty)` increases stock.
  - `decrementStock(qty)` reduces (final confirm path); throws if insufficient.
  - `updatePrice(Money)` replaces price; price record already guards `>0`.
  - `deactivate()` sets status INACTIVE.
  - stock hitting 0 sets status OUT_OF_STOCK.
- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement** `Product` with private fields + factory `create(name, description, Money, Stock, Category)` (validates name non-blank), behavior methods mutating state + `updatedAt`, getters. Each stock-changing method recomputes `status` (ACTIVE↔OUT_OF_STOCK). No setters for invariants.
- [ ] **Step 4:** Run `mvn -pl product-service test -Dtest=ProductTest` → PASS.
- [ ] **Step 5: Commit** `feat(product): product aggregate with stock rules`.

### Task 2.4: Repository port + domain wiring

**Files:**
- Create: `domain/repository/ProductRepository.java` (port interface: `save`, `findById`, `findAll(spec/filters,pageable)`, `deleteById`, `existsById`)

- [ ] Define interface using domain types + Spring `Page`/`Pageable` (acceptable: pagination is a cross-cutting concern, not JPA). **Commit** `feat(product): repository port`.

### Task 2.5: Application layer — DTOs, commands, use cases (TDD use cases)

**Files:**
- Create: `application/dto/ProductDto.java`, `application/command/CreateProductCommand.java`, `UpdateProductCommand.java`, `ReserveStockCommand.java`, `ReleaseStockCommand.java` (records)
- Create: `application/usecase/CreateProductUseCase.java`, `UpdateProductUseCase.java`, `DeactivateProductUseCase.java`, `ReserveStockUseCase.java`, `ReleaseStockUseCase.java`, `GetProductUseCase.java`, `ListProductsUseCase.java`, `GetStockUseCase.java`
- Test: `application/usecase/ReserveStockUseCaseTest.java`, `CreateProductUseCaseTest.java`

- [ ] **Step 1: Failing tests** (Mockito mock `ProductRepository`):
  - `CreateProductUseCase`: maps command→Product, saves, returns dto (happy); rejects blank name (failure).
  - `ReserveStockUseCase`: loads product (or throws `ProductNotFoundException`), calls `reserve`, saves (happy); propagates `StockInsufficientException` (failure).
```java
@Test void reserve_missing_product_throws() {
    when(repo.findById(id)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> useCase.handle(new ReserveStockCommand(id, 2)))
        .isInstanceOf(ProductNotFoundException.class);
}
```
- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement** use cases as `@Service`-free plain classes (annotate `@Component` in infra config OR `@Service` — keep `@Service` for simplicity) each with one `handle(...)` method, constructor-injected `ProductRepository`.
- [ ] **Step 4:** Run the two test classes → PASS.
- [ ] **Step 5: Commit** `feat(product): application use cases`.

### Task 2.6: Infrastructure — JPA persistence + mappers (repo integration test)

**Files:**
- Create: `infrastructure/persistence/entity/ProductEntity.java` (Lombok `@Entity`, embeds amount/currency/quantity as columns)
- Create: `infrastructure/persistence/mapper/ProductPersistenceMapper.java` (MapStruct, domain↔entity, mapping VOs↔columns via `@Mapping`/default methods)
- Create: `infrastructure/persistence/SpringDataProductRepository.java` (`extends JpaRepository<ProductEntity,UUID>, JpaSpecificationExecutor<ProductEntity>`)
- Create: `infrastructure/persistence/ProductRepositoryAdapter.java` (implements domain `ProductRepository`, uses Spring Data repo + mapper; builds Specification for category/status filters)
- Test: `infrastructure/persistence/ProductRepositoryAdapterTest.java` (`@DataJpaTest` + Import adapter & mapper)

- [ ] **Step 1: Failing `@DataJpaTest`:** save a Product via adapter, findById returns equal domain object; filter by category returns matching page.
- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement** entity, MapStruct mapper (with default VO conversion methods), Spring Data repo, adapter with Specification builder.
- [ ] **Step 4:** Run `mvn -pl product-service test -Dtest=ProductRepositoryAdapterTest` → PASS.
- [ ] **Step 5: Commit** `feat(product): jpa persistence adapter`.

### Task 2.7: Infrastructure — RabbitMQ config + OrderPlaced consumer

**Files:**
- Create: `infrastructure/messaging/RabbitConfig.java` (declare topic exchange `ecommerce.exchange`, queues `order.placed.queue`/`order.cancelled.queue`, bindings; `Jackson2JsonMessageConverter`)
- Create: `infrastructure/messaging/dto/OrderPlacedMessage.java`, `OrderCancelledMessage.java`, `StockUpdatedMessage.java` (records mirroring event payloads)
- Create: `infrastructure/messaging/OrderEventConsumer.java` (`@RabbitListener` on both queues; decrements/releases stock via use cases; publishes `StockUpdatedMessage` when stock 0)
- Create: `infrastructure/messaging/StockEventPublisher.java` (RabbitTemplate wrapper)

- [ ] Implement; **verify compile** `mvn -pl product-service -am package -DskipTests`. **Commit** `feat(product): rabbitmq consumer for order events`.

### Task 2.8: Presentation — controller, request/response, mappers, exception handler, security headers, swagger

**Files:**
- Create: `presentation/request/CreateProductRequest.java`, `UpdateProductRequest.java`, `StockRequest.java` (Bean Validation annotations)
- Create: `presentation/response/ProductResponse.java`, `StockResponse.java`, `ApiError.java`
- Create: `presentation/mapper/ProductWebMapper.java` (MapStruct request↔command, dto↔response)
- Create: `presentation/controller/ProductController.java` (all 8 endpoints from spec; `@Operation`/`@ApiResponse`; ADMIN-gated mutations via `X-User-Role` header check)
- Create: `presentation/GlobalExceptionHandler.java` (`@RestControllerAdvice` → ApiError with traceId)
- Create: `infrastructure/config/HeaderAuthConfig.java` or a `OncePerRequestFilter` reading `X-User-Id`/`X-User-Role`; reject direct `X-User-*` outside `dev` (gateway-trust hardening)
- Create: `infrastructure/config/OpenApiConfig.java`
- Test: `presentation/controller/ProductControllerTest.java` (`@WebMvcTest`)

- [ ] **Step 1: Failing `@WebMvcTest`:** GET `/api/v1/products/{id}` returns 200 + body (use case mocked); POST without ADMIN header → 403; GET missing → 404 via handler.
- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement** requests/responses/mappers/controller/handler/filter/openapi.
- [ ] **Step 4:** Run `mvn -pl product-service test -Dtest=ProductControllerTest` → PASS.
- [ ] **Step 5: Commit** `feat(product): rest controllers + error handling`.

### Task 2.9: Data seeder (dev)

**Files:**
- Create: `infrastructure/config/DataInitializer.java` (`@Component @Profile("dev")` CommandLineRunner; 10 products across categories)

- [ ] Implement; **Verify gate (MILESTONE 2):** `JAVA_HOME=... mvn -pl product-service -am verify` → all tests PASS. Boot `dev` profile, curl `GET /api/v1/products` returns seeded 10. **Commit** `feat(product): dev data seeder`.

---

# MILESTONE 3 — order-service

> `com.ecommerce.order` base package. Same layer order. Adds Feign + Resilience4j + RabbitMQ producer.

### Task 3.1: POM + app + config
- Create `order-service/pom.xml` (as product + `spring-cloud-starter-openfeign`, `spring-cloud-starter-circuitbreaker-resilience4j`), `OrderServiceApplication.java` (`@EnableFeignClients`), yml (dev/prod, eureka, rabbit, feign, resilience4j circuitbreaker config). Verify compile. Commit `chore(order): module skeleton`.

### Task 3.2: Domain VOs (TDD)
- Create `OrderId`, `CustomerId`, `Address`, `OrderStatus` (enum: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED). Reuse `Money` (copy into order domain — bounded contexts don't share code). Test `AddressTest` (required fields).
- TDD as in 2.2. Commit `feat(order): domain value objects`.

### Task 3.3: Order aggregate + OrderItem (TDD)
**Files:** `domain/model/Order.java`, `OrderItem.java`, `domain/exception/InvalidOrderStatusTransitionException.java`, `OrderNotFoundException.java`, `domain/event/OrderPlacedEvent.java`, `OrderCancelledEvent.java`
- [ ] **Failing tests** (`OrderTest`): `addItem` merges quantity for duplicate productId; `calculateTotal` sums unitPrice*qty; `confirm()` only from PENDING else throws `InvalidOrderStatusTransitionException`; `cancel()` only PENDING/CONFIRMED; `ship()` only CONFIRMED; `deliver()` only SHIPPED.
- [ ] Implement `Order` (factory `create(customerId, Address)`, `addItem`, state methods, `calculateTotal`), `OrderItem` entity (snapshot productName/unitPrice). Run → PASS. Commit `feat(order): order aggregate state machine`.

### Task 3.4: Repository port
- `domain/repository/OrderRepository.java` (`save`, `findById`, `findByCustomerId(pageable)`). Commit.

### Task 3.5: Application use cases (TDD)
**Files:** DTOs (`OrderDto`, `OrderItemDto`), commands (`CreateOrderCommand` with items, `ConfirmOrderCommand`, etc.), use cases: `CreateOrderUseCase`, `ConfirmOrderUseCase`, `CancelOrderUseCase`, `ShipOrderUseCase`, `DeliverOrderUseCase`, `GetOrderUseCase`, `ListOrdersUseCase`.
- `CreateOrderUseCase` calls `ProductClient.getProduct` to snapshot name/price + validate existence.
- `ConfirmOrderUseCase`: reserve stock via `ProductClient.reserveStock` for each item, `order.confirm()`, save, publish `OrderPlacedEvent`. On reserve failure → release already-reserved + rethrow.
- `CancelOrderUseCase`: `order.cancel()`, publish `OrderCancelledEvent` (triggers product release).
- [ ] **Failing tests:** mock `OrderRepository`, `ProductClient`, `OrderEventPublisher`. Test confirm happy (reserve called per item, event published) + failure (reserve throws → status stays PENDING, compensating release called). Commit `feat(order): application use cases`.

### Task 3.6: Infrastructure — persistence (repo integration test)
- `OrderEntity`, `OrderItemEntity` (`@OneToMany cascade`), MapStruct mapper, Spring Data repo, adapter. `@DataJpaTest` saving order with items round-trips. Commit `feat(order): jpa persistence`.

### Task 3.7: Infrastructure — Feign client + fallback + messaging
**Files:** `infrastructure/client/ProductClient.java` (`@FeignClient(name="product-service", fallback=ProductClientFallback.class)`), `ProductResponse.java`, `StockRequest.java`, `ProductClientFallback.java` (`@Component`, throws domain-friendly exception / logs), `infrastructure/messaging/RabbitConfig.java`, `OrderEventPublisher.java` (publishes to `ecommerce.exchange` with routing keys `order.placed`/`order.cancelled`).
- [ ] Implement; verify compile. Commit `feat(order): feign client + rabbitmq producer`.

### Task 3.8: Presentation (WebMvc test)
- requests/responses/mappers, `OrderController` (7 endpoints; `/ship`,`/deliver` ADMIN-gated; list filters by `X-User-Id`), `GlobalExceptionHandler`, header filter, OpenApiConfig.
- [ ] `@WebMvcTest`: POST create → 201; PUT confirm happy → 200; ship without ADMIN → 403. Commit `feat(order): rest controllers`.

### Task 3.9: Seeder + MILESTONE 3 verify
- `DataInitializer` (`@Profile("dev")`, 3 orders in different states — note: needs product IDs; seed with fixed UUIDs or skip Feign in seeder by constructing items directly).
- [ ] **Verify gate:** `mvn -pl order-service -am verify` PASS. Commit `feat(order): dev seeder`.

---

# MILESTONE 4 — user-service

> `com.ecommerce.user`. Adds Spring Security + JWT issuance.

### Task 4.1: POM + app + config
- `user-service/pom.xml` (product deps minus amqp, plus `spring-boot-starter-security`, jjwt-api/impl/jackson). app class, yml (`JWT_SECRET`, `JWT_EXPIRATION:86400000`). Verify compile. Commit.

### Task 4.2: Domain VOs (TDD)
- `UserId`, `Email` (regex validation in compact constructor), `EncodedPassword` (wraps BCrypt hash string; static guard it looks hashed), `Address`, `Role` (enum CUSTOMER, ADMIN). Tests: `EmailTest` (valid/invalid regex). Commit `feat(user): domain value objects`.

### Task 4.3: User aggregate (TDD)
**Files:** `domain/model/User.java`, exceptions `UserAlreadyExistsException`, `InvalidCredentialsException`.
- [ ] **Failing tests:** `addAddress` caps at 5 (throws on 6th); `deactivate()` guarded (domain exposes `deactivate()`; "last admin" rule enforced at use-case level since it needs repo count — test that rule in use case); `changePassword(currentMatches, newEncoded)` requires current match.
- [ ] Implement. Commit `feat(user): user aggregate`.

### Task 4.4: Repository port + use cases (TDD)
**Files:** `domain/repository/UserRepository.java` (`save`, `findById`, `findByEmail`, `existsByEmail`, `countByRole`).
DTOs/commands: `RegisterCommand`, `LoginCommand`, `UpdateProfileCommand`, `AddAddressCommand`. Use cases: `RegisterUserUseCase`, `LoginUseCase`, `GetProfileUseCase`, `UpdateProfileUseCase`, `AddAddressUseCase`, `RemoveAddressUseCase`, `DeactivateUserUseCase`.
- `RegisterUserUseCase`: `existsByEmail`→ throw `UserAlreadyExistsException`; BCrypt-encode; save.
- `LoginUseCase`: find by email, verify BCrypt, throw `InvalidCredentialsException` else return user for token issuance.
- `DeactivateUserUseCase`: if role ADMIN and `countByRole(ADMIN)==1` → throw.
- [ ] **Failing tests:** register duplicate → throws; login bad password → throws; deactivate last admin → throws. Mock repo + a `PasswordEncoder` port. Commit `feat(user): application use cases`.

### Task 4.5: Infrastructure — persistence + security + JWT
**Files:** `UserEntity` (+ addresses as `@ElementCollection`), MapStruct mapper, Spring Data repo, adapter (`@DataJpaTest`). `infrastructure/security/JwtService.java` (jjwt 0.12.3: generate with claims userId/email/role, 24h exp, HS256 from `JWT_SECRET`; parse/validate), `BCryptPasswordEncoderAdapter` (implements `PasswordEncoder` port), `SecurityConfig.java` (stateless; public `/auth/**`, `/swagger**`, `/v3/api-docs/**`; everything else needs auth via a `JwtAuthFilter` that also accepts gateway `X-User-*`).
- [ ] `@DataJpaTest` for adapter; small `JwtServiceTest` (round-trip claims). Commit `feat(user): persistence + jwt security`.

### Task 4.6: Presentation (WebMvc test) + seeder + MILESTONE 4 verify
**Files:** requests (`RegisterRequest`, `LoginRequest`, `UpdateProfileRequest`, `AddressRequest`), responses (`AuthResponse{token,expiresIn}`, `UserResponse`, `ApiError`), `AuthController` (`/auth/register`,`/auth/login`), `UserController` (`/users/me` GET/PUT, addresses POST/DELETE), `GlobalExceptionHandler`, OpenApiConfig. `DataInitializer` (`@Profile("dev")`: admin@ecommerce.com/Admin123! ADMIN + 2 CUSTOMERS).
- [ ] `@WebMvcTest`: register → 201 + token; login bad creds → 401.
- [ ] **Verify gate:** `mvn -pl user-service -am verify` PASS. Commit `feat(user): rest controllers + seeder`.

---

# MILESTONE 5 — api-gateway

### Task 5.1: Gateway routes + JWT global filter
**Files:** `api-gateway/pom.xml` (`spring-cloud-starter-gateway`, jjwt-api/impl/jackson; NOT web — gateway is reactive). `ApiGatewayApplication.java`. `application.yml`: routes to lb://product-service, order-service, user-service with `Path` predicates; eureka client; discovery locator on.
- `infrastructure/security/JwtAuthGatewayFilter.java` (`GlobalFilter`): skip public paths (`POST /api/v1/auth/**`, `GET /api/v1/products/**`); else validate `Authorization: Bearer`, on success mutate request adding `X-User-Id`/`X-User-Role`, on failure 401.
- `OpenApiConfig`/aggregated swagger optional.
- [ ] Implement. **Verify gate:** `mvn -pl api-gateway -am package -DskipTests` SUCCESS. Commit `feat(gateway): routing + jwt validation`.

---

# MILESTONE 6 — Containerization & full-stack smoke test

### Task 6.1: Dockerfiles
- Create multi-stage `Dockerfile` in each of the 5 modules (`eclipse-temurin:17-jdk` builds the *whole* reactor `mvn -pl <module> -am package -DskipTests`, copies jar to `17-jre` runtime, `ENTRYPOINT java -jar app.jar`, EXPOSE the module port). Commit `chore: per-module dockerfiles`.

### Task 6.2: docker-compose.yml
**Files:** `docker-compose.yml` (root):
- `rabbitmq` (`rabbitmq:3-management`, 5672/15672, healthcheck `rabbitmq-diagnostics ping`)
- `postgres-products`, `postgres-orders`, `postgres-users` (each with healthcheck `pg_isready`, named volume)
- `discovery-server` (healthcheck on 8761)
- `product-service`, `order-service`, `user-service` (profile `prod`, env: SPRING_PROFILES_ACTIVE, DB url/user/pass, RABBIT host, EUREKA url, JWT_SECRET; `depends_on` with `condition: service_healthy`)
- `api-gateway` (depends on services + discovery)
- custom network `ecommerce-network`; all services `actuator/health` healthchecks.
- Create `docker-compose.dev.yml` (only rabbitmq + discovery; services run H2 locally) — optional convenience.
- [ ] Commit `chore: docker-compose full stack`.

### Task 6.3: Full-stack smoke test
- [ ] **Verify gate (FINAL):** `docker compose up --build -d`; wait for healthy; then run scripted smoke:
  1. `POST /api/v1/auth/register` (gateway:8080) → 201
  2. `POST /api/v1/auth/login` → JWT
  3. `GET /api/v1/products` → seeded products (note: prod profile has no seed → seed via ADMIN POST, or enable a one-off prod seed; **decision:** add a minimal product POST in smoke script using admin token)
  4. `POST /api/v1/orders` with a product → 201
  5. `PUT /api/v1/orders/{id}/confirm` → 200, verify stock decremented via `GET /api/v1/products/{id}/stock`
  6. Check Eureka dashboard lists all services; RabbitMQ UI shows queues.
- [ ] `docker compose down`. Commit nothing (verification only); record results.

### Task 6.4: README
**Files:** `README.md` with all 8 spec sections (description, Mermaid architecture diagram, prerequisites, run with/without Docker, env vars table, access URLs, curl examples, full purchase flow). Commit `docs: project readme`.

---

## Self-review notes
- **Spec coverage:** all 5 modules, all endpoint groups, both event flows, JWT, error handler, seeders, Docker, Swagger, README, representative tests — each mapped to a task above. ✅
- **Money duplication** across product/order is intentional (bounded-context isolation), not a DRY violation.
- **prod-profile seeding gap** flagged in 6.3: smoke test seeds products via ADMIN API rather than relying on dev seeder.
- **"Last admin" deactivation** rule lives in use case (needs repo count), domain only exposes `deactivate()`.
