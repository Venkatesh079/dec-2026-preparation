# Production operations and failure reasoning

## Capacity planning worked example

Assume 20,000 events/second, average serialized event size 1 KB decimal, seven-day retention and RF=3. Logical ingress is 20 MB/s. Uncompressed retained payload is about 12.1 TB; replicated payload is about 36.3 TB before indexes, segment overhead, internal topics, skew and headroom. Compression reduces actual bytes depending on payload and batching; measure it instead of promising a ratio.

If each consumer group reads the entire stream, four groups imply about 80 MB/s logical egress before protocol overhead. Replication adds broker network and disk load. Calculate degraded-mode capacity: losing one of three brokers raises work on survivors. Reassignment and state restoration create additional traffic exactly when the cluster is stressed.

A rough partition lower bound is `max(ceil(ingress/measured_partition_write_rate), ceil(processing_rate/measured_worker_rate))`. This is an experiment-driven estimate, not a universal formula. At 500 events/s per sequential worker, 20,000 events/s requires at least 40 useful workers. Hot-key skew can invalidate the average. Excess partitions increase metadata, file handles, leader work and recovery time.

## Configuration reasoning

| Setting | Why change it | Risk/tradeoff |
| --- | --- | --- |
| RF=3, min ISR=2, acks=all | Survive a single replica outage with durable writes | Reject writes when ISR is too small |
| Producer compression | Reduce bytes on wire/disk | CPU cost and payload-dependent results |
| batch.size / linger.ms | Improve batching | Added waiting and memory footprint |
| max.poll.records | Bound records returned per poll | Not a hard fetch-memory bound |
| max.poll.interval.ms | Permit bounded processing time | Longer detection of an unresponsive application |
| fetch.min.bytes / fetch.max.wait.ms | Amortize fetch overhead | Increased low-volume latency |
| retention.ms / retention.bytes | Bound history | Slow consumers can lose replay access |
| quotas | Isolate tenants | Intentional throttling visible to applications |

Change one bottleneck at a time and compare p50/p95/p99 end-to-end latency, throughput and error rate under the same workload. Keep a configuration diff and rollback condition.

## Observability

Monitor unavailable/offline partitions, under-replicated and under-min-ISR partitions, ISR churn, request latency/errors, network and request handler utilization, disk usage/latency, controller quorum health, producer retries/timeouts/buffer waiting, consumer rebalance rate and lag. JVM heap alone misses page-cache pressure and disk contention. Exact metric names depend on release and reporter. [Apache monitoring reference](https://kafka.apache.org/41/operations/monitoring/).

Lag in records is not delay in seconds. A million tiny events may drain quickly; ten huge expensive events may take minutes. Track age of oldest unprocessed business event and arrival/processing rates. At 30,000 events/s processing and 20,000 arriving, a backlog of 6,000,000 takes roughly 600 seconds to drain, assuming rates remain stable. Add downstream saturation limits before scaling consumers.

## Security boundaries

TLS encrypts traffic; SASL or client certificates establish identity; ACLs authorize operations. These solve different problems. Use separate service principals, least-privilege topic/group access, controlled transactional IDs and internal-topic permissions for Streams/Connect. Protect controller/interbroker traffic as well as client listeners. Rotate credentials and certificates with a tested overlap period. [Apache security documentation](https://kafka.apache.org/41/security/).

Keep secrets out of source and container command history. Kafka payloads, DLQs, connector logs and backups may all contain personal data. Data minimization and tokenization simplify deletion obligations; removing one record from an immutable distributed history is not an instant point-delete API. Audit retention and key deletion designs with actual storage behavior.

## Listener diagnosis

`listeners` controls bind endpoints; `advertised.listeners` tells clients how to reconnect to brokers. A host client may reach `localhost:9092`, while a container needs `kafka:19092`. Advertising localhost to a remote client makes it connect to itself after successful bootstrap. DNS resolution, routing, firewall, TLS hostname verification and credentials must all work for advertised broker addresses.

## Incident runbook

| Symptom | Investigate first | Avoid |
| --- | --- | --- |
| All producers timeout | Metadata reachability, leaders, ISR, auth, broker load | Blindly lowering durability |
| One partition lags | Key distribution, poison event, slow side effect, assignment | Assuming more consumers fix a hot key |
| Rebalance loop | Poll duration, crashing members, duplicate static IDs, deployment churn | Increasing every timeout |
| Disk nearly full | Retention, active segments, compaction backlog, replication/recovery load | Deleting random Kafka log files |
| read_committed reader stalls | Open transactions and last stable offset | Treating log-end offset as visible data |
| Consumer duplicates | Commit timing, retries, group resets, business duplicate inputs | Claiming idempotent producer protects HTTP side effects |
| Broker restart loses local lab data | Container lifecycle and volume configuration | Assuming replication/volumes exist |

For every incident preserve timestamps, client IDs, topic-partitions, offsets, configuration changes and relevant logs. Establish the failure boundary before remediation.

## Recovery, upgrades and disaster planning

Gracefully stop one broker at a time only after checking replica health and capacity. Reassign partitions with throttles and monitor duration, network and disk. Test broker restart, zone loss, controller loss, full disk, expired credentials and downstream outage separately. A rolling restart is not proof of every failure mode.

Before upgrades, check supported source/target paths, Java requirements, client compatibility and release-specific metadata feature upgrade rules. Upgrade software and feature levels according to the official runbook; feature finalization can constrain downgrade options. Never assume every client must be upgraded simultaneously, or that every version combination is supported.

Define RPO (acceptable loss) and RTO (acceptable recovery time). Replication inside a region, remote mirroring, immutable archives and configuration backups address different failures. Rehearse restoring topic configurations, ACLs, schemas, connectors and consumer progress. Data without configuration and destination deduplication is not a complete recovery plan.

## Production readiness exercise

Document owners and SLOs for each topic and consumer. Record key semantics, retention, schema compatibility, partition growth policy and replay procedure. Load-test failover with representative payloads and side effects. Demonstrate that DLQ replay, credential rotation and offset recovery work, then record observed timings. The supplied lab does not provision this production environment.
