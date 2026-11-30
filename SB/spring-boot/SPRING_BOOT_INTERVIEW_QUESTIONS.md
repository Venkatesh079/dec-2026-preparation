# Spring Boot interview questions and answers — 5+ years

For an experienced developer, a strong answer explains **what happens, why it happens, when to use it, and what can fail**. Code snippets omit routine imports and supporting classes unless needed to explain the behavior.

## Basic: Spring and Boot foundations

### 1. What is the difference between Spring Framework and Spring Boot?

**Answer:** Spring Framework provides dependency injection, AOP, transactions, web frameworks, and other application infrastructure. Boot builds on it with conditional auto-configuration, dependency management, application startup conventions, and production integrations.

**Example:** Spring MVC handles an HTTP request. Boot can configure the MVC infrastructure and an embedded servlet server based on dependencies and configuration.

**Follow-up:** Boot reduces configuration work; it does not remove the need to understand the underlying Spring beans.

### 2. What does `@SpringBootApplication` do?

It combines `@SpringBootConfiguration`, `@EnableAutoConfiguration`, and `@ComponentScan`.

```java
@SpringBootApplication
public class OrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}
```

Put the application class in a root application package, such as `com.example.orders`, so component scanning covers intended subpackages. Classes outside those packages may require explicit imports or scanning configuration.

### 3. How does auto-configuration work?

Boot imports candidate auto-configurations and evaluates conditions against the classpath, existing beans, properties, and application type. Many configurations back off when an application supplies a matching bean.

**Example:** A user-defined `DataSource` can replace Boot's default database connection configuration.

Start with `--debug` to see the conditions report when expected configuration is missing. [Official auto-configuration documentation](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html)

**Trap:** Auto-configuration is not simply component scanning every class in dependency jars.

### 4. What are starters and dependency management?

A starter groups dependencies for a capability, such as web development or persistence. Boot's dependency management supplies compatible versions for managed libraries.

**Example:** A project using Boot's Maven parent can usually declare a managed dependency without an explicit version. A project using only the BOM still needs appropriate Maven plugin configuration.

**Follow-up:** Overriding a managed version requires compatibility testing; a newer individual dependency is not automatically compatible with the whole stack.

### 5. What are IoC and dependency injection? Why constructor injection?

IoC means the container manages object creation and wiring. Dependency injection supplies dependencies instead of having a class locate or instantiate them.

```java
@Service
public class OrderService {
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }
}
```

Constructor injection makes required dependencies explicit, supports final fields, and enables simple unit tests. A Spring bean with one constructor does not need `@Autowired` on that constructor.

### 6. How do `@Component`, `@Service`, `@Repository`, and `@Bean` differ?

| Annotation      | Typical use                                                                                            |
| --------------- | ------------------------------------------------------------------------------------------------------ |
| `@Component`  | General container-managed application component                                                        |
| `@Service`    | Service/business layer stereotype                                                                      |
| `@Repository` | Persistence stereotype; eligible for persistence exception translation when infrastructure supports it |
| `@Bean`       | Explicit factory method, often for third-party classes                                                 |

**Example:** Annotate your business service with `@Service`; expose a third-party SDK client through a `@Bean` method.

### 7. What are bean scopes? Is a singleton bean thread-safe?

Common scopes include singleton, prototype, request, and session. A Spring singleton is one instance per bean definition per container, not one object across the entire JVM or cluster.

Singleton scope does **not** make mutable fields thread-safe.

```java
@Service
class UnsafeCounter {
    private int count;
    int next() { return ++count; } // Concurrent calls can lose updates.
}
```

Keep request-specific state in local variables. An atomic counter addresses local atomic increments, but does not provide a globally unique sequence across application replicas.

### 8. How do you resolve multiple beans of the same type?

Use a qualifier when the dependency has a specific semantic role. Use `@Primary` when there is an intentional default candidate.

```java
PaymentService(@Qualifier("cardGateway") PaymentGateway gateway) {
    this.gateway = gateway;
}
```

**Example:** A refund service may explicitly select a refund-capable gateway even when another gateway is the primary payment implementation.

### 9. What is the bean lifecycle?

At a high level: instantiate → inject dependencies → initialization processing/callbacks → usable bean, possibly wrapped in a proxy → destruction callbacks on shutdown.

`@PostConstruct` and `@PreDestroy` support initialization and cleanup. Bean post-processors participate in lifecycle processing and may create proxies.

