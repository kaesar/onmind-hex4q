# OnMind Hex4q — Arquitectura Hexagonal con Quarkus

Implementación de referencia de arquitectura hexagonal (Ports and Adapters) usando Java 25 y Quarkus 4.0.1, enfocada en programación imperativa/bloqueante y alto rendimiento con imagen nativa.

## Características

- **Stack Moderno**: Java 25, Quarkus 4.0.1 y Maven.
- **Persistencia**: Hibernate ORM con Panache usando el patrón **Active Record** (entidades con comportamiento, sin necesidad de repositorios explícitos).
- **Programación Imperativa**: Endpoints Jakarta REST (Quarkus REST) síncronos.
- **Resiliencia**: Integración de SmallRye Fault Tolerance (Circuit Breaker, Bulkhead, Rate Limit) aplicada mediante guards programáticos.
- **Mensajería**: Publicador Kafka integrado mediante SmallRye Reactive Messaging (Emitter).
- **Almacenamiento**: Adaptador para Azure Blob Storage integrado con el emulador OnMind-XFM.

## Requisitos Previos

- **Java 25** (`sdk use java 25.0.2-graalce`)
- **Maven 3.9+** (incluido en el repositorio vía `./mvnw`)
- **Docker** (opcional, para Dev Services de Quarkus)

## Arquitectura

### Estructura de Paquetes

```text
co.onmind.hex
├── domain/                   # Capa de Dominio (Lógica pura)
│   ├── models/               # Modelos (Role, StoreItem)
│   ├── services/             # Reglas de negocio (RoleService)
│   └── exceptions/           # Excepciones de dominio
├── application/              # Capa de Aplicación (Orquestación)
│   ├── dto/                  # Objetos de transferencia (AbcRequest, RoleResponse)
│   ├── mappers/              # Mapeo Application <-> Domain
│   ├── ports/                # Puertos (Interfaces) de Entrada y Salida
│   └── usecases/             # Casos de uso (RoleUseCase, StoreUseCase)
├── infrastructure/           # Capa de Infraestructura (Adaptadores)
│   ├── controllers/          # Endpoints REST
│   ├── persistence/          # Panache Active Record + Adaptadores
│   ├── storage/              # Azure Blob Adapter
│   ├── webclients/           # Cliente REST para ABC/XDB
│   ├── events/               # Kafka Publisher
│   └── configuration/        # Productores CDI y Configuración
└── transverse/               # Componentes Transversales
    ├── exceptions/           # ExceptionMappers globales
    ├── logging/              # Filtros de logging con requestId
    └── resilience/           # Definición de Guards (FT)
```

### Manejo de Errores

Se utiliza `GlobalExceptionHandler` para centralizar las excepciones. El mapeo a HTTP es:

| Excepción | Status | Código |
|---|---|---|
| `RoleNotFoundException` | 404 | `NOT_FOUND` |
| `DuplicateRoleException` | 409 | `CONFLICT` |
| `IllegalArgumentException` | 400 | `VALIDATION_ERROR` |
| `FT Exceptions (CB/RateLimit)` | 503 | `SERVICE_UNAVAILABLE` |

## Persistencia con Panache Active Record

A diferencia de Spring Boot, Quarkus fomenta el patrón Active Record. La entidad `RoleEntity` extiende de `PanacheEntity`, lo que permite realizar consultas estáticas:

```java
RoleEntity.listAll();
RoleEntity.findById(id);
entity.persist();
```

Esto simplifica la infraestructura eliminando interfaces de repositorio innecesarias en esta arquitectura.

Además, se incluye carga automática de datos semilla para entornos de desarrollo y pruebas mediante los scripts `data-dev.sql` y `data-test.sql` configurados en las propiedades de Hibernate ORM.

## Resiliencia

Se han definido Guards programáticos para los adaptadores de salida (`abc` y `blob`):

- **Circuit Breaker**: Evita llamadas a sistemas caídos.
- **Bulkhead**: Limita la concurrencia máxima por adaptador.
- **Rate Limit**: Controla la tasa de peticiones por segundo.

Configuración en `application.properties`:
```properties
app.resilience.abc.max-concurrent-calls=20
app.resilience.abc.rate-limit-per-period=50
```

## Configuración de Adaptadores

### Notificaciones (Email)

Implementación de envíos mediante SMTP usando Quarkus Mailer.

- **Adaptador**: `SmtpEmailAdapter` integrado con el emulador OnMind-XIN.
- **Configuración**: `quarkus.mailer.*` apuntando a `localhost:1025`.
- **Modo Mock**: En tests se utiliza `MockMailbox`.
- **HTML**: Soporte opcional para contenido HTML.
- **Seguridad**: Gate en runtime mediante `app.notification.email.endpoint-enabled` (devuelve 404 si está inactivo).

### Blob Storage (vía XFM)
La plantilla apunta por defecto a OnMind-XFM en el puerto 8793.
Para usarlo:
1. Iniciar XFM: `bun run dev`
2. Configurar `app.blob.key` con el Base64 de la cuenta.

### Kafka
El publicador Kafka está desactivado por defecto (`app.kafka.enabled=false`). Se activa con el perfil `kafka`:
```bash
./mvnw quarkus:dev -Dquarkus.profile=dev,kafka
```

## Testing

1. **Unitarios**: Mockito puro para dominio y casos de uso.
2. **Integración**: `@QuarkusTest` + RestAssured para controllers y persistencia.
3. **Nativos**: `@QuarkusIntegrationTest` para validar el binario nativo.

## Limitaciones de esta Fase
- H2 como base de datos por defecto (configurada para memoria).
- Kafka Publisher implementado pero sin suscriptores en la lógica de negocio actual.
- Sin soporte para scripting JS o AWS Lambda (disponibles en `hex4j`).

## Licencia
MIT
