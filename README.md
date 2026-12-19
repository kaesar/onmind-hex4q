# Hex4q - Hexagonal Architecture - Java & Quarkus

Hexagonal (ports & adapters) template on Quarkus 4, using imperative REST, Panache Active Record on H2 Database, Azure Blob storage, Kafka publishing and SmallRye Fault Tolerance.

## Requirements
- **Java 25**
- **Maven 3.9+** (wrapper included: `./mvnw`)
- [**OnMind-XFM**](https://github.com/kaesar/onmind-xfm) (optional for Blob storage emulation)
- [**OnMind-XDB**](https://github.com/kaesar/onmind-xdb) (optional for ABC client testing)
- [**OnMind-XIN**](https://github.com/kaesar/onmind-xin) (optional for Email notification testing)

## Architecture
- **Domain**: Pure business logic (Models, Services, Exceptions)
- **Application**: Orchestration (Ports in/out, Use Cases, DTOs, Mappers)
- **Infrastructure**: Adapters (Controllers, Persistence, Storage, WebClients, Events, Cache)
- **Transverse**: Cross-cutting concerns (Logging, Global Exceptions, Resilience)

## Technologies
- **Java 25**
- **Quarkus 4.0.1**
- **Maven 3.9.9**
- **Quarkus REST** (Jakarta REST)
- **Hibernate ORM Panache** (Active Record)
- **H2 Database** (In-memory)
- **Azure Blob Storage SDK**
- **Redis (Quarkus Redis Client)**
- **SmallRye Messaging Kafka**
- **SmallRye Fault Tolerance**
- **JUnit 5 + RestAssured**

## Features
- Hexagonal separation with Application Ports like my other project [hex4j](https://github.com/kaesar/onmind-hex4j)
- **Imperative** programming model with blocking endpoints executed on **Virtual Threads** (Java 25)
- Panache Active Record pattern (no repositories needed)
- Centralized error handling with standardized JSON responses
- Resilience guards (Circuit Breaker, Bulkhead, Rate Limit) for outbound calls
- Redis cache for ABC sheet queries
- Email notifications via SMTP (Quarkus Mailer)
- Automatic seed data in dev/test from `data-dev.sql` / `data-test.sql`
- Structured logging with Request ID and MDC (Mapped Diagnostic Context)
- YAML configuration (`application.yml`)

## Getting Started

### Run in Development mode
```bash
./mvnw quarkus:dev
```

> Alternative without tests: `./mvnw quarkus:dev -DskipTests`

### Run Tests
```bash
./mvnw test
```

### Build Jar
```bash
./mvnw package
```

### Build Native Executable
```bash
./mvnw package -Dnative
```

## API Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/health` | Service health status |
| `GET` | `/api/v1/roles` | List all roles |
| `POST` | `/api/v1/roles` | Create new role |
| `GET` | `/api/v1/roles/{id}` | Get role by ID |
| `PUT` | `/api/v1/roles/{id}` | Update role |
| `DELETE` | `/api/v1/roles/{id}` | Delete role |
| `GET` | `/api/v1/roles/search` | Search roles by name |
| `GET` | `/api/v1/roles/count` | Get total roles count |
| `GET` | `/api/v1/store/items` | List blobs from container |
| `GET` | `/api/v1/xdb/sheet` | Get data sheet from XDB/ABC |
| `POST` | `/api/v1/notifications/email` | Send email notification |

## Adapters Comparison (hex4q vs hex4j)

Summary of infrastructure adapters in this template compared to the Spring Boot version.

| Feature | hex4q (Quarkus) | hex4j (Spring Boot) |
|---|---|---|
| **REST Server** | Quarkus REST (Jakarta REST) | Spring MVC (Tomcat) |
| **Persistence** | Panache Active Record (H2) | JPA Repositories (H2) |
| **Resilience** | SmallRye Fault Tolerance | Resilience4j |
| **Messaging** | SmallRye Reactive Messaging (Kafka) | Spring Kafka |
| **HTTP Client** | MicroProfile REST Client (ABC/XDB) | RestClient |
| **Notification** | Quarkus Mailer (SMTP) | Spring Mail |
| **Storage** | Azure Blob SDK (XFM) | S3 SDK |
| **Cache** | Quarkus Redis Client | Spring Data Redis |

> Uses Quarkus for cloud-native (Kubernetes), higher performance, smaller scope in infrastructure adapters currently implemented (currently Web-Client, Kafka messaging, Blob Storage, Email notifications, Redis cache).

## Documentation
- **English**: this file.
- **Spanish**: [HELP.md](./HELP.md) — Design, settings, resilience and guide.

## License
MIT
