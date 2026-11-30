# 3. Reliability and production operation

[Collection](README.md) · Previous: [Data](02-DATA-AND-DISTRIBUTED-SYSTEMS.md) · Next: [Worked designs](04-REAL-WORLD-DESIGNS.md)

## 18. Timeouts, deadlines, and retries

A timeout limits waiting for an operation. A deadline limits the whole request's lifetime. Configure connection and request timeouts, propagate the remaining budget, and stop unnecessary work when cancellation is supported.

A timeout means the caller does not know the outcome. The server may have committed the change before its response was lost. Retrying a payment without an idempotency protocol can charge twice.

```mermaid
sequenceDiagram
    participant C as Checkout
    participant P as Payment provider
    C->>P: Charge with stable operation key
    P->>P: Commit charge
    P--xC: Response lost
    C->>P: Retry with same operation key
    P-->>C: Original result
```

Retry transient failures within a bounded deadline. Do not retry malformed requests or permanent authorization failures unchanged. Use exponential backoff with jitter so clients do not repeatedly synchronize:

```text
Full-jitter delay before retry n:
uniform random value from 0 to min(cap, base × 2^n)
```

Use a retry budget and one deliberate retry layer where possible. If five layers each make up to three attempts, one original operation can produce `3^5 = 243` attempts at the bottom layer. Respect overload feedback and retry hints where applicable.

Amazon discusses the timeout/side-effect ambiguity and coordinated retry problem in [Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/).

## 19. Durable idempotency

An operation is idempotent when repeating it has the same intended effect as applying it once. HTTP method semantics do not automatically make a business implementation safe. A retried `POST /orders` can be made safe through a durable operation key.

Store a record like:

```text
(customer_id, operation, idempotency_key) UNIQUE
request_hash
state: IN_PROGRESS | SUCCEEDED | FAILED
result_reference
created_at, expires_at
```

Atomically claim the key, compare the request hash, and reuse the recorded result for completed attempts. Reject reuse with a different payload. Concurrent requests must not both pass a separate “does the key exist?” check; enforce uniqueness in storage.

When order data and the key share a database, commit them together. External calls need their own stable provider key and reconciliation. A process can die while `IN_PROGRESS`; define who can resume work, how leases are fenced if used, and how the actual provider result is recovered.

**Use case:** mobile checkout retries after poor connectivity. Preserve the same key across retries of the same purchase intent. A new intentional purchase needs a new key. Retention must cover the supported retry window; expiring keys too early can allow old attempts to repeat.

## 20. Circuit breakers, bulkheads, and backpressure

These patterns address different failure modes:

| Mechanism | What it controls | Example |
| --- | --- | --- |
| Circuit breaker | Calls to a dependency that appears unhealthy | Stop repeated calls to a failing recommendation service |
| Bulkhead | Resources one workload or dependency may occupy | Separate payment and image-processing concurrency pools |
| Backpressure | Rate at which producers submit work | Slow ingestion when consumers are behind |
| Load shedding | Work rejected to protect useful capacity | Reject excess requests before expensive database work |

```mermaid
stateDiagram-v2
    [*] --> Closed
    Closed --> Open: Failure threshold reached
    Open --> HalfOpen: Cooldown elapsed
    HalfOpen --> Closed: Probe success policy met
    HalfOpen --> Open: Probe failure
```

A breaker is not a replacement for timeouts. A small number of slow calls can exhaust a worker pool before a failure threshold is reached. Bound concurrency and queues explicitly.

**Fallbacks must preserve meaning:** show unavailable recommendations, but do not turn an unknown payment status into “payment failed, please pay again.” Expose pending state and reconcile it.

## 21. Rate limiting

Rate limiting constrains work per client, tenant, user, or operation. Authentication quotas protect paid usage; abuse controls may require IP and behavior signals too. An IP-only limit can penalize many users behind one shared network.

**Token bucket:** tokens refill at rate `r` up to capacity `B`; each accepted request consumes tokens. With `r = 10/s` and `B = 50`, a full bucket permits a burst of 50 followed by a sustained 10/s. Define whether expensive requests consume more tokens.

```mermaid
flowchart LR
    R[Request] --> L{Token available?}
    L -->|Yes: consume token| A[Admit request]
    L -->|No| X[Reject with retry guidance]
```

A fixed-window counter is simple but can admit a double burst across a boundary. Sliding windows smooth boundaries at more accounting cost. A distributed limiter needs atomic updates and a defined behavior if its state store fails. Per-instance counters multiply a nominal global quota across replicas unless coordinated.

**Use case:** protect an OTP endpoint by account and abuse signals. Checkout admission control may also need a global concurrency cap because a per-user quota does not stop aggregate overload.

## 22. Transactional outbox and change propagation

Writing an order and separately publishing an event creates a dual-write problem. A crash between operations can leave an order with no event, or an event for a rolled-back order.

```mermaid
flowchart LR
    A[Order application] --> T[One database transaction]
    T --> O[(Order rows)]
    T --> X[(Outbox rows)]
    X --> R[Outbox relay or CDC]
    R --> B[Broker]
    B --> C[Consumer with deduplication]
```

