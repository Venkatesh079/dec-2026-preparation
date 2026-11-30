# 2. Data and distributed systems

[Collection](README.md) · Previous: [Foundations](01-FOUNDATIONS.md) · Next: [Reliability](03-RELIABILITY-AND-OPERATIONS.md)

## 9. Choose storage from access patterns

Before selecting a database, list queries, write rates, invariants, record sizes, retention, and relationships. “SQL cannot scale” and “NoSQL is always faster” are poor design rules.

| Storage model | Good fit | Main question to resolve |
| --- | --- | --- |
| Relational | Orders, inventory, related business records | Which transactions and indexes preserve invariants? |
| Key-value | Sessions, cached records, simple lookups | Can the workload be served by known keys? |
| Document | Aggregate-shaped data with varying fields | Which fields require indexes and cross-document updates? |
| Wide-column | Large partition-oriented workloads | Will any partition become too large or too hot? |
| Search index | Text relevance and filtering | How stale may indexed results be? |
| Object storage | Videos, images, archives | How are objects authorized, discovered, and expired? |

These categories overlap; transactional and query capabilities vary by engine. A search index is usually a derived view, with an authoritative record stored elsewhere. Large media belongs in object storage while ownership and processing status fit a metadata database.

**Use case:** product search can be eventually updated from catalog changes. The price charged at checkout must be validated against the authoritative pricing rules rather than a possibly stale search result.

## 10. Indexes and query design

An index trades additional storage and write work for faster access. A B-tree-like index can support equality and ordered range access, while a full scan may be preferable for a query returning a large fraction of a table.

```sql
CREATE INDEX orders_customer_created_id
    ON orders (customer_id, created_at DESC, id DESC);

SELECT id, created_at, status
FROM orders
WHERE customer_id = :customer_id
ORDER BY created_at DESC, id DESC
LIMIT 50;
```

This index aligns the leading equality predicate with the ordered page. An index on `status` alone is unlikely to solve this query. Validate with the database's query plan on representative data; an index's existence does not guarantee its use.

**Write amplification:** updating a row may update multiple indexes and generate log records. Indexing every field makes writes and storage expensive.

**N+1 example:** fetch 50 orders, then query items once per order: 51 queries. A bounded batch query or carefully designed join may reduce round trips. A join that explodes rows and pagination is also a problem; measure both query count and returned data.

**Use case:** fixing a slow history page with a suitable index can remove the need for a cache or additional service.

## 11. Transactions, isolation, and concurrency

A transaction groups changes into one commit. Atomicity prevents partial commit; durability concerns survival after acknowledged commit under the database's configured guarantees. Isolation determines what concurrent transactions may observe. Business correctness still requires correct constraints and operations.

Consider one remaining ticket. Reading `available = 1` in two requests and then decrementing separately can oversell. A guarded atomic update is safer:

```sql
UPDATE inventory
SET available = available - :quantity
WHERE product_id = :product_id
  AND :quantity > 0
  AND available >= :quantity;
```

Treat one affected row as success and zero as rejection. For a multi-item order, place all reservations in one transaction when they share a transactional database, rolling back if any reservation fails. Add constraints where possible.

**Optimistic concurrency** adds a version predicate to an update and retries or rejects on conflict. **Pessimistic locking** acquires locks before dependent work. Optimistic approaches suit infrequent conflicts; locks can simplify contested changes but cause waiting and deadlocks. Keep either transaction short and avoid holding locks while calling a payment provider.

