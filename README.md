# mvcsb4 — URI Path-Based API Versioning with Spring Boot 4

A minimal demonstration of **URI path-segment API versioning** in Spring Boot 4.0.6, using the built-in `ApiVersioningAutoConfiguration` with a `{version}` path variable.

## Quick Start

```bash
./mvnw spring-boot:run
```

Requires **Java 25** and **Spring Boot 4.0.6**.

## How It Works

Spring Boot 4's API versioning auto-configuration extracts the version from a URL path segment. A single controller uses `{version}` in its `@RequestMapping`:

```java
@RestController
@RequestMapping(path = "/api/v{version}/products")
public class ProductController {

    @GetMapping(value = "/{id}", version = "1")
    public Product getProductById(@PathVariable Integer id) { ... }

    @GetMapping(value = "/{id}", version = "2")
    public ProductV2 getProductByIdV2(@PathVariable Integer id) { ... }
}
```

The configuration tells Spring which path segment index holds the version:

```properties
spring.mvc.apiversion.use.path-segment=1  # index of {version} in the path (0-based)
spring.mvc.apiversion.default=1
spring.mvc.apiversion.supported=1,2
```

At runtime, Spring's `ApiVersionRequestMappingHandlerMapping` extracts the version from the URL path segment and dispatches to the matching handler. The `{version}` path variable is consumed internally — it does not appear as a `@PathVariable` in your handler methods.

## Testing the Versioning

**V1** — legacy `name` field:
```bash
curl http://localhost:8080/api/v1/products/1
# {"id":1,"name":"RTX-5060"}
```

**V2** — renamed to `newName` (breaking schema change):
```bash
curl http://localhost:8080/api/v2/products/1
# {"id":2,"newName":"RTX-5070"}
```

**Unsupported version** — returns an error:
```bash
curl http://localhost:8080/api/v3/products/1
# 400 Bad Request
```

## Project Structure

```
src/main/java/com/example/mvcsb4/
├── Mvcsb4Application.java          # @SpringBootApplication entry point
├── controller/
│   └── ProductController.java      # Single controller with {version} path variable
└── model/
    ├── Product.java                # V1 model: id, name
    └── ProductV2.java              # V2 model: id, newName
```

## Key Takeaways

- **Single controller.** Both versions live in one class — the `version` attribute on `@GetMapping` routes to the correct handler.
- **Path-segment index.** `spring.mvc.apiversion.use.path-segment=1` tells Spring the version is at index 1 in the URL path (0-based: `/api` = 0, `v{version}` = 1).
- **Clean URLs.** The version is embedded in the URL — no custom headers or query params needed.
