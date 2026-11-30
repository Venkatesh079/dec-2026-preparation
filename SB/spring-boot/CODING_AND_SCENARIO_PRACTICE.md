# Spring Boot coding and scenario practice

These exercises complement the [50 interview questions](SPRING_BOOT_INTERVIEW_QUESTIONS.md). They are implementation prompts and solution outlines, not an already implemented application.

## 1. Build an order API with validation and consistent errors

**Task:** Implement `POST /orders` and `GET /orders/{id}` using a controller, service, repository, request DTOs, and response DTOs.

**Acceptance criteria:**

- Reject an empty item list, missing product ID, and quantity below 1.
- Return 201 with a resource location after creation, 404 for a missing order, and consistent problem responses.
- Calculate prices from trusted server-side product data, using `BigDecimal` with an explicit currency/rounding policy.
- Define whether duplicate product lines are merged or rejected.
- Keep persistence entities out of the API response.

**Solution approach:** Boundary validation → business validation → service transaction → repository operations → DTO mapping. Test invalid JSON/input, unknown products, missing orders, and successful persistence.

**Interview follow-up:** A client sends a price lower than the catalog price. Which value is authoritative, and how do you support an intentional quoted price?

## 2. Prevent overselling under concurrency

**Task:** Two requests simultaneously try to reserve the final unit of a product.

**Possible implementation:**

```java
@Modifying
@Query("""
    update Inventory i
       set i.available = i.available - :quantity
     where i.id = :id
       and i.available >= :quantity
    """)
int reserve(@Param("id") long id,
            @Param("quantity") int quantity);
```

Invoke inside a service transaction; require a strictly positive quantity and interpret an affected-row count of 1 as a successful reservation. A count of 0 means missing inventory or insufficient stock; distinguish them only if the contract needs it.

**Acceptance criteria:**

- Stock never becomes negative.
- Exactly one of two concurrent one-unit reservations succeeds when stock starts at 1.
- A later failure in the local order transaction rolls back the reservation.
- Verify against the intended database with separate transactions and coordinated concurrent callers.

**Important details:** Bulk JPQL updates bypass managed entity state. Avoid reusing stale loaded inventory instances; clear or refresh appropriately. If inventory also uses `@Version`, define how the bulk update participates in versioning so it does not undermine other writers.

**Alternative discussion:** Compare an atomic predicate, optimistic locking with a fresh-transaction retry, and pessimistic locking under high contention.

## 3. Diagnose broken transaction boundaries

**Given:**

```java
@Service
class ImportService {
    public void runImport() {
        saveBatch();
    }

    @Transactional
    public void saveBatch() {
        // Insert rows, then throw a RuntimeException.
    }
}
```

**Question:** A caller invokes `runImport()` through the Spring bean. Why might the inserts not share the expected batch transaction?

**Expected diagnosis:** The internal invocation bypasses transactional advice in normal proxy mode. Repository methods may still create their own transactions, so “there is no transaction anywhere” is too broad.

**Fix:** Put `@Transactional` on the externally invoked `runImport()` method, or extract `saveBatch()` into another injected bean.

**Acceptance criteria:** Trigger failure after at least one insert and confirm zero committed batch rows using an independent transaction. Do not wrap the whole test in a transaction that hides the service behavior.

**Follow-up:** What changes if the exception is checked, swallowed, or an inner participating transaction marks rollback-only?

## 4. Implement durable API idempotency

**Task:** Repeated `POST /orders` requests with the same idempotency key must not create multiple orders.

**Suggested model:**

```text
idempotency_record
  tenant_id
  operation
  idempotency_key
  request_hash
  status
  order_id
  response_status
  response_body
  created_at

UNIQUE (tenant_id, operation, idempotency_key)
```

**Solution approach:** Use database uniqueness to elect the owner of a new key. For an already completed key with the same canonical request hash, replay the documented result. Reject a conflicting payload. Define in-progress behavior and retention.

For purely local work, keep the order write and successful idempotency result atomic. If uniqueness is detected via a failed insert, do not blindly continue querying in the same transaction: the transaction may already be rollback-only. Use a database-supported conflict strategy or recover in a fresh transaction.

**Acceptance criteria:**

- Concurrent identical requests produce one order.
- Same key with different business input is rejected.
- A timeout after commit can be retried safely.
- Tenant A cannot obtain tenant B's stored response by guessing a key.
- Failure before commit leaves a documented recoverable state.