**Trap:** Do not assume transactional proxy behavior applies inside initialization callbacks. The container also does not automatically run destruction callbacks for prototype instances it has handed out.

### 10. What causes circular dependencies? How should you fix them?

Example: `OrderService → PaymentService → OrderService`. Constructor cycles cannot be instantiated normally and often expose mixed responsibilities.

Extract shared behavior, introduce an orchestration service, or use events where asynchronous decoupling fits. `@Lazy` may defer resolution, but does not fix the design and is not a universal solution.

### 11. How do profiles and external configuration work?

Profiles activate environment-specific beans or configuration documents. External configuration lets the same artifact use different runtime values.

```yaml
payments:
  base-url: ${PAYMENTS_BASE_URL}
  timeout: 2s
```

**Example:** Use a stub payment adapter in a local profile and supply the production endpoint through deployment configuration. Avoid embedding secrets in committed profile files. Property-source precedence determines which duplicate value wins; inspect the actual environment when debugging overrides.

### 12. When would you use `@ConfigurationProperties` instead of `@Value`?

Use configuration properties for related, typed settings and validation. `@Value` is useful for a small isolated value or expression.

```java
@Validated
@ConfigurationProperties(prefix = "payments")
public record PaymentProperties(
        @NotNull URI baseUrl,
        @NotNull Duration timeout) {
}
```

Register through `@ConfigurationPropertiesScan` or `@EnableConfigurationProperties`. Bean Validation requires its supporting dependency. Add a positive-duration constraint or validation rule when zero/negative timeouts are invalid; `@NotNull` alone does not enforce that.

## Intermediate: web APIs and persistence

### 13. What happens when a Spring MVC request reaches a controller?

A typical path is servlet filters → `DispatcherServlet` → handler mapping → handler adapter → argument resolution/conversion/validation → controller → return-value handling and message conversion.

Interceptors can participate around handler execution. Exceptions may be handled through exception resolvers and controller advice.

**Example:** JSON becomes a request DTO through an HTTP message converter; `@Valid` triggers configured validation.

### 14. How do you validate an API request?

```java
public record CreateOrderRequest(
        @NotNull Long customerId,
        @NotEmpty List<@Valid OrderLineRequest> items) {}

public record OrderLineRequest(
        @NotNull Long productId,
        @Min(1) int quantity) {}

@PostMapping("/orders")
ResponseEntity<OrderResponse> create(
        @Valid @RequestBody CreateOrderRequest request) {
    OrderResponse result = service.create(request);
    return ResponseEntity
            .created(URI.create("/orders/" + result.id()))
            .body(result);
}
```

Validate shape at the API boundary and business rules in the service/domain layer. A syntactically valid product ID may still refer to an unavailable product.

### 15. How do you implement consistent exception handling?

```java
@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail notFound(OrderNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "Order was not found");
    }
}
```

Map known domain failures deliberately: missing resource → 404, conflicting update → 409, invalid input → 400 as appropriate. Log internal details with a correlation identifier while returning stable, safe error messages.

**Follow-up:** Validation failures need a consistent field-error representation, not just a generic 500 handler.

### 16. Why use DTOs instead of returning JPA entities?

DTOs define an API contract independently of persistence, avoid exposing internal fields, and make fetched data explicit.

**Example:** Return `OrderResponse(id, status, total)` instead of an entity containing lazy relationships and internal audit fields.

**Tradeoff:** Mapping adds code, but gives control over compatibility, serialization, and query shape. DTOs alone do not eliminate N+1 queries if mapping still traverses lazy associations.

### 17. What does `@Transactional` do?

In the usual proxy mode, Spring intercepts a call through a transactional proxy and asks a transaction manager to start or join a transaction. The interceptor commits or rolls back according to completion and rollback rules.

```java
@Transactional
public void transfer(long fromId, long toId, BigDecimal amount) {
    Account from = accounts.findById(fromId).orElseThrow();
    Account to = accounts.findById(toId).orElseThrow();
    from.debit(amount);
    to.credit(amount);
}
```

For managed JPA entities, dirty checking can persist changes without explicit `save()` calls. This simplified transfer also needs concurrency control and business validation.

### 18. Why can `@Transactional` fail on a call within the same class?

```java
public void placeOrder() {
    this.persistOrder(); // Bypasses the usual Spring proxy.
}

@Transactional
public void persistOrder() {
    // ...
}
```

Move transactional behavior to another injected bean or put the transaction on the externally invoked service method. Programmatic transactions are another option.

