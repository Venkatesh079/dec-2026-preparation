# Kafka interview questions with follow-up answers

Use the architecture guides for context. Each answer distinguishes Kafka behavior from application responsibility; examples use traditional consumer groups unless stated otherwise.

## 1. Why Kafka instead of a REST call?

Kafka decouples producer availability from downstream processing and retains history for independent readers. REST provides a direct response and is simpler for a query or immediate validation. An asynchronous boundary adds lag, duplicate handling and operational state.

**Follow-up: Can both coexist?**

Yes. Accept a command over HTTP, commit business state plus an outbox event, and expose status while downstream work runs.

## 2. Is Kafka a queue or a database?

It is a partitioned event log supporting queue-like work sharing through groups and pub/sub through independent groups. It provides retention and ordered replay, but lacks the arbitrary indexed queries and cross-row transactions expected of a general relational database.

**Follow-up: When is a traditional queue preferable?**

Per-message work acknowledgement, flexible routing or delayed task semantics may fit a queue better; compare requirements rather than throughput slogans.

## 3. What is a partition?

A partition is one ordered append log, with its own offsets, leader and replicas. It is both a placement unit and a traditional group parallelism boundary. There is no total ordering across a topic’s partitions.

**Follow-up: Can one record have offset 10 in every partition?**

Offsets are local; unrelated records can share the same numeric offset in different partitions.

## 4. How do I choose a key?

Choose the identity whose relative event order must be preserved, such as orderId. Check distribution and maximum traffic per key. A poor key creates a hot partition even when overall cluster capacity is available.

**Follow-up: What about null keys?**

They do not provide stable entity routing. Use an explicit non-null key when entity order is part of the contract.

## 5. Does increasing partitions preserve key ordering?

Existing records stay in their original partitions while hash routing for new records can change. Readers may process the old and new locations concurrently. Ordering requires a migration plan.

**Follow-up: What is a safe approach?**

Drain a versioned topic before cutting over, or introduce explicit routing epochs and downstream sequencing.

## 6. What does a broker do?

It stores partition replicas and serves client and replication requests. Broker leadership is distributed across partitions; one broker is not the master for every topic.

**Follow-up: Does bootstrap handle every record?**

No. Clients discover metadata and connect to appropriate advertised broker endpoints.

## 7. What does KRaft replace?

It replaces ZooKeeper-based Kafka metadata management with an internal consensus-based metadata quorum. It does not replace data partitions with one global Raft event log.

**Follow-up: Why separate controllers?**

Dedicated controllers isolate metadata availability from broker CPU, disk and network pressure.

## 8. What is ISR?

It is the set of replicas sufficiently caught up under Kafka’s replication rules. It changes as replicas lag or recover, so it can be smaller than replication factor.

**Follow-up: Is acks=all enough with ISR size one?**

It can acknowledge with one ISR member if min ISR permits it. Set both producer and broker/topic durability policy.

## 9. Why RF=3 and min ISR=2?

With three healthy replicas, one loss can leave two accepting durable writes. A second ISR loss makes all-ack writes unavailable under this policy. This is an intentional durability boundary.

**Follow-up: Does that survive any two failures?**

No. Failure placement and timing matter; write availability stops when the policy cannot be met.

## 10. Does acknowledgement mean fsync on every replica?

Do not equate Kafka replication acknowledgements with a per-record forced disk flush everywhere. Kafka normally relies on replication and OS buffering for performance and resilience.

**Follow-up: What about total power loss?**

Model correlated failures explicitly and use appropriate storage durability, replication placement and recovery safeguards.

## 11. What are segments and indexes?

A partition rolls its log into segment files. Sparse indexes locate approximate positions efficiently, then scanning reaches the requested record. Segment boundaries also affect when deletion can reclaim space.

**Follow-up: Why did retention not immediately free disk?**

The active segment, retention checks and segment eligibility can delay deletion; inspect actual log state.

## 12. Retention versus compaction?

