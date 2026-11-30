# 5. Practice and design decisions

[Collection](README.md) · Previous: [Worked designs](04-REAL-WORLD-DESIGNS.md)

## Choose a component because it solves a measured problem

| Observed need | Possible response | Cost or failure mode to discuss |
| --- | --- | --- |
| One expensive query dominates latency | Query/index improvement | Write overhead and query-plan changes |
| Repeated reads tolerate staleness | Cache | Invalidation, stampedes, cold starts |
| Application CPU saturates | More instances or optimize work | Shared dependencies may become bottlenecks |
| Read load exceeds primary capacity | Read replicas | Replication lag and failover behavior |
| Sustained writes exceed one database's capacity | Sharding after simpler improvements | Cross-shard queries and resharding |
| Requests need slow background work | Durable queue and workers | Backlog, duplicate delivery, pending states |
| Users are far from static content | CDN | Cache policy, origin protection, access control |
| One failing dependency consumes all workers | Bulkheads and admission control | Rejection policies and tuning |
| One request spans independent services | Saga with durable workflow | Compensation and reconciliation |
| Business write and event must stay aligned | Transactional outbox | Duplicate publication and relay lag |

## A 45-minute interview structure

1. **Minutes 0–5:** clarify users, primary operations, exclusions, correctness rules, and scale.
2. **Minutes 5–10:** estimate traffic, storage, bandwidth, and important skew.
3. **Minutes 10–20:** draw the simplest end-to-end design, define key APIs and data ownership.
4. **Minutes 20–32:** go deep on the hardest requirement: concurrency, ordering, media bandwidth, or distribution.
5. **Minutes 32–40:** walk through dependency failures, retries, recovery, and operational visibility.
6. **Minutes 40–45:** state tradeoffs, bottlenecks, security, and how the system evolves with measured growth.

Numbers are a discussion tool. Explain assumptions rather than spending the entire interview on arithmetic.

## Questions with reasoned answers

### 1. Why not add a cache to every endpoint?

Some data cannot tolerate staleness, reuse may be low, and invalidation adds complexity. First identify repeated expensive work and acceptable staleness. Cache product descriptions; keep a purchase reservation on the authoritative write path.

### 2. Does a queue guarantee that a job will execute exactly once?

No. A worker can finish an effect and crash before acknowledgment. Use durable deduplication, atomic local commits, or an idempotent external operation. Define the boundary of any exactly-once claim.

### 3. Can more application instances fix database overload?

Sometimes they make it worse by opening more connections and increasing concurrency. Inspect database waits, query plans, lock contention, and pool saturation. Bound database concurrency while addressing the actual cause.

### 4. Is an eventually consistent system unsuitable for financial software?

Different operations have different requirements. Account mutations require strong invariants, while analytics dashboards and notification histories may be eventually consistent. Choose guarantees per operation and define the source of truth.

### 5. Why is a replica not a backup?

A replica may quickly receive the same accidental deletion or corruption. Recovery needs protected historical copies, log retention as appropriate, and tested restoration procedures.

### 6. What happens when a cache goes down?

Fallback traffic can overload the database. Plan request coalescing, bounded concurrency, shedding, and permissible stale responses. Test cold-cache behavior, not only steady-state hit ratio.

### 7. How do you preserve order while scaling consumers?

Define the scope of ordering. Route one entity's events to one ordered partition and preserve processing order for that entity. Parallelize across independent entities. Plan ownership changes and redelivery; partition order alone does not enforce external side-effect order.

### 8. Why not use timestamps as message IDs and ordering?

Clocks can disagree and multiple operations can share a timestamp. Use unique message IDs for identity and a sequence or ordering protocol for required order. Globally sortable IDs still do not prove causal or committed order.

### 9. Is a distributed lock enough to prevent duplicate work?

A paused worker may continue after its lease expires and another worker takes over. Guard the protected resource with fencing tokens or conditional version checks where needed. Locks also need a clear failure model and bounded acquisition behavior.

### 10. How do you handle unknown payment outcomes?

Keep the order pending, retry using the same provider operation identity where supported, query the provider, and reconcile verified callbacks. A network timeout is insufficient evidence to start a new charge.

### 11. When should a monolith be split?

When independent ownership, deployment, scaling, or isolation requirements justify distributed-system costs. Keep clear module boundaries early so extraction is possible later. Table count and fashion are weak reasons.

### 12. What is the most useful thing to add to an architecture diagram?

Label data ownership and request/event meaning, then explain failure behavior. “Database” is less informative than “authoritative inventory; conditional reservations; replicated within region.” Keep the main diagram readable and put details in supporting diagrams or prose.

## Hands-on design exercises

### Exercise A: URL shortener

Design `POST /links` and a redirect endpoint for 100 million links, with 100 reads per write. Define identifier generation, collision handling, expiry, abuse reporting, and analytics.

**Expected reasoning:** a unique short-code mapping with a uniqueness constraint, a read-oriented cache, explicit redirect/cache policy, and asynchronous analytics. Random generation needs collision detection; sequential encoding exposes enumeration and may require allocation coordination.

**Failure test:** database unavailable but cached links remain. Decide which redirects can continue and what happens to new links. Define revocation behavior if a malicious link is cached.

### Exercise B: Support-ticket search

Keep a relational ticket store authoritative and build a search index asynchronously. Target ten-second indexing freshness under normal load.

**Expected reasoning:** outbox/change capture, version-aware idempotent updates, delete propagation, backfill, and freshness metrics. Query authorization must not rely solely on stale indexed permissions.

**Failure test:** the index is offline for two hours. Explain backlog retention, replay capacity, stale results, user messaging, and how recovery is verified.

### Exercise C: Notification platform

Send email, SMS, and push with per-user preferences and provider limits. Product events may repeat.

**Expected reasoning:** stable notification identity, durable state, channel-specific queues, template versions, retry policies, suppression rules, and reconciliation. User opt-outs must be checked at an appropriate point before send.

**Failure test:** a provider accepts an SMS and the response is lost. Discuss provider idempotency support and the limits of preventing duplicates when the provider offers none.

### Exercise D: Extend checkout to two regions

Require local browsing in both regions while never overselling scarce stock.

**Expected reasoning:** regional read caches and an explicit inventory write authority, or safely allocated regional inventory. Decide what the isolated region does during a partition. Do not silently assume two writable replicas preserve the invariant.

**Failure test:** the primary region becomes unreachable after a payment authorization but before order confirmation. Explain fencing, workflow recovery, and customer-visible pending status.

## Review your design

Before calling a design complete, explain:

- Which operations need strict correctness, and where each invariant is enforced.
- What is authoritative versus cached, replicated, or derived.
- Average and peak load, record sizes, retention, hot keys, and headroom.
- What happens after a crash between any two commits or external calls.
- Whether retries can duplicate effects and how ambiguous outcomes are resolved.
- How backlog, saturation, and partial outages affect users.
- Authorization, tenant isolation, sensitive data, and deletion propagation.
- Backup restore evidence, failover ownership, and schema rollback compatibility.
- The cost of today's design and the signal that would justify its next change.

A strong explanation follows one real request all the way through, then repeats the walk with a dependency failing.
