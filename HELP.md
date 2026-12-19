# OnMind Hex4q — Arquitectura Hexagonal con Quarkus

Implementación de referencia de arquitectura hexagonal (Ports and Adapters) usando Java 25 y Quarkus 4.0.1, enfocada en programación imperativa/bloqueante y alto rendimiento con imagen nativa.

## Características

- **Stack Moderno**: Java 25, Quarkus 4.0.1 y Maven.
- **Persistencia**: Hibernate ORM con Panache usando el patrón **Active Record** (entidades con comportamiento, sin necesidad de repositorios explícitos).
- **Programación Imperativa**: Endpoints Jakarta REST (Quarkus REST) síncronos.
- **Virtual Threads**: Ejecución escalable de I/O bloqueante sobre hilos virtuales de Java 25.
- **Resiliencia**: Integración de SmallRye Fault Tolerance (Circuit Breaker, Bulkhead, Rate Limit) aplicada mediante guards programáticos.
- **Caché**: Implementación de caché para consultas externas usando **Redis**.
- **Mensajería**: Publicador Kafka integrado mediante SmallRye Reactive Messaging (Emitter), configurado como opcional.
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
│   ├── webclients/           # Cliente REST para ABC/XDB (con Decorador de Caché)
│   ├── cache/                # Adaptador de Redis (con Resiliencia)
│   ├── events/               # Kafka Publisher (Condicional)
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

A diferencia de Spring Boot, Quarkus fomenta el patrón Active Record. La entidad `RoleEntity` extiende de `PanacheEntityBase`, lo que permite realizar consultas estáticas y manejar IDs de tipo IDENTITY.

```java
RoleEntity.listAll();
RoleEntity.findById(id);
entity.persist();
```

Esto simplifica la infraestructura eliminando interfaces de repositorio innecesarias en esta arquitectura.

Además, se incluye carga automática de datos semilla para entornos de desarrollo y pruebas mediante los scripts `data-dev.sql` y `data-test.sql` configurados en las propiedades de Hibernate ORM.

## Virtual Threads

Esta plantilla utiliza **hilos virtuales** (Java 25) para la ejecución de endpoints REST bloqueantes, permitiendo una alta concurrencia con un modelo de programación imperativo simple.

- **Configuración**: `quarkus.rest.blocking.signatures.execution.mode=virtual-thread`.
- **Verificación**: Los logs de `LoggingFilter` muestran hilos con el prefijo `VirtualThread`.
- **Ventaja**: El I/O bloqueante (JDBC, REST Client, Mailer) desmonta el hilo virtual del carrier thread sin bloquear workers físicos.

## Resiliencia

Se han definido Guards programáticos para los adaptadores de salida (`abc` y `blob`):

- **Circuit Breaker**: Evita llamadas a sistemas caídos.
- **Bulkhead**: Limita la concurrencia máxima por adaptador.
- **Rate Limit**: Controla la tasa de peticiones por segundo.

Configuración en `application.yml`:
```yaml
app:
  resilience:
    abc:
      max-concurrent-calls: 20
      rate-limit-per-period: 50
```

## Caché Redis

Se implementa una capa de caché para el adaptador ABC/XDB mediante el decorador `CachedAbcAdapter`.

- **Puerto**: `CachePort` para abstracción de operaciones de caché.
- **Adaptador**: `RedisCacheAdapter` usando la API bloqueante de Quarkus Redis Client.
- **Alcance**: Solo se cachean las consultas de tipo `sheet` (lectura).
- **Robustez**: 
    - **Circuit Breaker**: Si Redis falla repetidamente, el adaptador abre su propio circuito para fallar rápido y evitar latencias de red.
    - **Timeout**: Limitado a 500ms para minimizar impacto en peticiones de negocio.
    - **Health**: El estado de Redis se ha excluido de la readiness del Pod (`health.enabled: false`) ya que la caché es opcional.
    - **Fallback**: Cualquier error de Redis provoca un fallback silencioso al downstream original.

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

### Kafka (Mensajería)

El publicador Kafka está diseñado como un componente **opcional y resiliente**.

- **Activación**: Por defecto está desactivado (`app.kafka.enabled=false`). Se activa con el perfil `kafka`:
  ```bash
  ./mvnw quarkus:dev -Dquarkus.profile=dev,kafka
  ```
- **Robustez**: 
    - Si el perfil `kafka` no está activo, el adaptador condicional no se inicializa, no se crea el producer ni se intenta conectar al broker (evitando warnings de arranque y uso de Docker).
    - Se utiliza `NoOpEventPublisherAdapter` como fallback automático cuando Kafka está desactivado.
    - Si está activo y el broker cae, los errores de `NetworkClient` se silencian mediante el nivel de log `ERROR` configurado en el perfil para evitar ruido constante de reintentos.
    - Los fallos de entrega se loguean asíncronamente sin bloquear el hilo de ejecución ni romper la respuesta al cliente.
    - **Timeout**: `max-block-ms` ajustado a 1s para evitar bloqueos prolongados esperando metadata del broker.
- **Health**: Excluido de la readiness por defecto para no comprometer la disponibilidad del servicio ante fallos en el bus de eventos.

## Perfiles y Configuración

La configuración se gestiona mediante el archivo `application.yml`.

- **Perfiles**: `dev`, `test`, `prod` y el perfil custom `kafka`.
- **Prioridad**: Las variables de entorno sobreescriben los valores del YAML.
- **Mantenimiento**: Si se eliminan archivos de recursos (como la migración de `.properties` a `.yml`), es necesario ejecutar `./mvnw clean` para eliminar copias obsoletas en la carpeta `target/` que podrían reactivar componentes no deseados.
- **Continuous Testing**: Desactivado por defecto en el perfil `dev` para mantener una consola limpia; se puede habilitar con `quarkus.test.continuous-testing=enabled`.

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