Retention deletes old eligible segments; compaction removes superseded keyed records over time. Neither waits for every consumer. A compacted topic is useful for restoring keyed state, not preserving every historical transition.

**Follow-up: Are tombstones permanent?**

No. Their retention must cover the state-rebuild design so offline consumers do not resurrect deleted keys.

## 13. Why batch producers?

Batching amortizes protocol and I/O cost and improves compression. Low traffic may wait for linger while high traffic fills batches quickly. Measure end-to-end latency instead of equating batching with a fixed delay.

**Follow-up: Should I flush every send?**

That defeats much batching. Flush at deliberate lifecycle boundaries and observe asynchronous errors.

## 14. What does idempotence solve?

It protects against duplicate log appends from supported retries within producer protocol sequencing. It does not compare event payloads or recognize a second business request with the same meaning.

**Follow-up: How do I prevent duplicate charges?**

Use a payment-provider idempotency key plus durable application bookkeeping.

## 15. What does send success prove?

The future completes according to configured acknowledgement semantics. It proves neither consumer processing nor downstream side-effect completion. Ignoring the future hides delivery failures.

**Follow-up: How should an API report status?**

Return an accepted/pending state unless the required business completion boundary has actually been reached.

## 16. How does a group scale?

Traditional groups assign partitions among members; one member may own many partitions. Independent groups each receive their own logical read of the topic.

**Follow-up: Why is my fourth consumer idle?**

With three partitions there are only three simultaneous assignments in that group.

## 17. Position versus committed offset?

Position advances as records are returned to the consumer; committed offset is the durable restart checkpoint. They can differ significantly during a large batch.

**Follow-up: Which offset should I commit?**

The next offset after all successfully completed records for each partition, never beyond unfinished work.

## 18. Why are duplicates normal?

A consumer can complete a side effect and crash before checkpointing it. The next owner must replay from the last committed offset. The source cannot infer whether the external effect happened.

**Follow-up: Can auto commit fix this?**

No. Automatic checkpoint timing does not atomically bind arbitrary processing effects.

## 19. Why does earliest not replay everything?

Offset reset applies when the group lacks a usable checkpoint. A valid committed offset takes precedence.

**Follow-up: How should I rebuild analytics?**

Use a new group and isolated destination, or perform a deliberate stopped-group reset with a reviewed scope.

## 20. What triggers rebalancing?

Membership changes, failures and assignment-related topology changes can redistribute work. Processing has to stop safely for revoked partitions to prevent stale owners from applying work.

**Follow-up: Does a heartbeat guarantee membership forever?**

No. Poll-interval limits and protocol-specific rules still apply.

## 21. Can I share KafkaConsumer across threads?

No, general concurrent access is unsupported. Keep polling and offset management on an owning thread; use wakeup for interruption.

**Follow-up: How can workers run concurrently?**

Dispatch per partition and track contiguous completion, pause partitions under pressure and coordinate revocation.

## 22. Why not commit the largest completed offset?

Earlier work in that partition might still be running. Committing past it causes restart to skip it.

**Follow-up: Give an example.**

Offsets 4 and 6 finish but 5 fails. You cannot commit 7; checkpoint must remain before the unfinished gap.

## 23. What is exactly-once processing?

For a Kafka read-process-write pipeline, transactions bind output records and source offsets, with read_committed consumers hiding aborted output. Define the state and visibility boundary precisely.

**Follow-up: Does it include email?**

No. External systems need their own transactional/idempotent integration.

## 24. What is producer fencing?

A newer producer instance using the same transactional identity can invalidate an older zombie instance. This prevents both from continuing as the same logical writer.

**Follow-up: Should every replica use the same transactional ID?**

No. Concurrent logical instances require unique IDs; the same logical instance should preserve its ID across recovery.

## 25. Why can read_committed lag unexpectedly?

An unresolved transaction can hold the last stable offset behind the log end, delaying visible progress even when ordinary replication is healthy.

**Follow-up: How do I investigate?**

Inspect transaction age/state, producer health and visibility boundaries rather than only consumer CPU.

