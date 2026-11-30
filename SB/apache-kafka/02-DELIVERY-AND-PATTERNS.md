# Delivery guarantees and application patterns

## 1. Define the boundary before naming the guarantee

| Approach | Crash window | Result |
| --- | --- | --- |
| Commit before processing | Crash after commit | Work may be lost: at-most-once processing attempt |
| Process then commit | Crash before commit | Work may repeat: at-least-once |
| Kafka transaction for output + offsets | Abort or commit together | Atomic Kafka read-process-write boundary |
| External DB transaction with inbox deduplication | Retry after DB commit | One durable business effect per event ID in that database |

A transaction groups Kafka records across partitions and can include consumed group offsets. Downstream readers must use `isolation.level=read_committed`. Open transactions can delay visibility, and aborted records still occupy log space. Kafka transactions do not atomically commit an HTTP payment or an arbitrary database transaction. [Producer transaction API](https://kafka.apache.org/41/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html).

## 2. Transactional processing, step by step

The lab router initializes a stable transactional ID, polls records, begins a transaction, writes valid events or a DLQ record, sends next offsets using group metadata, then commits. On failure it exits, allowing a fresh consumer to resume at committed positions. It never continues with its advanced in-memory position after aborting a batch.

A transactional ID must be stable for the same logical instance across recovery and unique among concurrently active instances. Reusing an ID on two instances fences the older producer. Randomizing it every restart weakens zombie fencing and can leave old transactions unresolved until timeout. Initialization and commit failures must be surfaced; an indeterminate commit outcome requires recovery rather than guessing that a second business operation is safe.

## 3. Database inbox: prevent duplicate effects

For each event, begin a database transaction, insert its globally unique event ID into a table with a unique constraint, apply the business update, and commit. Commit the Kafka offset afterwards. If the event ID already exists, skip the business update and acknowledge the record.

```sql
CREATE TABLE processed_event (
  event_id VARCHAR(100) PRIMARY KEY,
  processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
-- PostgreSQL-flavored transaction outline; integration is not included in the lab:
BEGIN;
INSERT INTO processed_event(event_id) VALUES (:event_id)
ON CONFLICT DO NOTHING;
-- Apply the business update ONLY when the insert inserted a row.
-- Persist both changes in this same transaction.
COMMIT;
```

A separate “check then insert” races under concurrent delivery. Deduplication retention must exceed the possible replay horizon. Event IDs identify events; order IDs identify aggregates. Deduplicating only by order ID can suppress legitimate later updates.

## 4. Transactional outbox: solve the dual write

An order service updating its DB and publishing to Kafka can crash between those writes. Store the order and an outbox event in the same local DB transaction. A relay polls rows or a CDC connector captures committed changes and publishes them. Publication and relay checkpointing can still duplicate events, so retain downstream deduplication.

```text
DB transaction: orders row + outbox(event_id, aggregate_id, version, payload)
  -> relay/CDC -> orders.events -> consumers with inbox/idempotent updates
```

Ordering requires preserving aggregate order through the relay and partitioning by aggregate ID. Use a monotonically increasing aggregate version for gap/stale detection. Measure oldest unpublished outbox age; a healthy order API can hide a broken relay. Do not delete unsent rows during cleanup. This is an application design pattern, not a built-in cross-system Kafka transaction.

## 5. Retries and dead letters

Classify failures: transient dependency outage, permanent schema/validation error, business rejection, and infrastructure failure. A declined payment is normally a business result, not a poison message. Retry transient errors with bounded exponential backoff and jitter. Limit retries by count and elapsed age.

Blocking a partition preserves order but stalls other keys there. Retry topics release the original partition but can reorder events: version 3 may succeed while version 2 waits. Strict ordering may require parking the aggregate, buffering later versions, or reconciling state. Kafka is not a native arbitrary-delay scheduler; implement due-time handling explicitly in a retry consumer or external scheduler.

A DLQ envelope should carry event ID, original topic/partition/offset, schema version, attempt, error code and timestamps. Redact sensitive payloads. DLQ write and source offset advancement should be atomic where possible; the lab router does this with Kafka transactions. A DLQ needs an owner, alert, diagnosis, correction and replay procedure. “Sent to DLQ” is not successful business completion.

## 6. Event contracts and schema evolution

Use an envelope such as `eventId`, `eventType`, `schemaVersion`, `occurredAt`, `aggregateId`, `aggregateVersion`, `traceId`, and `payload`. Prefer explicit money units/currency and UTC instants. The lab uses a small pipe-delimited string to expose APIs; production should adopt a documented serializer and contract validation.

Avro, Protobuf and JSON Schema can validate event structure with an external registry implementation. A registry is not bundled into Apache Kafka brokers. Backward compatibility asks whether a new reader can read old data; forward compatibility asks whether old readers can read new data. Transitive checks extend beyond the immediately previous version. Renaming fields, changing meanings or units, and enum evolution require format-specific review even when a registry passes a structural check.

## 7. Sagas, event sourcing and CQRS

A saga breaks a cross-service business process into local commits plus compensating actions. Checkout reserves stock, authorizes payment and confirms an order. If confirmation fails, release the reservation and void authorization. Compensation is a new business action, not a database rollback across services. Persist saga state, timeouts and command/event IDs.

Event sourcing makes the event history authoritative for rebuilding aggregates. Kafka can transport these events, but default retention, topic deletion and compaction policies may violate permanent-history requirements. Define audit storage and replay semantics separately. CQRS builds read models from events; return a version or pending state when a user reads before the projection catches up.

## 8. Replay safely

For analytics rebuilds, start a new group and write to a separate destination. For production repair, decide whether replay may resend emails, charge cards or overwrite newer state. Preserve event IDs and original timestamps; use a repair reason/correlation header. Test against a bounded interval first. Offset reset is an operational state change, not a universal business undo mechanism.