**Follow-up:** How does expiry interact with a client's delayed retry? How do you canonicalize equivalent JSON without hashing irrelevant formatting differences?

## 5. Implement a transactional outbox

**Task:** Publish `OrderCreated` without losing the event between database commit and broker publication.

**Solution approach:** Persist the order and outbox row in one database transaction. A relay claims pending rows, publishes with a stable event ID, and records completion. A crash can produce duplicate delivery, so the consumer must deduplicate effects.

**Acceptance criteria:**

- Rolling back the order also removes its outbox insert.
- A broker outage leaves durable work to retry.
- A relay crash after publish does not create duplicate consumer business effects.
- Multiple relays do not process the same claimed work concurrently under normal operation.
- Include attempts, next-attempt time, claim/lease information where needed, poison-event handling, and cleanup.

**Follow-up:** Explain the residual crash window, ordering per order ID, polling versus change-data capture, and why “published once in a test” does not prove exactly-once delivery.

## 6. Fix an N+1 query regression

**Task:** An endpoint listing 100 orders executes 101 or more SQL statements while mapping customer information.

**Solution approach:** Capture SQL/query counts and inspect the access pattern. Use a customer fetch join, entity graph, or DTO projection appropriate to the response. Re-measure with realistic data.

**Acceptance criteria:**

- Query count stays bounded as page size grows for the selected response shape.
- Pagination returns the requested distinct orders with deterministic sorting.
- The response does not accidentally load all order items.
- Verify execution plans and indexes if latency remains high.

**Follow-up:** If the response also needs a to-many item collection, how do you preserve correct database pagination? Explain a two-step ID-page/detail-fetch approach and its consistency tradeoff.

## 7. Investigate a production latency incident

**Scenario:** p99 latency rises from 300 ms to 8 seconds. CPU is 25%. Database connection acquisition waits increase. A payment provider has slowed down.

**Expected investigation:** Correlate traces, connection-pool metrics, transaction duration, SQL timings, and downstream timings. Determine whether payment calls hold a connection or locks while waiting. Check database capacity before changing pool size.

**Possible remediation:** Shorten transaction boundaries, apply downstream deadlines, bound concurrency, and use a durable state machine when payment cannot complete synchronously. Preserve recovery for a payment that succeeds after a client timeout.

**Acceptance criteria:**

- Reproduce with controlled downstream delay under representative load.
- Compare p50/p95/p99, errors, pool waits, and downstream attempt rate.
- Confirm stock/order/payment correctness during timeouts and retries.
- Define rollback criteria and monitor after rollout.

**Interview follow-up:** Why might doubling the connection pool make the incident worse? Why is low CPU consistent with severe latency?

## 8. Design secure multi-tenant access

**Task:** Implement `GET /orders/{id}` so an authenticated user cannot retrieve another tenant's order.

**Solution approach:** Derive tenant context from a trusted authenticated source and enforce tenant filtering in the service/repository path. Do not trust a tenant ID supplied only by a query parameter. Add role/permission checks as required.

**Acceptance criteria:**

- Tenant A cannot access tenant B's data using a guessed order ID.
- Cache keys and idempotency records include tenant boundaries.
- Background jobs carry validated tenant context explicitly.
- Test missing authentication, insufficient permission, and cross-tenant requests.
- Define a consistent 403/404 policy that avoids unintended resource disclosure.

**Follow-up:** How do administrative cross-tenant workflows work without weakening ordinary access checks? What changes when tasks run asynchronously?

## 60-minute mock interview

| Time | Topic | What a strong answer demonstrates |
| --- | --- | --- |
| 0–10 min | Boot, DI, auto-configuration, bean scopes | Precise fundamentals and one practical example |
| 10–25 min | Transactions, rollback, propagation, locking | Proxy and concurrency reasoning |
| 25–40 min | Implement validation or inventory reservation | Clear code, edge cases, meaningful verification |
| 40–55 min | Order/payment system with retries and events | Failure recovery, idempotency, consistency tradeoffs |
| 55–60 min | Production incident discussion | Evidence-based diagnosis and measurable outcomes |

## Self-assessment rubric

Score each answer from 0 to 3:

- **0:** Cannot explain the mechanism.
- **1:** Gives a definition but cannot apply it.
- **2:** Explains the mechanism and a correct practical example.
- **3:** Also explains a failure mode, a tradeoff, and how to verify the behavior.

Prioritize improving transaction boundaries, concurrency correctness, query behavior, security, and failure recovery. Connect these topics to your actual project experience without inventing performance numbers or incidents.
