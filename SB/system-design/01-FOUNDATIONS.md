# 1. Foundations and request flow

[Collection](README.md) · Next: [Data and distributed systems](02-DATA-AND-DISTRIBUTED-SYSTEMS.md)

## 1. Begin with requirements

A design cannot be evaluated without knowing what success means. “Design an online shop” leaves critical questions unanswered: is inventory limited, can customers buy across regions, and must the displayed price be current?

**Functional requirements** describe behavior: browse products, create an order, reserve inventory, pay, and view order history. **Nonfunctional requirements** describe measurable constraints: peak requests per second, response latency, data durability, availability, security, retention, and cost.

Separate hard correctness requirements from preferences. An old recommendation may be acceptable; selling the same reserved seat twice may not be. These paths can use different consistency and availability choices within the same product.

**Example requirements for a sale:**

| Requirement | Design consequence |
| --- | --- |
| Product pages tolerate 30 seconds of staleness | Shared cache can reduce database reads |
| Never reserve more units than exist | Atomic inventory updates or equivalent serialization |
| Checkout accepts 500 requests/second at peak | Size the write path and payment integration separately |
| A request retry must not create a second purchase | Durable idempotency records |
| Order history p99 below 300 ms under the agreed load | Index by customer and bound page size |

Do not turn a desired latency into a guarantee without specifying geography, load, measurement point, and which requests count.

## 2. Capacity estimation

Back-of-the-envelope calculations identify which parts deserve attention. They are hypotheses to validate with measurements.

Suppose a product has 1 million daily active users, with 20 reads and 2 writes per user per day:

```text
Average reads  = 1,000,000 × 20 / 86,400 ≈ 231 requests/s
Average writes = 1,000,000 ×  2 / 86,400 ≈  23 requests/s
Assumed 10× peak: approximately 2,310 reads/s and 230 writes/s
```

If each new write stores 1 KB, daily logical growth is about 2 GB using decimal units. At three copies, this becomes roughly 6 GB/day before indexes, logs, backups, compaction overhead, and free space. Retention matters: unbounded event history eventually dominates the initial dataset.

At 2,310 responses/s and 20 KB per response, payload egress is approximately 46.2 MB/s, or 370 Mb/s. Add protocol overhead and account for compression. Media workloads require a separate bandwidth model.

**Little's Law:** for a stable system, average in-flight work equals average arrival rate multiplied by average time in the system. At 2,000 requests/s and 0.1 seconds average response time, about 200 requests are in flight on average. This does not directly mean 200 threads or database connections; asynchronous work and time outside the database change resource requirements. Do not substitute p99 latency for the average in this formula.

**Use case:** deciding whether the likely bottleneck is application CPU, database writes, connection count, storage growth, or network bandwidth.

## 3. Latency, throughput, and percentiles

**Latency** is time per operation. **Throughput** is completed work per unit time. Adding workers may improve throughput until a shared dependency saturates; beyond that, queueing can make latency much worse.

```mermaid
flowchart LR
    I[Incoming requests] --> Q[Waiting queue]
    Q --> W[Finite workers]
    W --> D[(Shared database)]
    D --> R[Responses]
```

p50 is the median. p99 means 99% of measured requests complete at or below that latency. A service with fast p50 and poor p99 may still feel unreliable, especially when a page makes many calls.

If a page waits for 20 independent calls, and each has a 99% chance of meeting a deadline, the probability that all meet it is `0.99^20 ≈ 81.8%`. Independence is a simplifying assumption; shared failures can correlate latency.

A serial path adds its step times. A parallel fan-out usually waits for its slowest required response. You cannot generally add individual services' p99 values and call the result the end-to-end p99; measure the whole path.

**Example budget:** for a 300 ms request target, allocate working budgets for edge/network, application work, data access, and margin. When a dependency slows down, enforce the remaining deadline rather than letting every hop consume a fresh 300 ms.

## 4. Vertical and horizontal scaling

**Vertical scaling** increases the CPU, RAM, or I/O capacity of one machine. It is often the simplest first step, but has hardware limits and may require disruptive changes.

**Horizontal scaling** adds machines. It distributes work and can tolerate individual instance failures, but requires routing, shared-state handling, coordination, and greater operational effort.

```mermaid
flowchart TB
    U[Clients] --> LB[Load balancer]
    LB --> A[Application A]
    LB --> B[Application B]
    LB --> C[Application C]
    A --> DB[(Shared database)]
    B --> DB
    C --> DB
```