Serializable isolation aims for outcomes equivalent to serial execution. It can abort transactions; applications must retry the entire transaction appropriately. PostgreSQL documents these behaviors in its [transaction isolation guide](https://www.postgresql.org/docs/18/transaction-iso.html).

## 12. Replication and failover

Replication maintains copies of data. It can improve read capacity and resilience, but replication is different from backup: deletion or corruption can replicate too.

```mermaid
flowchart LR
    A[Application writes] --> P[(Primary)]
    P -->|Replicate log| R1[(Replica A)]
    P -->|Replicate log| R2[(Replica B)]
    Q[Read traffic] --> R1
    Q --> R2
```

With asynchronous replication, the primary may acknowledge a write before replicas receive it. This reduces waiting but permits stale replica reads and potential loss of acknowledged writes if failover chooses a replica missing those writes.

Synchronous acknowledgment waits for the configured replicas or quorum. It increases coordination latency and can reduce write availability when required participants cannot be reached. Exact durability depends on whether acknowledgment means received, persisted, or applied.

**Read-your-writes problem:** a customer edits their address and immediately sees the old address from a replica. Route the immediate read to an appropriate authoritative source, wait for a replication position, or explicitly expose pending propagation.

**Failover hazard:** promoting a replica without fencing the former primary can create two writers. Leader election and preventing the old writer from accepting changes are both necessary.

## 13. Partitioning, sharding, and hot keys

Partitioning divides data into subsets. Sharding distributes those subsets across independently managed nodes. Table partitioning within one database does not by itself distribute work across machines.

```mermaid
flowchart TB
    A[Application] --> R[Shard routing]
    R -->|Customer hash range A| S1[(Shard 1)]
    R -->|Customer hash range B| S2[(Shard 2)]
    R -->|Customer hash range C| S3[(Shard 3)]
```

A customer-based shard key keeps one customer's orders together, making order-history queries local. A query for all orders across all customers may require scatter-gather or a separate analytical view. Cross-shard transactions and joins are harder.

**Range partitioning** enables range scans but can concentrate current timestamps on one shard. **Hash partitioning** spreads many keys but makes range scans harder. Consistent hashing or explicit virtual partitions can reduce movement when nodes change; neither solves a single extremely popular key.

**Hot-key example:** one celebrity's post attracts millions of reads. Extra shards do not divide that one key automatically. Cache it, replicate the read path, or split the associated workload. For counters, striped increments can spread writes, with a more expensive aggregate read.

**Resharding:** copy data, capture concurrent changes, verify convergence, switch routing safely, and retire old copies. Plan how requests route during migration, how retries avoid duplication, and how to roll back before deleting data.

## 14. Caching and invalidation

A cache stores reusable results to avoid repeated expensive work. A cache is safe only when the acceptable staleness and fallback behavior are understood.

```mermaid
sequenceDiagram
    participant A as Application
    participant C as Cache
    participant D as Database
    A->>C: GET product:123
    alt Cache hit
        C-->>A: Product
    else Cache miss
        C-->>A: Missing
        A->>D: Read product
        D-->>A: Product
        A->>C: SET product with TTL
    end
```

This is **cache-aside**: the application loads missing entries. A write commonly commits the database and then invalidates the cache. This is not atomic: if invalidation fails, stale data remains; a racing reader can also repopulate an old value. Use TTL as a recovery bound only when entries are not refreshed indefinitely, and consider version-aware writes or a reliable invalidation stream for stronger needs.

**Write-through** routes writes through a layer that updates backing storage as part of the write path. It simplifies some coordination but adds latency and failure handling. **Write-behind** persists later and may lose buffered changes; use it only when that loss model is acceptable.

```text
At 10,000 reads/s and a 95% hit ratio:
Database load from misses ≈ 10,000 × 0.05 = 500 reads/s
```

If the cache fails, up to 10,000 reads/s may hit a database provisioned for far less. Add bounded concurrency, request coalescing, graceful degradation, and capacity headroom. A cache failure should not automatically become a database failure.

**Stampede:** many callers miss the same expired key and recompute simultaneously. Coalesce requests per key, stagger expirations with jitter, and serve stale values during refresh only where permitted. Short-lived negative caching can reduce repeated nonexistent lookups, but must not hide newly created records for too long.

**Use cases:** product descriptions and public profiles. Avoid serving a cached “inventory available” flag as authority for a purchase.

## 15. CDN and edge caching

```mermaid
flowchart LR
    U[Viewer] --> E[Nearby CDN edge]
    E -->|Hit| U
    E -->|Miss| O[(Origin object storage)]
    O --> E
```

A content delivery network caches content nearer users, reducing origin traffic and geographic latency. Immutable versioned assets such as `app.8f32.js` or versioned video segments are easier to cache than frequently changing resources.

The **cache key** matters: query strings, headers, cookies, and tenant identity can affect whether two requests may share a response. Incorrect caching of personalized content can leak data. Private content needs appropriate authorization and cache policy; an unguessable URL alone is not authorization.

**Use case:** a global training-video portal delivers segments from the CDN while keeping enrollment checks and playback authorization on the API path.

## 16. Consistency, CAP, and quorums

**Linearizability** makes operations appear to occur atomically in real-time order. **Eventual consistency** allows temporary disagreement but converges when updates stop and propagation succeeds. **Read-your-writes** is a session guarantee; it is weaker than global linearizability.

The CAP result concerns behavior **during a network partition**: a distributed system cannot guarantee both linearizable consistency and a successful response to every request at every nonfailed node under the theorem's model. It is not a general instruction to “pick any two” for every normal operation.

```mermaid
flowchart LR
    C1[Client A] --> A[(Region A)]
    A -.->|Network partition| B[(Region B)]
    C2[Client B] --> B
```

For one remaining seat, allowing both disconnected regions to independently confirm a sale breaks the invariant. Route writes through an authority, reject or wait on the disconnected side, or preallocate separate inventories with a carefully defined model.

For a social reaction count, allowing temporary disagreement may be acceptable. The choice belongs to an operation and its business rules, not necessarily an entire database or company.

In a simplified fixed-replica model, `R + W > N` means read and write sets overlap. This alone does not guarantee linearizability: version selection, concurrent writes, membership, failed operations, and the protocol matter. Majority-based consensus uses additional rules to establish a safe sequence of decisions.

**Consensus use case:** selecting a leader or committing a replicated log. Consensus establishes agreement under its failure assumptions; it does not make partitions disappear or guarantee progress without sufficient reachable participants.

## 17. Queues, logs, and delivery semantics

A queue decouples producers from workers and absorbs bursts. A retained event log additionally supports replay and multiple independent consumption positions. Particular systems can support several models.

```mermaid
flowchart LR
    A[Order API] --> Q[Durable message broker]
    Q --> W1[Worker 1]
    Q --> W2[Worker 2]
    W1 --> E[Email provider]
    W2 --> E
```

If arrivals are 1,000 jobs/s and workers complete 800 jobs/s, backlog grows by 200 jobs/s, or 120,000 jobs in ten minutes. Buffering buys time; it does not create processing capacity. Once arrivals drop to 500 jobs/s, a sustained 800 jobs/s processing rate drains that backlog in 400 seconds, ignoring overhead and new variation.

| Delivery model | Behavior | Design implication |
| --- | --- | --- |
| At most once | Work can be lost; no delivery retry | Acceptable only for loss-tolerant work |
| At least once | Retries can deliver duplicates | Consumers need durable deduplication or idempotent effects |
| Exactly once within a defined boundary | Protocol coordinates processing and commits | Verify which stores and external effects participate |

A worker may finish a database write and crash before acknowledging the message. Redelivery is expected. Committing the result and an inbox/deduplication record in one database transaction can prevent duplicate local effects.

Kafka's [delivery semantics documentation](https://kafka.apache.org/20/design/design/) describes transactional processing within Kafka-related boundaries. It does not imply that an arbitrary external email or payment happens exactly once.

**Ordering:** partition by `order_id` or `conversation_id` when related events require order. Global ordering reduces parallelism. Retries, multiple workers, and external calls can still reorder side effects unless processing is coordinated.

**Poison messages:** use bounded retries and a dead-letter workflow with diagnostics and controlled replay. Alert on backlog age and failed work, not just broker availability.