## 26. What is an outbox?

Business changes and an event row commit in the same database transaction. A relay publishes that durable event, closing the lost-event gap in an ordinary DB-plus-Kafka dual write.

**Follow-up: Does relay duplication disappear?**

No. Relay publication and checkpoint recovery can repeat, so consumers still deduplicate.

## 27. How does inbox deduplication work?

A unique event ID insert and the business update share one DB transaction. A duplicate insert means the update has already been applied. Commit Kafka progress after this durable decision.

**Follow-up: Why not a cache check?**

A cache can expire or lose data, and checking separately from updating leaves race and crash windows.

## 28. Should every error go to a DLQ?

No. Separate retryable infrastructure failures, invalid input and legitimate negative business outcomes. DLQs require alerting, ownership and replay tools.

**Follow-up: What if DLQ publication fails?**

Do not advance the source checkpoint as though the record was safely handed off.

## 29. How do retry topics affect order?

Moving an event out of the original partition lets later events proceed, so a delayed earlier version can arrive after a newer one.

**Follow-up: How to preserve order?**

Block/park the ordered unit or add version-aware buffering/reconciliation, accepting the cost.

## 30. How does schema compatibility work?

Backward-compatible evolution lets a new reader understand historical data; forward compatibility protects old readers receiving new data. Actual allowed changes depend on the encoding and compatibility policy.

**Follow-up: Does compatibility validate meaning?**

No. Changing cents to dollars can pass structural checks and still corrupt business interpretation.

## 31. KStream versus KTable?

A stream treats records as events; a table treats keyed records as evolving state. A table update replaces the current value for its key in the logical model.

**Follow-up: Is a null table value ordinary data?**

It represents deletion semantics; design serializers and downstream handling accordingly.

## 32. Why does Streams create internal topics?

Repartition topics redistribute by a new key; changelog topics back up local state for recovery. Both are part of application correctness and operational sizing.

**Follow-up: Can I delete them freely?**

No. State consistency and recovery depend on them; use a documented application reset/migration plan.

## 33. Why does event time matter?

Delayed and out-of-order events belong to their business interval, not necessarily arrival time. A window policy needs timestamp extraction, grace and late-data treatment.

**Follow-up: Does larger grace have a cost?**

It retains more state and delays final results, trading resources and latency for completeness.

## 34. How do joins fail subtly?

Keys may be encoded or partitioned differently, or table state may reflect processing-time availability rather than historical truth. Matching business IDs in payloads alone is insufficient.

**Follow-up: What should a design specify?**

Join key bytes, co-partitioning, time bounds, late-event behavior and the required historical state semantics.

## 35. What is Connect for?

It runs source/sink integrations with managed tasks and offset/configuration machinery. It avoids rebuilding common ingestion infrastructure but depends on connector quality and capabilities.

**Follow-up: Is it a stream processor?**

Light transforms are supported; complex joins and stateful business logic belong in an appropriate processing application.

## 36. Is CDC the same as domain events?

CDC captures storage-level changes. A domain event expresses business meaning and may combine several table changes. Exposing raw CDC tightly couples consumers to database structure.

**Follow-up: How can outbox help?**

CDC can capture an explicit domain-event outbox written alongside business changes.

## 37. What is consumer lag?

Usually an offset-distance measure per partition, not a direct latency measure. Record size and processing cost make equal lag values operationally different.

**Follow-up: What else should I measure?**

Event age, arrival rate, processing rate, retries, downstream latency and catch-up time.

## 38. What causes a hot partition?

Skewed key traffic or expensive records concentrate work on a sequential ordering unit. Average broker and consumer utilization can look low.

**Follow-up: Does adding consumers help?**

Not for that one partition beyond its assignment limit. Redesign keys or processing while preserving required semantics.

## 39. Why does localhost bootstrap work then fail?

Metadata may advertise broker addresses the client cannot reach. Bootstrap success only proves the first endpoint was reachable.

**Follow-up: What is the fix?**

