# Real-world system design walkthroughs

## 1. E-commerce order processing

**Requirements:** confirm accepted orders within seconds, avoid duplicate charges, retain a replayable order history and allow analytics without slowing checkout.

```mermaid
flowchart LR
    U[Checkout API] --> DB[(Orders + outbox)]
    DB --> R[Outbox relay / CDC]
    R --> O[orders.events: key orderId]
    O --> I[Inventory group]
    O --> P[Payments group]
    O --> A[Analytics group]
    I --> RES[Reservation results]
    P --> RES
    RES --> S[Saga coordinator + durable state]
    S --> C[Confirm / compensate commands]
```

The API commits an order in PENDING state and its outbox event. A relay publishes it. Inventory reserves units with an expiration; payments authorizes funds with an idempotency key. The saga confirms only after both outcomes, or compensates on failure/timeout. Persist saga transitions using optimistic versions or row locks to prevent simultaneous outcomes from racing.

Do not report the order as paid merely because Kafka acknowledged the creation event. Publish status transitions and expose an order-status endpoint. Notification consumers deduplicate by event ID and notification type. A dashboard projection may lag; show the last updated state/version.

**Follow-up:** inventory succeeds and the payment outcome is unknown after timeout. Query the provider with the original idempotency key before retrying or compensating. A timeout is not proof of a decline. Test duplicate outcomes, late success after cancellation, expired reservations and coordinator restart.

## 2. Payment ledger and reconciliation

Use a transactional database as the authoritative ledger with immutable balanced postings. Kafka distributes committed ledger changes through an outbox. Use decimal money or integer minor units with currency-specific rules, not floating-point doubles. Partition by account when account-order matters; a transfer spanning two accounts still needs ledger-level consistency.

**Failure:** downstream reporting misses an hour. Replay ledger events into a replacement projection and compare totals/checkpoints before switching reads. Kafka exactly-once processing does not prove the ledger balances or that an external payment occurred once. Reconcile provider settlement reports against ledger entries using stable transaction IDs.

**Follow-up:** can we increase partitions? Hash routing may move accounts, so old and new events can be processed concurrently from different partitions. Plan a drain-and-cutover or a versioned routing migration.

## 3. Fraud detection

Enrich payment attempts with customer profiles and compute velocity by card token over a bounded event-time window. Emit a risk decision with rules/model version, features used and correlation ID. Set a decision deadline: asynchronous Kafka processing is useful for detection and review, while an inline authorization decision may require a synchronous service with local materialized features.

**Failure:** a profile update arrives late. Decide whether to recompute past alerts or apply only to future decisions. Separate model inference latency from input lag and state restoration time. Avoid raw card numbers in keys, logs, state stores and DLQs.

**Follow-up:** one merchant dominates traffic. Keying solely by merchant creates a hotspot. Partial aggregation with salted keys can distribute associative counts, but final aggregation and exact ordering requirements remain.

## 4. IoT telemetry

Key telemetry by device ID and include device sequence number, event timestamp and firmware/schema version. Devices can buffer offline and upload hours later. Deduplicate using device ID plus boot/session ID plus sequence, since sequences may reset. Route malformed input to a bounded quarantine pipeline and prevent a compromised device from exhausting shared capacity.

Use event-time windows for measurements and separate ingestion health from business conditions. Persist raw data to economical long-term storage if Kafka retention is shorter than the audit/retraining horizon. A device arriving after the grace period needs a late-data policy rather than silent assumptions.

**Follow-up:** strict per-device ordering versus throughput? Partition by device, identify the hottest device, and decide whether it can be split by sensor stream. More partitions cannot parallelize a single indivisible ordered key.

## 5. Audit and search indexing

Independent audit and search groups consume the same domain events. Audit stores append-only records with integrity/access controls; search upserts by document ID and version. Search is a serving projection, so refresh delay and Kafka lag both contribute to visibility delay.

For a full reindex, create a new index and a new consumer group, load a consistent snapshot plus subsequent changes with a defined checkpoint strategy, validate counts and samples, then switch an alias. Applying a late older event must not overwrite newer document state. Tombstones/deletes need version handling too.

**Follow-up:** can we compact the only audit topic? Compaction removes intermediate history, conflicting with immutable audit requirements. Separate current-state topics from historical audit retention and archival needs.

## Interview exercise

For each design, state throughput, maximum event size, latency SLO, ordering key, authoritative store, consistency boundary, duplicate strategy, retry policy, retention, schema ownership, RPO/RTO and recovery evidence. Then move the crash point to each arrow in the diagram and explain the resulting state.
