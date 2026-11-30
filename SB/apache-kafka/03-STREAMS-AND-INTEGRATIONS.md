# Streams, Connect, CDC and the surrounding ecosystem

## Kafka Streams execution model

Kafka Streams is an application library running inside your Java processes. It is not a separate broker service. A topology describes source streams, transformations, repartitions, state stores and sinks. Input partitions determine tasks; instances with the same application ID share those tasks. Adding threads cannot create useful parallelism beyond available tasks.

A `KStream` models individual events. A `KTable` models evolving keyed state: a later value updates the key's current value. A `GlobalKTable` replicates the whole table to every instance for local lookup, trading network and memory/storage for join flexibility. State stores can be persistent; changelog topics enable restoration after failure. Standby replicas can reduce recovery time at additional resource cost. [Streams concepts](https://kafka.apache.org/41/streams/core-concepts/).

## Stateful processing and repartitioning

The lab groups approved orders by customer and counts them. Because the original key is order ID, selecting customer ID changes grouping. Kafka Streams creates a repartition topic before aggregating; counting creates a state store and changelog. These internal topics need replication, retention and ACL planning. Production `replication.factor` must suit broker count; the local lab uses one.

Counting is an update stream, not one output per input guarantee at the console: caching can coalesce updates. Exactly-once processing prevents transactional reprocessing from double-applying Kafka state/output changes; it does not deduplicate two distinct input records containing the same business event ID.

## Event time, windows and late arrival

Event time describes when the business event happened; processing time describes when the application handled it. Ingestion timestamps answer another question. Choose explicitly rather than inheriting a timestamp accidentally.

Tumbling windows are fixed non-overlapping intervals. Hopping windows overlap and can include an event in multiple windows. Session windows merge activity separated by less than an inactivity gap. Grace periods accept bounded lateness based on stream-time progress; stream time is driven by observed event timestamps, not simply wall clock.

Example: a payment at 10:01 arrives at 10:08. A five-minute window with sufficient grace can update its earlier result. A downstream alert may need correction or retraction. Waiting until a window closes improves finality but adds latency and buffering. Out-of-order support therefore has both a memory cost and a product semantics cost.

## Joins

Stream-stream joins correlate events within a time range and need buffering. Stream-table joins enrich events with table state available under the join's processing semantics; they are not automatically historical point-in-time lookups. Table-table joins maintain changing results as either side changes. Co-partitioning requires compatible partition counts and partitioning logic; merely matching record keys in JSON is insufficient if Kafka keys differ.

For fraud enrichment, ask whether the risk profile should reflect purchase time or the newest profile at processing time. Versioned state stores and temporal features have specific API/support boundaries; verify them for your chosen version. A join that looks correct on an ordered sample can be wrong under delayed events.

## Connect

Kafka Connect runs reusable source and sink connectors with task management, configuration and offset handling. Distributed workers share connector tasks and use Kafka internal topics for their configuration, offsets and status. A connector is the logical integration; tasks implement parallel work, limited by source/sink capabilities. [Connect overview](https://kafka.apache.org/41/kafka-connect/overview/).

Converters control the Kafka-side data representation; connector plugins handle system integration. Single Message Transforms suit lightweight routing or field adjustment, not arbitrary joins or a complex workflow. Error tolerance and DLQ support vary by stage and connector. Do not assume enabling tolerance covers source connection failures or makes invalid data harmless.

## CDC

A CDC pipeline may snapshot an existing database then follow its transaction log. Connector-specific snapshot consistency, log retention, privileges and schema change behavior determine correctness. Debezium is an external project; it is not included in this lab. Monitor replication slots/binlog retention and connector lag so a broken connector does not exhaust source DB storage.

Raw table-change streams expose storage details and may include deletes, snapshots and transaction metadata. Business events often need an outbox or an explicit transformation contract. Do not treat every row update as a meaningful external domain event.

## Cross-region and analytical systems

MirrorMaker 2 uses Connect-based replication across clusters. It can replicate topics and assist consumer-offset translation, but failover still requires tested routing, naming, ACL, schema and offset procedures. Asynchronous replication implies nonzero potential data loss at regional disaster time. Avoid active-active loops and conflicting writers unless conflict resolution is designed.

Tiered storage separates older log storage from local disks through supported implementations; it does not remove the need to provision hot storage, remote credentials, caching and recovery bandwidth. Support depends on release and remote storage implementation.

Kafka is often the transport while Flink performs complex event-time computations, a warehouse serves analytics, object storage retains archives and a database serves indexed requests. Choose components from query and processing requirements. Kafka consumers scanning a log are not a substitute for an indexed customer-facing database.
