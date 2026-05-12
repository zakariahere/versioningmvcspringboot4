# mvcsb4 — Header-Based API Versioning with Spring Boot 4

A minimal demonstration of **header-driven API versioning** in Spring Boot 4.0.6, using only declarative configuration — no custom interceptors, filters, or annotations.

## Quick Start

```bash
./mvnw spring-boot:run
```

Requires **Java 25** and **Spring Boot 4.0.6**.

## How It Works

Spring Boot 4 ships with built-in API versioning auto-configuration (`ApiVersioningAutoConfiguration`). Three properties in `application.properties` activate it:

```properties
spring.mvc.apiversion.use.header=X-API-Version   # read version from this request header
spring.mvc.apiversion.default=1.0                 # fallback when header is absent
spring.mvc.apiversion.supported=1.0,2.0           # whitelist of allowed versions
```

The controller maps the same URL pattern to different handler methods using the `version` attribute on `@GetMapping`:

```java
@GetMapping(value = "/{id}", version = "1.0")
public Product getProductById(@PathVariable Integer id) { ... }

@GetMapping(value = "/{id}", version = "2.0")
public ProductV2 getProductByIdV2(@PathVariable Integer id) { ... }
```

At runtime, Spring's `ApiVersionRequestMappingHandlerMapping` extracts the version from the `X-API-Version` header and dispatches to the matching handler.

## Testing the Versioning

**V1** — legacy `name` field:
```bash
curl -H "X-API-Version: 1.0" http://localhost:8080/api/products/1
# {"id":1,"name":"RTX-5060"}
```

**V2** — renamed to `newName` (breaking schema change):
```bash
curl -H "X-API-Version: 2.0" http://localhost:8080/api/products/1
# {"id":2,"newName":"RTX-5070"}
```

**Default** — omit the header to get the configured default (1.0):
```bash
curl http://localhost:8080/api/products/1
# {"id":1,"name":"RTX-5060"}
```

## Project Structure

```
src/main/java/com/example/mvcsb4/
├── Mvcsb4Application.java          # @SpringBootApplication entry point
├── controller/
│   └── ProductController.java      # REST controller with versioned endpoints
└── model/
    ├── Product.java                # V1 model: id, name
    └── ProductV2.java              # V2 model: id, newName
```

## Key Takeaways

- **No boilerplate.** Versioning is configured entirely through `application.properties` and the `version` attribute on request-mapping annotations.
- **Version sources.** In addition to `use.header`, Spring Boot 4 supports `use.parameter` (query param) and `use.path` (URL path segment). Only the header source is demonstrated here.
- **Backwards compatibility.** The `spring.mvc.apiversion.default` property ensures clients that don't send a version header still get a working response (V1).
- **Explicit allowlist.** `spring.mvc.apiversion.supported` rejects requests with unknown versions, protecting against misconfigured clients.