Application replicas do not automatically scale the shared database. Adding 20 replicas with 50 connections each can overwhelm a database that was healthy with 100 connections.

**Stateless application instances** do not require a particular server to remember a user's session between requests. Store durable state in a database and, if needed, session state in a shared store. Signed tokens can carry some claims, but revocation and permission changes need explicit handling.

**Use case:** an order API behind a load balancer can replace unhealthy instances without losing orders. Keeping carts only in process memory makes restarts lose carts and sticky routing a fragile dependency.

## 5. DNS, connection setup, and TLS

```mermaid
sequenceDiagram
    participant C as Client
    participant DNS as DNS resolver
    participant E as Edge or load balancer
    participant A as Application
    C->>DNS: Resolve service hostname
    DNS-->>C: Address, cached for a TTL
    C->>E: Establish transport and TLS
    C->>E: HTTPS request over connection
    E->>A: Forward according to routing policy
    A-->>E: Response
    E-->>C: Response
```

DNS maps names to records; it does not forward HTTP requests. Caching means DNS-based failover is not instantaneous. The connection diagram is logical: HTTP/1.1 and HTTP/2 commonly use TCP, while HTTP/3 uses QUIC. Connection reuse avoids repeated setup costs.

TLS encrypts traffic and authenticates the server to the client when certificates are properly validated. If TLS terminates at the edge, decide whether and how the edge-to-application connection is protected.

**Use case:** geographic DNS can steer users toward a region, while regional load balancers distribute requests to healthy application instances. These are different routing layers.

## 6. Load balancers, reverse proxies, and API gateways

| Component | Primary responsibility | Example |
| --- | --- | --- |
| Load balancer | Distribute connections or requests across backends | Send API requests to healthy replicas |
| Reverse proxy | Accept requests on behalf of servers | TLS termination and path routing |
| API gateway | Apply API-facing policies | Authentication checks, quotas, request routing |

One product can perform several of these roles. Layer 4 routing uses transport information; Layer 7 routing can inspect application details such as host or path when traffic is available in readable form.

Round-robin is simple. Least-connections can help when connection lengths vary. Neither guarantees equal CPU usage. Health checks should reflect whether an instance can serve useful traffic. Distinguish readiness from liveness so a dependency outage does not trigger continuous process restarts.

**Failure scenario:** a load balancer exists, but every backend is in one failed availability zone. Instance redundancy alone did not provide zone redundancy.

## 7. APIs and communication choices

REST over HTTP is a common fit for public resource APIs. RPC can suit typed internal operations. GraphQL can let clients select fields, but query complexity and authorization still need limits. None inherently fixes poor data access patterns.

```http
POST /orders
Idempotency-Key: checkout-customer42-attempt7
Content-Type: application/json

{"items":[{"productId":"p123","quantity":2}]}
```

The server derives prices and customer identity from trusted sources. Do not trust a client-supplied total or owner ID. Define validation errors, authorization, pagination, versioning, deadlines, and retry semantics alongside the happy path.

**Cursor pagination:** `GET /orders?after=<opaque-cursor>&limit=50` can avoid deep offset scans. Use a stable ordering such as `(created_at, id)` and an appropriate index. A cursor does not automatically provide a snapshot across pages; state whether concurrent changes can affect results.

**Synchronous communication** gives the caller an immediate result but couples latency and availability. **Asynchronous communication** buffers work and separates execution, but introduces pending states and eventual outcomes. A `202 Accepted` response means accepted for processing, not completed successfully.

## 8. Monoliths, services, and boundaries

```mermaid
flowchart LR
    subgraph M[Modular monolith: one deployment]
        O[Order module] --> I[Inventory module]
        O --> P[Payment integration module]
    end
    M --> DB[(Database)]
```

A modular monolith keeps domain boundaries while allowing local calls and local transactions. It is often suitable for a small team or an evolving product. Separate services enable independent deployment and scaling, but introduce network failures and cross-service data consistency problems.

Split around business ownership and independent needs, not one service per table. An inventory service should own inventory invariants and writes. Allowing every service to update its tables destroys that ownership.

**Example:** video encoding is compute-heavy and asynchronous, while account settings are lightweight. Separating encoding workers can be valuable without decomposing every user feature.

**Decision test:** identify a concrete scaling, ownership, deployment, or isolation problem before adding a network boundary.