Advertise addresses resolvable and routable from the client network, with matching listener security.

## 40. TLS versus SASL versus ACL?

TLS protects transport, authentication identifies the principal, and ACLs authorize actions. Encryption alone does not give a service permission to read a topic.

**Follow-up: What about secrets?**

Inject them through a managed secret mechanism and redact logs; do not commit JAAS passwords.

## 41. Can mirroring guarantee zero data loss?

Ordinary asynchronous cross-cluster replication has a delay window, so regional failure can lose unreplicated data. Failover also needs consumer and configuration recovery.

**Follow-up: How should I describe DR?**

State measured RPO/RTO, replication lag bounds and the tested failover procedure.

## 42. Why is replication not backup?

Replicas repeat authorized destructive changes and can share operational failure domains. They improve availability but do not automatically restore an accidentally deleted history.

**Follow-up: What should be backed up?**

Required event archives plus topic policies, ACLs, schemas, connector configs and recovery checkpoints.

## 43. How do you size partitions?

Benchmark realistic payloads and processing, then satisfy ingress and worker throughput with failure headroom. Account for hot keys and recovery overhead.

**Follow-up: Why not thousands immediately?**

Extra partitions increase metadata, storage handles, leadership operations and rebalance/recovery work.

## 44. How do you tune latency?

Measure each stage: producer queueing, broker acknowledgement, consumer fetch/poll, processing and downstream persistence. Tune the dominant contributor under representative load.

**Follow-up: Why p99?**

Averages hide rare pauses, retries and overload that can violate user-facing deadlines.

## 45. What is backpressure?

It is controlling input/dispatch when downstream cannot keep up. Consumer pause can bound local work while polling continues appropriately; producer buffering and quotas also impose limits.

**Follow-up: Can Kafka absorb overload forever?**

No. Retention, disk and acceptable recovery delay bound backlog capacity.

## 46. Can Kafka implement event sourcing?

It can transport and retain events, but authoritative history needs deliberate retention, immutable contracts, snapshots and recovery policies. Default topic settings may erase necessary history.

**Follow-up: What about compaction?**

Compaction removes intermediate keyed versions and is unsuitable as the sole complete event history.

## 47. What are share groups?

They offer queue-oriented per-record acquisition/acknowledgement through a different consumer API, allowing sharing beyond traditional partition ownership. Feature maturity and configuration are release-specific; in this 4.1 baseline they are preview material.

**Follow-up: Should traditional group rules be applied unchanged?**

No. Ordering, acknowledgement and concurrency semantics differ; this lab uses traditional consumers.

## 48. How do you test Kafka applications?

Use unit tests for pure transformations, topology tests for Streams, and broker-backed tests for commits, transactions, rebalance and recovery. Assert business effects after forced crashes.

**Follow-up: Do mocks prove durability?**

No. They cannot demonstrate broker replication or real transaction coordinator behavior.

## 49. How do you roll out a new event version?

Define compatibility, deploy tolerant readers first where appropriate, then writers, and retain the ability to replay historical versions. Observe unknown-field and deserialization failures.

**Follow-up: When create a new topic?**

When semantics or compatibility cannot evolve safely in place, use an explicit migration with ownership and retirement criteria.

## 50. How do you answer a Kafka architecture interview?

Begin with requirements and failure boundaries, then choose keys, partitions, replication, consumer groups and side-effect semantics. Explain one event end to end and move a crash across each step.

**Follow-up: What makes the answer credible?**

Concrete throughput/latency assumptions, a duplicate strategy, tradeoffs, observability and a tested recovery plan rather than a configuration list.

## Reference map

Architecture questions: [Apache design](https://kafka.apache.org/41/design/design/). Client settings: [producer](https://kafka.apache.org/41/configuration/producer-configs/) and [consumer](https://kafka.apache.org/41/configuration/consumer-configs/). Stream processing: [Streams](https://kafka.apache.org/41/streams/core-concepts/). See [sources](SOURCES.md) and the companion guides for version boundaries.
