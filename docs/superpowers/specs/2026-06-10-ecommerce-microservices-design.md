# E-Commerce Microservices — Design & Execution Spec

**Date:** 2026-06-10
**Status:** Approved (pending user spec review)
**Project root:** `C:/Users/Fratt/Documents/Proyectos/e-commerce`

---

## 1. Goal

A **100% functional, compilable, runnable** e-commerce system of 5 Maven modules
demonstrating DDD + hexagonal architecture with Spring Boot, suitable for a
technical-interview / enterprise demo. Runs locally via `docker-compose up --build`.

The full functional requirements (domain model, endpoints, events, security,
error handling, seeders) live in the originating prompt and are treated as the
authoritative requirement source. This document records **architecture decisions,
deviations, and the verified execution plan** — not a restatement of the prompt.

---

## 2. Modules

| Module | Port | Bounded context | Key tech |
|--------|------|-----------------|----------|
| `discovery-server` | 8761 | Service registry | Netflix Eureka Server |
| `api-gateway` | 8080 | Edge routing + JWT validation | Spring Cloud Gateway (reactive) |
| `product-service` | 8081 | Product catalog + stock | JPA, RabbitMQ (consumer) |
| `order-service` | 8082 | Order lifecycle | JPA, Feign + Resilience4j, RabbitMQ (producer) |
| `user-service` | 8083 | Users + auth | JPA, Spring Security, JWT |

### Package layout (every business service)

```
com.ecommerce.{service}/
├── domain/         model · repository(ports) · service · event
├── application/    usecase · command · query · dto
├── infrastructure/ persistence(entity, mapper) · messaging · client
└── presentation/   controller · request · response · mapper
```

---

## 3. Stack (pinned)

- Spring Boot **3.2.5**, Spring Cloud **2023.0.1**, **Java 17**
- jjwt 0.12.3 · MapStruct 1.5.5.Final · Lombok · springdoc-openapi 2.5.0
- H2 (dev/test) · PostgreSQL (prod) · RabbitMQ 3-management

---

## 4. Toolchain handling (machine-specific)

This machine defaults to **Java 24**, on which Lombok 1.18.30 / MapStruct 1.5.5
annotation processing breaks.

- **Local builds:** prefix every Maven call with
  `JAVA_HOME=C:/Users/Fratt/.jdks/corretto-17.0.16` (verified present & working).
- **Container builds:** multi-stage Dockerfile, `eclipse-temurin:17-jdk` (build) →
  `eclipse-temurin:17-jre` (runtime). Container JDK is independent of host default.

---

## 5. Architecture decisions

1. **Gateway-centric auth.** `api-gateway` validates the JWT and injects
   `X-User-Id` / `X-User-Role`. Downstream services trust those headers and do not
   re-validate the token (internal-trust model). **Hardening:** in non-`dev`
   profiles, services reject inbound `X-User-*` headers that did not transit the
   gateway, to mitigate header spoofing. Documented as demo-grade in README.
2. **`user-service` retains full Spring Security + JWT** so it issues tokens at
   `/auth/login` and protects `/users/me` even when called standalone.
3. **Profiles:** `dev` = H2 in-memory + `DataInitializer` seeders + open Swagger;
   `prod` = PostgreSQL, no seeders. Docker Compose runs `prod`.
4. **Mapping:** MapStruct for domain↔JPA-entity and domain↔DTO. Lombok only in
   infrastructure/JPA entities and infra classes. **Domain model is pure POJO**
   (no Lombok, no JPA annotations) per requirement.
5. **Service discovery in Docker:** Eureka clients use `prefer-ip-address` and
   compose-network hostnames so Feign (`product-service`) resolves cross-container.
6. **Resilience:** Feign `ProductClient` in order-service backed by a
   Resilience4j circuit breaker + `ProductClientFallback`.

---

## 6. Async messaging

- Exchange `ecommerce.exchange` (topic).
- `order.placed.queue` ← `order.placed`; `order.cancelled.queue` ← `order.cancelled`.
- order-service publishes `OrderPlacedEvent` on confirm; product-service consumes it
  to do the final stock decrement and publishes `StockUpdatedEvent` when stock hits 0.

---

## 7. Error handling

`@RestControllerAdvice` `GlobalExceptionHandler` per service emitting the standard
error body (`timestamp, status, error, message, path, traceId`). Exception → HTTP map
per the prompt (404/409/422/401/403).

---

## 8. Test scope — **representative depth** (agreed)

Per business service:

- **Domain unit tests:** thorough — all business rules (stock reserve/release,
  order state transitions, Money/Email/Stock value objects). Pure JUnit, no Spring.
- **Use-case tests:** one happy path + one failure path each, repository mocked
  with Mockito.
- **Repository test:** one `@DataJpaTest` (H2) covering non-trivial queries.
- **Controller test:** one `@WebMvcTest` + MockMvc covering 2–3 representative
  endpoints and the error handler.

Tools: JUnit 5, Mockito, AssertJ.

---

## 9. Execution plan (incremental + verified)

Each step must pass its gate before the next begins.

| # | Step | Verify gate |
|---|------|-------------|
| 1 | parent POM + `discovery-server` | `mvn -pl discovery-server -am verify` |
| 2 | `product-service` (domain→app→infra→presentation→tests) | compile + tests green |
| 3 | `order-service` (+ Feign/Resilience4j + RabbitMQ producer) | compile + tests green |
| 4 | `user-service` (+ Spring Security/JWT) | compile + tests green |
| 5 | `api-gateway` (reactive JWT filter + routes) | compile |
| 6 | Dockerfiles + `docker-compose.yml` + README | `docker-compose up --build` smoke test |

All Maven commands run with `JAVA_HOME` pinned to Corretto 17.

---

## 10. Deliverables

- 5 compiling modules under a multi-module parent.
- `docker-compose.yml` (full stack: Eureka, gateway, 3 services, RabbitMQ, 3 Postgres)
  with healthchecks + custom `ecommerce-network`; `docker-compose.dev.yml` for H2.
- Per-service `application.yml` with `dev`/`prod` profiles, env-var-driven config.
- Swagger/OpenAPI per service.
- Data seeders (dev profile only).
- README: architecture, Mermaid diagram, prerequisites, run instructions, env vars,
  access URLs, curl examples, full purchase flow.

---

## 11. Out of scope (YAGNI)

- Distributed tracing backend (only a `traceId` correlation field).
- Payment, inventory reservation TTL, saga orchestration beyond the two events.
- Frontend UI.
- Exhaustive per-endpoint test coverage (see §8).