Commit business data and an outbox record in the same local transaction. A relay publishes committed records and records progress. If it crashes after publishing but before recording progress, it may publish again; consumers must handle duplicates.

An event should carry an event ID, aggregate ID, schema version, and enough information for its contract. Avoid treating wall-clock timestamps as a reliable total ordering mechanism; use aggregate versions or explicit sequence numbers when needed.

**Use cases:** order-created notifications, search indexing, and analytics. Monitor the oldest unpublished record and delivery failures. A growing outbox means downstream data is becoming stale even when order requests still succeed.

## 23. Sagas and business compensation

When work spans independent transactional services, one local transaction cannot atomically commit all effects. A saga coordinates a sequence of local commits with compensating actions when later steps fail.

```mermaid
flowchart TD
    O[Create pending order] --> I{Reserve inventory}
    I -->|Success| P{Authorize payment}
    I -->|Unavailable| C[Cancel order]
    P -->|Success| F[Confirm order]
    P -->|Definite decline| R[Release reservation]
    R --> C
    P -->|Unknown outcome| Q[Keep pending and reconcile]
```

**Orchestration** puts workflow state and decisions in a coordinator. **Choreography** lets services react to events. Orchestration can make progress and compensation visible; choreography reduces a central coordinator but can make event chains difficult to understand.

Compensation is a business action, not a time reversal. A refund can incur fees, and an email cannot be unsent. Compensation itself can fail and needs retries, idempotency, visibility, and manual resolution paths.

**Use case:** checkout reserves stock, authorizes payment, and confirms an order. Reservation expiry must be coordinated with confirmation so an expired reservation cannot silently turn into an oversold order.

## 24. SLOs, metrics, logs, and traces

A service-level indicator (SLI) is a measurement; a service-level objective (SLO) is its target. Define the event population and observation window.

**Example:** 99.9% of eligible checkout submissions return a valid accepted or completed response within the agreed window. Separately track successful payment completion and time spent pending. Otherwise, returning fast errors could falsely look healthy.

A 99.9% time-based availability target over 30 days permits 43.2 minutes of unavailability. A request-based error budget is computed from eligible requests instead, so the two budgets are not interchangeable.

```mermaid
flowchart LR
    A[Application and infrastructure] --> M[Metrics: rates, errors, latency, saturation]
    A --> L[Logs: structured events]
    A --> T[Traces: request path across dependencies]
    M --> S[SLO and burn-rate alerts]
    L --> D[Diagnosis]
    T --> D
```

Monitor user outcomes and saturation: p95/p99 latency, error ratios, queue age, database pool waits, replication lag, and pending payment age. Carry correlation IDs across requests and events, avoiding secrets and personal data in telemetry.

**Example diagnosis:** API CPU is low, p99 is high, and connection-pool wait is rising. Adding application instances may increase database pressure. A trace can show whether time is spent waiting for connections or executing queries.

Alert on sustained user impact and rapid budget consumption. Every alert should lead to an actionable investigation or mitigation.

## 25. Security, tenancy, and privacy

Authentication establishes identity. Authorization decides whether that identity may perform this action on this object. A valid login does not authorize access to every order.

Scope reads and writes to the authenticated tenant and enforce object-level permissions. Derive tenant context from verified identity rather than trusting an arbitrary request header. Include tenant identity in cache keys, deduplication keys, and storage access rules where applicable.

Encrypt traffic, manage encryption keys deliberately, keep secrets outside source code, and grant services only the permissions they need. Validate input, parameterize SQL, constrain request sizes, and avoid exposing internal errors.

For uploads, authenticate ownership, restrict size and type, quarantine until validation/scanning completes, and authorize downloads. Signed URLs need expiration and scope; leaking one can grant access until it expires or is revoked through the system's supported mechanism.

**Use case:** a multi-tenant support portal must enforce ownership on `GET /tickets/{id}` even if identifiers are random. Audit privileged changes, define retention and deletion, and account for copies in indexes, logs, backups, and exports.

## 26. High availability, recovery, and safe change

**RPO** is the tolerated amount of lost data, often expressed as time. **RTO** is the target time to restore service. Both require tested procedures.

```mermaid
flowchart LR
    P[Primary region] -->|Live replication| S[Standby region]
    P -->|Versioned backups and logs| B[(Separate backup storage)]
    B -->|Restore drill| V[Isolated recovery environment]
```

Live replicas improve recovery from node loss but can replicate accidental deletions. Keep protected backups, test restoration, and check that recovered data is usable. A backup job reporting success is weaker evidence than a successful restore drill.

**Active-passive regions** simplify write ownership but require failover and failback procedures. **Active-active** can reduce regional latency but adds conflict resolution and routing complexity. Merely deploying in two regions does not establish a safe failover protocol.

Safe deployments use progressive traffic, health signals, and a rollback plan. Database changes need compatibility across old and new application versions: add a new field, deploy compatible readers/writers, backfill, switch usage, and remove the old field later. Destructive schema changes can make application rollback ineffective.

**Cost:** count compute, storage replicas, indexes, backups, cross-zone or cross-region transfers, CDN egress, and operational work. Set budget alerts and retention policies. Overbuilding is an architectural cost too.