**Trap:** Private methods cannot be intercepted through the normal proxy mechanism. Exact non-public method support depends on proxy type and Spring version. [Official transaction annotation documentation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

### 19. When does a transaction roll back?

Under standard default rules, an escaping `RuntimeException` or `Error` triggers rollback; a checked exception does not automatically do so. Application-wide settings or explicit rollback rules can change this.

```java
@Transactional(rollbackFor = IOException.class)
public void importOrders() throws IOException {
    // Persist data; an escaping IOException also requests rollback.
}
```

Catching an exception and returning normally may prevent the interceptor from applying its rollback rule. A persistence operation may already have marked the transaction rollback-only. [Rollback and annotation behavior](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

### 20. Explain `REQUIRED`, `REQUIRES_NEW`, and `NESTED`.

| Propagation      | Behavior                                                              | Example                              |
| ---------------- | --------------------------------------------------------------------- | ------------------------------------ |
| `REQUIRED`     | Join an existing transaction or create one                            | Order and order lines                |
| `REQUIRES_NEW` | Suspend the outer scope and start an independent physical transaction | Independently committed audit record |
| `NESTED`       | Use a savepoint inside a physical transaction, when supported         | Roll back one subsection             |

`REQUIRES_NEW` can need an additional connection while the outer connection remains held. `NESTED` support depends on the transaction manager/resource; do not assume portable JPA nested transactions.

An inner `REQUIRED` scope marking rollback-only can make outer commit fail with `UnexpectedRollbackException`, even if the outer method catches the original exception. [Official propagation documentation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html)

### 21. What is transaction isolation?

Isolation controls visibility and interference between concurrent transactions. Discuss dirty reads, non-repeatable reads, phantoms, and database-specific snapshot behavior.

**Example:** Two requests both read stock as 1 and decrement it. Merely adding a transaction may still allow overselling. Use an atomic conditional update, an optimistic version, or a suitable lock.

**Trap:** Default isolation usually delegates to the database. Increasing isolation has performance and contention costs and does not replace constraints or a correctly designed write.

### 22. What are JPA entity states and dirty checking?

Entities can be transient, managed, detached, or removed. The persistence context tracks managed entities and synchronizes changes at flush.

**Example:** An entity loaded in a service transaction can be modified and flushed at commit. Changing a detached entity after the context closes is not automatically persisted.

`flush()` synchronizes SQL with the database; it is not the same as committing the transaction. A later failure can still roll it back.

### 23. What is the N+1 query problem?

One query loads N orders, and accessing a relationship triggers up to N extra queries.

```java
@EntityGraph(attributePaths = "customer")
@Query("select o from PurchaseOrder o where o.status = :status")
List<PurchaseOrder> findWithCustomerByStatus(
        @Param("status") OrderStatus status);
```

Options include entity graphs, fetch joins, projections, and batch fetching. Verify actual SQL/query counts.

**Trap:** Making everything eager can increase cost. Fetching a to-many collection with pagination can distort results or force in-memory pagination; consider paging IDs first and then fetching details.

### 24. What causes `LazyInitializationException`?

Code tries to initialize an unloaded association after the persistence context is unavailable.

**Example:** A controller serializes `order.items` after a service transaction has closed.

Load the required data deliberately and map to a DTO within the appropriate service boundary. Keeping a persistence context open through web rendering can hide query costs and does not mean the whole request shares one database transaction.

### 25. Optimistic versus pessimistic locking: when do you use each?

```java
@Entity
class Inventory {
    @Id
    private Long id;
    @Version
    private Long version;
    private int available;
}
```

Optimistic locking detects a stale update through a version check and suits relatively low contention. Pessimistic locking acquires database locks and may suit short, highly contended operations.

**Example:** Two writers load version 3; after one commits, the other receives an optimistic locking failure. Retry only if the business operation is safe to re-evaluate in a fresh transaction.

### 26. How should pagination be designed?

Offset pagination is convenient for page navigation. Keyset/cursor pagination is often better for deep sequential browsing over large datasets.

**Example:** With descending `(created_at, id)` order, the next-page predicate selects rows older than the cursor, using `id` as the tie-breaker.

Use deterministic sorting and a matching index. `Page` generally needs a total-count calculation; `Slice` can avoid that total. Cursor pagination still needs a clear consistency policy while data changes.

## Advanced: proxies, concurrency, security, and distributed systems

### 27. How does Spring AOP work? What are its limitations?

Spring AOP usually wraps a bean in a JDK interface proxy or a class-based proxy. Advice applies when calls pass through the proxy.

**Example:** Transaction, cache, and async interceptors can add behavior without putting that infrastructure into every method.

Self-invocation bypasses the proxy. Final methods cannot be overridden by class-based proxies. Proxy configuration and the exposed method/interface influence what is intercepted.

**Follow-up:** If several interceptors apply, ordering can change whether work happens inside or outside a transaction.

### 28. How does `@Async` work? Does it inherit a transaction?

With async support enabled, a proxied invocation is submitted to an executor. Imperative thread-bound transactions do not automatically move to the worker thread.

```java
@Service
class ReceiptSender {
    @Async("notificationExecutor")
    public CompletableFuture<Void> sendReceipt(long orderId) {
        // Send using an appropriately configured client.
        return CompletableFuture.completedFuture(null);
    }
}
```

Configure `@EnableAsync` and a named, bounded executor with rejection and shutdown policies. Invoke this bean from another bean. Observe future failures; void-returning methods need an async exception handler.

**Trap:** In-memory async work can disappear on process failure. Use durable messaging when delivery must survive restarts.

### 29. How do `@Cacheable`, `@CachePut`, and `@CacheEvict` differ?

| Annotation      | Behavior                                            |
| --------------- | --------------------------------------------------- |
| `@Cacheable`  | May return a cached value and skip method execution |
| `@CachePut`   | Executes the method and updates the cache           |
| `@CacheEvict` | Removes matching cache entries                      |

```java
@Cacheable(cacheNames = "products", key = "#id")
public ProductView findProduct(long id) { /* query and map */ }
```

Enable caching and configure a provider. Include tenant/security boundaries in keys where relevant; define TTL and invalidation semantics in the provider/design. Self-invocation can bypass caching advice.

**Follow-up:** Updating a database and cache is not automatically atomic. Consider after-commit invalidation, retryable invalidation events, and bounded staleness.

### 30. Spring MVC or WebFlux: how do you choose?

MVC commonly fits blocking stacks such as JPA/JDBC. WebFlux supports non-blocking request handling and reactive composition with backpressure.

**Example:** A service making many concurrent calls through reactive clients may benefit from WebFlux. A CRUD service built around blocking database calls may be simpler with MVC.

Returning `Mono` does not make JDBC non-blocking. Blocking an event-loop thread harms concurrency. MVC also supports asynchronous response processing, but response writes remain blocking. [Official MVC/WebFlux comparison](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html)

### 31. How would you secure a REST API?

Use a `SecurityFilterChain` to define authentication and request authorization. For OAuth2 resource servers, configure trusted issuers/keys and validate token claims; decoding a JWT alone does not authenticate it.

**Example:** Reading orders requires a read authority; updating an order also checks ownership or tenant access at the service boundary.

Distinguish 401 (authentication missing/invalid) from 403 (authenticated but forbidden). Configure method security when using `@PreAuthorize`. Avoid logging tokens or sensitive claims.

### 32. What is the difference between CORS and CSRF?

CORS governs whether browser JavaScript can access cross-origin responses. It is not authentication and does not stop direct HTTP clients.

CSRF exploits credentials a browser automatically attaches, such as session cookies. Whether protection is needed depends on credential transport and browser behavior, not just whether the server is called “stateless.”

**Example:** A cookie-authenticated API can require CSRF protection even when its responses are JSON. Limit allowed origins and credential handling deliberately.

### 33. How do you make an order-creation API idempotent?

Accept an idempotency key scoped to the client/tenant and operation. Persist a request fingerprint, processing state, and response reference under a database uniqueness constraint.

**Example:** A mobile app retries after a timeout. The same key and payload returns the original order result; the same key with different input is rejected according to the API contract.

Handle concurrent requests, in-progress operations, expiry, and failures. A check-then-insert in application memory is insufficient across threads or replicas. For local-only effects, commit the idempotency result with the business write where possible.

### 34. Why can't a local `@Transactional` method guarantee a database write and an HTTP payment succeed together?

A normal local database transaction does not enlist an external HTTP service. Payment may succeed while the local database later rolls back, or the client may time out after a successful charge.

**Example:** Persist a pending order, initiate payment with a provider idempotency key, then reconcile the outcome. Use explicit states and compensating actions where required.

Avoid holding database locks while waiting for long remote calls. Define recovery for an unknown payment outcome instead of immediately charging again.

### 35. Explain the transactional outbox pattern.

Write the business state and an outbox row in the same database transaction. A relay publishes committed outbox records and records progress.

```java
@Transactional
public UUID place(CreateOrder command) {
    PurchaseOrder order = orders.save(PurchaseOrder.from(command));
    outbox.save(OutboxEvent.orderCreated(order.getId()));
    return order.getId();
}
```

This assumes both writes use the same transactional database resource. The relay can publish duplicates if it crashes after publishing but before recording success. Consumers need idempotency; ordering, cleanup, and retry policies need explicit design.

**Trap:** `@TransactionalEventListener(AFTER_COMMIT)` alone is not a durable outbox: a process crash can lose the in-memory event.

### 36. How should retries, circuit breakers, timeouts, and bulkheads work together?

- **Timeout:** Bound how long a call can consume resources.
- **Retry:** Repeat selected transient failures when the operation is safe.
- **Circuit breaker:** Temporarily reject calls when a dependency is failing.
- **Bulkhead:** Limit how much capacity a dependency can consume.

**Example:** Retry an idempotent catalog lookup with capped exponential backoff and jitter within an overall deadline. Do not retry invalid input or an uncertain payment blindly.

Avoid retries at every layer: three attempts at three nested layers can create 27 downstream attempts. Choose decorator ordering deliberately and observe attempt counts separately from user requests.

### 37. How do you handle duplicate messages and ordering?

Assume redelivery is possible unless a narrower guarantee is demonstrated end to end. Use a stable event ID and make duplicate detection atomic with consumer-side database effects.

**Example:** Insert `(consumer_name, event_id)` into a uniquely constrained table and update the local projection in one transaction. A duplicate insert means the local effect was already applied.

This does not atomically cover an unrelated external HTTP effect. Use that provider's idempotency capability or a recoverable workflow. Ordering usually needs an aggregate key and a strategy for stale or out-of-order events.

### 38. How do scheduled jobs behave across multiple application replicas?

A scheduled method can run independently in each replica. `@Scheduled` alone does not provide cluster-wide single execution.

**Example:** A nightly billing job in four pods may run four times. Use a scheduler with coordination, a distributed lease, or a database claim mechanism, and make processing idempotent.

**Follow-up:** A lease can expire during long work. Consider renewal, fencing/version checks, crash recovery, and an overlap policy.

## Advanced: testing, operations, and troubleshooting

### 39. Unit tests, slice tests, and full integration tests: when do you use each?

| Type                | Purpose                                                           | Example                                  |
| ------------------- | ----------------------------------------------------------------- | ---------------------------------------- |
| Plain unit test     | Business logic without a Spring context                           | Price calculation with a fake repository |
| Web slice           | Request mapping, validation, serialization, web/security behavior | Invalid order request returns 400        |
| JPA slice           | Mappings and repository queries                                   | Optimistic locking or unique constraint  |
| `@SpringBootTest` | Application wiring and integration                                | Order API through database persistence   |

Use Testcontainers or equivalent real infrastructure when database/broker semantics matter. Test slices load selected infrastructure; collaborators may need importing or mocking. Imports and test modules vary by Boot version. [Official testing documentation](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)

### 40. What transaction-related bugs can tests hide?

A transactional test may keep the persistence context open, postpone constraint failures until flush, and roll back instead of exercising commit behavior.

**Example:** A lazy association works in a test transaction but fails in an actual request after the service returns.

Flush and clear deliberately for persistence assertions, and include tests with real commit boundaries where necessary. A test using a real HTTP server executes requests on different threads; its server-side writes do not automatically roll back with the test thread's transaction.

### 41. What does Actuator provide? How should it be exposed?

Actuator provides health and operational endpoints such as metrics, conditions, mappings, and loggers. Endpoint access and remote exposure are separate concerns.

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
```

The Prometheus endpoint also requires the relevant registry dependency. Restrict management access through security and network controls; avoid exposing configuration or mutation endpoints indiscriminately. [Official endpoint documentation](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html)

### 42. What are liveness and readiness?

Liveness asks whether the application is in a state that warrants restarting. Readiness asks whether it should receive traffic.

**Example:** A shared database outage generally should not make every pod fail liveness and restart repeatedly. Whether it should affect readiness depends on what useful requests the service can still handle and the routing design.

Configure probes intentionally, allow enough startup time, and test failure recovery. A successful TCP connection alone does not prove that the application can serve its workload.

### 43. What would you monitor in production?

Start with request rate, error rate, and duration, including tail latency. Add CPU, heap/GC, thread/executor saturation, connection-pool usage, database timing, downstream latency, and queue lag.

**Example:** High p99 latency with low CPU and a saturated database pool suggests waiting or long transactions rather than CPU-bound work.

Use structured logs, metrics, and distributed traces together. Avoid unbounded metric labels such as order IDs or raw URLs containing IDs.

### 44. How do you investigate a slow endpoint?

1. Establish the affected route, time window, traffic change, and latency percentiles.
2. Use traces or timing to locate time spent: application, database, downstream calls, or queueing.
3. Inspect SQL count/plans, locks, pool waits, thread dumps, and GC as indicated.
4. Change the measured bottleneck and compare equivalent load.

**Example:** An endpoint issuing 201 queries for 200 orders needs a fetch/query fix before adding pods.

**Follow-up:** Include timeouts, payload size, pagination, and whether the slowdown affects all requests or just specific data.

### 45. What causes connection-pool exhaustion?

Long transactions, slow SQL, leaked connections, lock waits, or more concurrent work than the database can handle can exhaust a pool.

**Example:** Each request holds a database connection while waiting five seconds for an external payment response. Under load, the pool fills with waiting requests.

Inspect active/idle/pending connections, acquisition times, transaction duration, and database sessions. Shorten resource holding time and bound concurrency. Increasing pool size across every replica can overload the database further.

### 46. How do you investigate high CPU or memory growth?

For CPU, collect profiles/thread samples and inspect hot methods, loops, serialization, regex behavior, and GC activity. For memory, examine live-set trends, allocation rates, heap dominators, caches, queues, and retained request objects.

**Example:** An unbounded cache grows with every unique search query. Increasing heap delays failure but does not bound retention.

Distinguish high allocation from retained-object leaks. Capture production diagnostics with access controls because dumps can contain sensitive data.

### 47. How do you investigate an application startup failure?

Find the first meaningful root cause in the exception chain, then check configuration binding, missing or ambiguous beans, scan boundaries, database migrations, and external connections.

**Example:** A missing `PaymentGateway` bean may result from an inactive profile or failed condition rather than a missing annotation.

Use Boot's failure analysis and conditions report. Avoid adding arbitrary annotations or disabling auto-configuration until the failed condition is understood.

### 48. How do you deploy database changes without breaking older instances?

Use expand-and-contract migrations: add compatible schema, deploy code that tolerates both forms, backfill safely, switch usage, then remove the old form after old readers/writers are gone.

**Example:** Add `display_name` as nullable, deploy compatible reads/writes, backfill, enforce constraints when safe, and remove the legacy column in a later release.

Use versioned migrations with tools such as Flyway or Liquibase. Evaluate database-specific locking and index-creation behavior; a logically compatible migration can still block traffic.

### 49. Do virtual threads eliminate the need for reactive programming or pool tuning?

No. Virtual threads can reduce the cost of many blocking tasks, but database connections, downstream quotas, CPU, and memory remain bounded.

**Example:** Ten thousand concurrent virtual-thread requests still cannot execute ten thousand queries through a 30-connection database pool.

Choose a model based on the full stack, runtime version, and measured workload. Preserve concurrency limits and deadlines. Check runtime-specific blocking/pinning behavior rather than assuming all JDK versions behave alike.

### 50. Design an order service that remains correct under retries and failures.

A strong answer includes:

1. API validation, authentication, tenant authorization, and an idempotency key.
2. A local transaction for order state, inventory changes where co-located, and outbox data.
3. Explicit states such as `PENDING_PAYMENT`, `CONFIRMED`, and `CANCELLED`.
4. Payment calls with provider idempotency and recovery for unknown outcomes.
5. Idempotent event consumers and retry/dead-letter handling.
6. Versioning or atomic predicates for inventory/state transitions.
7. Metrics, traces, reconciliation, and operator recovery paths.

**Tradeoffs:** Discuss synchronous latency versus asynchronous completion; local versus distributed inventory; and whether compensation can actually restore the business state. A refund is a new business operation, not a database rollback.

## Common interview mistakes

- Saying singleton beans are automatically thread-safe.
- Saying every exception rolls back a transaction.
- Assuming self-invocation applies proxy advice.
- Treating `readOnly = true` as a universal database write prohibition.
- Assuming a transaction makes a remote HTTP call atomic with a database write.
- Calling eager loading a universal N+1 fix.
- Assuming retries or a message broker automatically provide exactly-once business effects.
- Assuming `@Async` is durable or inherits the caller's transaction.
- Increasing threads, database connections, or replicas before identifying the bottleneck.
- Describing annotations without discussing concurrency, failures, and verification.
