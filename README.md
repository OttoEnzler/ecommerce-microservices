# E-Commerce Microservices

Plataforma de comercio electrónico construida como un sistema de **microservicios** con arquitectura **DDD + hexagonal**. Cada servicio organiza su código en capas puras y desacopladas: dominio (POJOs sin dependencias de framework), aplicación (casos de uso y puertos), infraestructura (persistencia, mensajería, clientes Feign) y presentación (controladores REST). La comunicación entre servicios es síncrona vía **Feign** para operaciones de negocio críticas, y asíncrona vía **RabbitMQ** para eventos de dominio.

---

## Tabla de contenidos

1. [Diagrama de arquitectura](#diagrama-de-arquitectura)
2. [Stack tecnológico](#stack-tecnológico)
3. [Requisitos previos](#requisitos-previos)
4. [Ejecución con Docker (recomendado)](#ejecución-con-docker-recomendado)
5. [Ejecución sin Docker (modo dev)](#ejecución-sin-docker-modo-dev)
6. [Variables de entorno](#variables-de-entorno)
7. [URLs de acceso](#urls-de-acceso)
8. [Ejemplos de peticiones curl](#ejemplos-de-peticiones-curl)
9. [Flujo completo de una compra](#flujo-completo-de-una-compra)
10. [Estructura del proyecto](#estructura-del-proyecto)
11. [Notas y limitaciones](#notas-y-limitaciones)

---

## Diagrama de arquitectura

### Mermaid

```mermaid
graph TD
    CLIENT["Cliente HTTP"]

    subgraph Gateway
        GW["api-gateway :8080<br/>JWT validation · header injection"]
    end

    subgraph Services
        US["user-service :8083<br/>Auth / JWT"]
        PS["product-service :8081<br/>Catálogo + Stock"]
        OS["order-service :8082<br/>Pedidos"]
    end

    subgraph Registry
        EU["discovery-server :8761<br/>Netflix Eureka"]
    end

    subgraph Messaging
        RMQ["RabbitMQ :5672<br/>ecommerce.exchange"]
    end

    subgraph Databases
        DBU[("userdb<br/>PostgreSQL :5435")]
        DBP[("productdb<br/>PostgreSQL :5433")]
        DBO[("orderdb<br/>PostgreSQL :5434")]
    end

    CLIENT -->|"HTTPS"| GW
    GW --> US
    GW --> PS
    GW --> OS

    GW -.->|"register/discover"| EU
    US -.->|"register/discover"| EU
    PS -.->|"register/discover"| EU
    OS -.->|"register/discover"| EU

    OS -->|"Feign: GET product / reserve stock"| PS

    OS -->|"OrderPlacedEvent / OrderCancelledEvent"| RMQ
    RMQ -->|"consume events"| PS

    US --- DBU
    PS --- DBP
    OS --- DBO
```

### ASCII (respaldo)

```
 ┌─────────────┐
 │   Cliente   │
 └──────┬──────┘
        │ HTTP :8080
 ┌──────▼──────────────────────────────┐
 │           api-gateway               │
 │   (JWT validation, header inject)   │
 └──┬────────────┬──────────┬──────────┘
    │            │          │
    ▼            ▼          ▼
┌───────┐  ┌─────────┐  ┌──────────┐
│ user  │  │ product │  │  order   │
│ :8083 │  │  :8081  │  │  :8082   │
└───┬───┘  └────┬────┘  └────┬─────┘
    │           │   ▲        │  Feign
    │           │   └────────┘
    │           │  RabbitMQ events
    │           └──────────────────────►┐
    │                                   │ ecommerce.exchange
    │           ◄──────────────────────┘
    │
    ▼      ▼           ▼
 userdb  productdb   orderdb    ← PostgreSQL
         (cada servicio su propia DB)

          ┌──────────────────┐
          │  discovery-server │  ← todos se registran aquí
          │  Eureka :8761     │
          └──────────────────┘
```

---

## Stack tecnológico

| Componente            | Versión / Detalle                          |
|-----------------------|--------------------------------------------|
| Java                  | 17                                         |
| Spring Boot           | 3.2.5                                      |
| Spring Cloud          | 2023.0.1                                   |
| Spring Cloud Gateway  | Reactivo (WebFlux)                         |
| Netflix Eureka        | Server + Client                            |
| OpenFeign             | Spring Cloud OpenFeign + Resilience4j CB   |
| Spring Security       | 6.x + JWT (jjwt 0.12.3)                   |
| Spring Data JPA       | + Hibernate                                |
| RabbitMQ              | 3.x (imagen `rabbitmq:3-management`)       |
| PostgreSQL            | 16 (imagen `postgres:16-alpine`)           |
| H2                    | In-memory para perfil `dev`                |
| Lombok                | 1.18.30 (solo entidades e infra)           |
| MapStruct             | 1.5.5.Final                                |
| springdoc-openapi     | 2.5.0 (Swagger UI)                         |
| Maven                 | 3.9+ (multi-módulo)                        |
| Docker / Compose      | Docker Engine 24+                          |

---

## Requisitos previos

- **Java 17** (JDK, no solo JRE)
- **Maven 3.9+**
- **Docker** y **Docker Compose** (para el stack completo)

> **Importante — máquinas con JDK por defecto > 17:**
> Lombok y MapStruct requieren que el compilador use exactamente Java 17.
> Si tu `JAVA_HOME` apunta a una versión superior, establécelo antes de compilar:
>
> ```bash
> # Linux / macOS
> export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
> mvn clean package -DskipTests
>
> # Windows PowerShell
> $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
> mvn clean package -DskipTests
>
> # Windows CMD
> set JAVA_HOME=C:\Program Files\Java\jdk-17
> mvn clean package -DskipTests
> ```

---

## Ejecución con Docker (recomendado)

Este es el método más sencillo. Levanta todos los servicios, las tres bases de datos PostgreSQL y RabbitMQ con datos de prueba precargados (perfil `prod,seed`).

### 1. Compilar los JARs

```bash
# Asegúrate de que JAVA_HOME apunta a JDK 17 antes de ejecutar esto
mvn clean package -DskipTests
```

### 2. Levantar el stack completo

```bash
docker compose up --build
```

Docker construye las imágenes, espera a que cada dependencia esté sana (health checks) y arranca los servicios en el orden correcto:
`rabbitmq + postgres* → discovery-server → product/order/user-service → api-gateway`

### 3. Verificar que todo está en pie

Abre el dashboard de Eureka: [http://localhost:8761](http://localhost:8761)

Deberías ver registrados: `PRODUCT-SERVICE`, `ORDER-SERVICE`, `USER-SERVICE`, `API-GATEWAY`.

### 4. Apagar el stack

```bash
# Solo detener los contenedores (conserva los volúmenes de datos)
docker compose down

# Detener y eliminar también los volúmenes (borra las bases de datos)
docker compose down -v
```

---

## Ejecución sin Docker (modo dev)

Útil para desarrollo local. Los servicios de negocio corren con perfil `dev`, que usa **H2 en memoria** y carga datos de prueba automáticamente. Solo RabbitMQ y Eureka se ejecutan en Docker.

### 1. Levantar la infraestructura mínima

```bash
docker compose -f docker-compose.dev.yml up -d
```

Esto inicia RabbitMQ (`:5672`, `:15672`) y el discovery-server (`:8761`).

### 2. Arrancar cada servicio de negocio

Ejecuta los siguientes comandos **en orden** y en terminales separadas (o en segundo plano):

```bash
# 1. user-service
mvn -pl user-service spring-boot:run -Dspring-boot.run.profiles=dev

# 2. product-service
mvn -pl product-service spring-boot:run -Dspring-boot.run.profiles=dev

# 3. order-service
mvn -pl order-service spring-boot:run -Dspring-boot.run.profiles=dev

# 4. api-gateway (último, necesita que los anteriores estén registrados en Eureka)
mvn -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=dev
```

> **Orden importante:** siempre levanta el discovery-server primero, luego los servicios de negocio, y el api-gateway al final.

---

## Variables de entorno

Estas variables se configuran en `docker-compose.yml` para el stack de producción. En modo `dev` los valores son gestionados por los archivos `application.yml` de cada módulo.

| Variable                | Descripción                                      | Valor por defecto (Docker stack)                                        |
|-------------------------|--------------------------------------------------|-------------------------------------------------------------------------|
| `SPRING_PROFILES_ACTIVE`| Perfiles activos de Spring                       | `prod,seed`                                                             |
| `EUREKA_URL`            | URL completa del servidor Eureka                 | `http://discovery-server:8761/eureka`                                   |
| `DB_HOST`               | Host de la base de datos PostgreSQL              | `postgres-products` / `postgres-orders` / `postgres-users`             |
| `DB_PORT`               | Puerto de PostgreSQL                             | `5432`                                                                  |
| `DB_NAME`               | Nombre de la base de datos                       | `productdb` / `orderdb` / `userdb`                                      |
| `DB_USER`               | Usuario de la base de datos                      | `product` / `order` / `user`                                            |
| `DB_PASSWORD`           | Contraseña de la base de datos                   | `product` / `order` / `user`                                            |
| `RABBIT_HOST`           | Host de RabbitMQ                                 | `rabbitmq`                                                              |
| `RABBIT_USER`           | Usuario de RabbitMQ                              | `guest`                                                                 |
| `RABBIT_PASSWORD`       | Contraseña de RabbitMQ                           | `guest`                                                                 |
| `JWT_SECRET`            | Secreto HS256 para firmar/verificar JWT (32+ bytes) | `change-me-in-prod-this-is-a-dev-only-secret-please-override-32bytes-min` |
| `JWT_EXPIRATION`        | Tiempo de vida del token en milisegundos         | `86400000` (24 horas)                                                   |

---

## URLs de acceso

| Servicio                   | URL                                          | Notas                              |
|----------------------------|----------------------------------------------|------------------------------------|
| API Gateway (punto de entrada) | http://localhost:8080                   | Todas las peticiones van por aquí  |
| Eureka Dashboard           | http://localhost:8761                        | Registro de servicios              |
| RabbitMQ Management UI     | http://localhost:15672                       | Usuario: `guest` / Pass: `guest`   |
| **Swagger UI agregado (gateway)** | **http://localhost:8080/swagger-ui.html** | **Recomendado.** Dropdown con product/order/user; botón **Authorize** para pegar el JWT y probar el flujo a través del gateway |
| Swagger UI — product-service | http://localhost:8081/swagger-ui.html      | Acceso directo al servicio          |
| Swagger UI — order-service   | http://localhost:8082/swagger-ui.html      | Acceso directo al servicio          |
| Swagger UI — user-service    | http://localhost:8083/swagger-ui.html      | Acceso directo al servicio          |

> **Para probar login + JWT:** abre el Swagger agregado del gateway → expande `POST /api/v1/auth/login`, haz *Try it out* con `admin@ecommerce.com` / `Admin123!` → copia el `token` de la respuesta → botón **Authorize** (arriba a la derecha) → pega el token → ya puedes ejecutar endpoints protegidos (crear/confirmar órdenes, operaciones ADMIN) y el gateway validará el JWT e inyectará `X-User-Id`/`X-User-Role`. Nota: el Swagger directo de product/order (`:8081`/`:8082`) no valida JWT (confían en los headers del gateway), así que para probar seguridad usa el Swagger del gateway.

---

## Ejemplos de peticiones curl

Todos los ejemplos usan el API Gateway en `http://localhost:8080`. Asegúrate de que el stack esté corriendo antes de ejecutarlos.

### Autenticación

```bash
# Login como administrador y guardar el token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@ecommerce.com","password":"Admin123!"}' \
  | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo "Admin token: $TOKEN"
```

```bash
# Login como cliente
CUSTOMER_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@ecommerce.com","password":"Customer123!"}' \
  | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo "Customer token: $CUSTOMER_TOKEN"
```

```bash
# Registro de un nuevo cliente
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Maria",
    "lastName": "Lopez",
    "email": "maria@example.com",
    "password": "Secure123!"
  }'
```

### Productos

```bash
# Listar todos los productos (ruta pública, no requiere token)
curl -s http://localhost:8080/api/v1/products | jq .
```

```bash
# Consultar stock de un producto específico
curl -s http://localhost:8080/api/v1/products/1/stock \
  -H "Authorization: Bearer $TOKEN" | jq .
```

### Pedidos

```bash
# Crear una orden (como cliente autenticado)
# Reemplaza los valores de productId con IDs válidos de tu catálogo
curl -s -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "shippingAddress": {
      "street": "Av. Siempre Viva 123",
      "city": "Springfield",
      "state": "Capitalino",
      "zipCode": "12345",
      "country": "MX"
    },
    "items": [
      {"productId": 1, "quantity": 2},
      {"productId": 3, "quantity": 1}
    ],
    "currency": "MXN"
  }' | jq .
```

```bash
# Confirmar una orden (reserva stock síncronamente vía Feign)
# Reemplaza {ORDER_ID} con el ID devuelto al crear la orden
ORDER_ID=1

curl -s -X PUT http://localhost:8080/api/v1/orders/${ORDER_ID}/confirm \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq .
```

```bash
# Consultar el estado de la orden
curl -s http://localhost:8080/api/v1/orders/${ORDER_ID} \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq .
```

---

## Flujo completo de una compra

El siguiente diagrama muestra los pasos de una compra exitosa, indicando qué es síncrono (Feign) y qué es asíncrono (RabbitMQ):

```
Cliente                  api-gateway         order-service        product-service      RabbitMQ
  │                          │                     │                    │                  │
  │─── POST /auth/login ────►│────────────────────►│user-service        │                  │
  │◄── JWT token ────────────│                     │                    │                  │
  │                          │                     │                    │                  │
  │─── POST /orders ────────►│──── [1] ───────────►│                    │                  │
  │                          │                     │──── [2] Feign ─────►│                  │
  │                          │                     │◄─── snapshots ──────│                  │
  │◄── 201 PENDING ──────────│◄────────────────────│                    │                  │
  │                          │                     │                    │                  │
  │─── PUT /orders/1/confirm►│──── [3] ───────────►│                    │                  │
  │                          │                     │──── [4] Feign ─────►│                  │
  │                          │                     │     reserve stock   │                  │
  │                          │                     │◄─── 200 OK ─────────│                  │
  │                          │                     │────── [5] ──────────────────────────►│
  │                          │                     │     OrderPlacedEvent                  │
  │◄── 200 CONFIRMED ────────│◄────────────────────│                    │                  │
  │                          │                     │                    │◄── [6] consume ──│
  │                          │                     │                    │  (actualiza stock)│
```

**Paso a paso:**

1. **Crear orden** (`POST /api/v1/orders`): `order-service` recibe el comando con los ítems. Valida que el cliente esté autenticado (header `X-User-Id` inyectado por el gateway).

2. **Snapshot de productos** (síncrono — Feign): `order-service` llama a `product-service` para obtener nombre y precio actuales de cada producto. Los valores quedan fijos en la orden (protección contra cambios de precio posteriores). La orden se guarda en estado `PENDING`.

3. **Confirmar orden** (`PUT /api/v1/orders/{id}/confirm`): el cliente solicita la confirmación de su orden pendiente.

4. **Reserva de stock** (síncrono — Feign): `order-service` llama a `product-service` para decrementar el stock de cada ítem. Si algún producto no tiene stock suficiente, `product-service` responde con `409 Conflict` y la confirmación falla (la orden permanece en `PENDING`).

5. **Publicar evento** (asíncrono — RabbitMQ): si la reserva fue exitosa, `order-service` publica un `OrderPlacedEvent` al exchange `ecommerce.exchange`, la orden pasa a estado `CONFIRMED` y se responde al cliente.

6. **Consumir evento en product-service** (asíncrono): `product-service` escucha la cola `order.placed.queue` y puede reaccionar al evento, por ejemplo publicando un `StockUpdatedEvent` si algún producto llegó a stock 0.

**Cancelar una orden confirmada:**
- El cliente llama a `DELETE /api/v1/orders/{id}` (o el endpoint de cancelación).
- `order-service` publica un `OrderCancelledEvent` a la cola `order.cancelled.queue`.
- `product-service` consume el evento y repone el stock de los ítems cancelados.

---

## Estructura del proyecto

```
e-commerce/                         ← raíz del multi-módulo Maven
├── pom.xml                         ← POM padre (dependencyManagement)
├── docker-compose.yml              ← stack completo (prod + seed)
├── docker-compose.dev.yml          ← solo RabbitMQ + Eureka para dev local
│
├── discovery-server/               ← Netflix Eureka :8761
├── api-gateway/                    ← Spring Cloud Gateway :8080
│
├── user-service/                   ← Auth + JWT :8083
├── product-service/                ← Catálogo + Stock :8081
└── order-service/                  ← Pedidos :8082
```

**Estructura interna de un servicio** (ejemplo: `order-service`):

```
order-service/src/main/java/com/ecommerce/order/
│
├── domain/                         ← Núcleo puro (sin dependencias de framework)
│   ├── model/                      │  Order, OrderItem, OrderStatus, Money, Address…
│   ├── event/                      │  OrderPlacedEvent, OrderCancelledEvent…
│   ├── repository/                 │  OrderRepository (puerto de salida — interfaz)
│   └── exception/                  │  Excepciones de dominio
│
├── application/                    ← Casos de uso y puertos (orquestación)
│   ├── usecase/                    │  CreateOrderUseCase, ConfirmOrderUseCase…
│   ├── port/                       │  ProductCatalogPort, OrderEventPublisher
│   ├── command/                    │  CreateOrderCommand, OrderLineCommand
│   ├── dto/                        │  ProductSnapshot, OrderDto…
│   └── exception/                  │  InsufficientStockException…
│
├── infrastructure/                 ← Adaptadores de salida (Lombok permitido aquí)
│   ├── persistence/                │  JPA entities, repositorio Spring Data, mapper
│   ├── client/                     │  ProductClient (Feign), ProductCatalogAdapter
│   ├── messaging/                  │  RabbitConfig, RabbitOrderEventPublisher
│   └── config/                     │  OpenApiConfig, DataInitializer (seed)
│
└── presentation/                   ← Adaptador de entrada (REST)
    ├── controller/                 │  OrderController
    ├── request/                    │  CreateOrderRequest, AddressRequest…
    ├── response/                   │  OrderResponse, OrderItemResponse…
    ├── security/                   │  RoleChecker (lee X-User-Role)
    └── GlobalExceptionHandler
```

---

## Notas y limitaciones

### Modelo de confianza de headers (demo-grade)

El API Gateway valida el JWT y luego inyecta los headers `X-User-Id` y `X-User-Role` hacia los servicios internos. Los servicios de negocio confían ciegamente en esos headers sin re-validar el token. Esto es aceptable en una red interna controlada (misma red Docker), pero en un entorno productivo real se recomienda:

- Validar el JWT también en cada servicio.
- Usar mTLS entre servicios internos.
- Opcionalmente, un servicio de identidad centralizado (e.g., Keycloak).

El gateway actualmente **elimina** cualquier header `X-User-*` que venga del cliente externo antes de procesarlo, lo que mitiga el riesgo de spoofing.

### Secreto JWT por defecto

El valor por defecto de `JWT_SECRET` en el `docker-compose.yml` es:

```
change-me-in-prod-this-is-a-dev-only-secret-please-override-32bytes-min
```

**Este secreto NUNCA debe usarse en producción.** Configura una variable de entorno segura antes de cualquier despliegue real.

### Credenciales de prueba (solo perfiles `dev` / `seed`)

| Rol      | Email                    | Contraseña     |
|----------|--------------------------|----------------|
| ADMIN    | admin@ecommerce.com      | `Admin123!`    |
| CUSTOMER | john@ecommerce.com       | `Customer123!` |
| CUSTOMER | jane@ecommerce.com       | `Customer123!` |

### Rutas públicas (no requieren JWT)

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/products/**`

### Operaciones restringidas a ADMIN

- Crear, actualizar y eliminar productos (`POST/PUT/DELETE /api/v1/products/**`)
- Marcar órdenes como enviadas o entregadas (`PUT /api/v1/orders/{id}/ship`, `PUT /api/v1/orders/{id}/deliver`)
