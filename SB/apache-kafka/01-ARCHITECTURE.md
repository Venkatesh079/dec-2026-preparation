# Kafka architecture from event to durable log

## 1. The central abstraction

Kafka stores ordered sequences of records in partitioned logs. A record has a key, value, timestamp, headers, partition, and an offset assigned within that partition. Topics name streams; partitions provide ordering boundaries and units of placement and parallelism. Consumers track their own progress, so reading a record does not remove it.

For an order, choose `orderId` as the key when lifecycle order matters. A customer analytics stream may instead need `customerId`. One key choice cannot optimize every access pattern; derive another topic when a different ordering or grouping is needed.

```mermaid
flowchart LR
    API[Order service] --> P[Producer: serialize, partition, batch]
    P --> B1[Broker 1: partition 0 leader]
    B1 --> B2[Broker 2: partition 0 follower]
    B1 --> B3[Broker 3: partition 0 follower]
    B1 --> PAY[Payments consumer group]
    B1 --> AUD[Audit consumer group]
    PAY --> OUT[Payment results topic]
    C[KRaft controller quorum] -. metadata and leadership .-> B1
    C -. metadata and leadership .-> B2
    C -. metadata and leadership .-> B3
```

The picture shows one partition's replicas; each broker normally leads some partitions and follows others. Followers replicate from leaders. Applications bootstrap through a few addresses, receive metadata, and connect to the brokers responsible for their partitions. A bootstrap server is not a proxy for all traffic.

## 2. Data plane and control plane

Brokers serve produce and fetch requests and maintain partition logs. KRaft controllers maintain cluster metadata in a replicated metadata log: broker registrations, topic definitions, assignments and leadership changes. One active controller coordinates metadata decisions; quorum consensus protects this metadata history. Controllers do not route every event through the metadata log.

Use an odd controller quorum, commonly three dedicated controllers, across failure domains. A three-voter majority needs two voters; losing two prevents metadata progress. Data-partition availability is a separate question: it depends on leaders, replicas, ISR and write requirements. Existing traffic may continue during some controller outages, but the cluster cannot reliably perform required elections and changes without quorum.

Kafka 4.x uses KRaft. ZooKeeper material belongs to legacy deployments and migration planning. Combined broker/controller processes reduce local setup effort; separate roles give production resource and failure isolation. [KRaft documentation](https://kafka.apache.org/41/operations/kraft/).

## 3. Topic and partition anatomy

Imagine `orders` has three partitions:

```text
p0: offset 0=A-created, 1=A-paid, 2=D-created
p1: offset 0=B-created, 1=B-cancelled
p2: offset 0=C-created
```

Offset 1 in p0 has no ordering relationship with offset 1 in p1. Even timestamps are not a universal ordering mechanism: producer clocks can differ and old events can arrive late. If two producers publish the same order concurrently, Kafka preserves append order, which may differ from business version order. Include an aggregate version to detect stale updates.

A partition contains segment files. An active segment receives new appends; older segments can be deleted or cleaned. Sparse offset and time indexes accelerate positioning without indexing every record. Sequential I/O, the OS page cache, batching and efficient network transfer explain much of Kafka's throughput; “Kafka stores everything in RAM” is incorrect.

## 4. Replication and write acknowledgement

Replication factor (RF) is the number of replicas of a partition. ISR is the subset considered sufficiently caught up to participate under the replication protocol. `acks=all` waits for the current ISR's required replication acknowledgement; it does not mean every configured replica is currently healthy. `min.insync.replicas` establishes the minimum ISR size needed for writes using all acknowledgements.

A production starting point is RF=3, min ISR=2, acks=all, with replicas across three zones. After one replica fails, two in-sync replicas can continue. After another falls out of ISR, writes fail instead of deliberately weakening the durability policy. A failed request can have an ambiguous outcome: the append may have happened before the timeout. The application needs safe retries.

Leader epoch information helps identify changes in leadership and reconcile divergent log tails. The high watermark bounds replication-committed data; a transactional reader additionally observes the last stable offset boundary. Replication is not a backup: accidental topic deletion can be propagated to all replicas.

Unclean leader election may elect a stale replica and lose acknowledged history. Availability-versus-loss policy must be explicit. Do not confuse controller quorum majority with the partition's ISR protocol. [Apache design reference](https://kafka.apache.org/41/design/design/).

## 5. Producer internals

The application serializes key and value, chooses a partition, adds the record to a per-partition accumulator, and lets the sender transmit batches. Keyed records normally use deterministic key hashing; unkeyed records use batching-oriented partition selection rather than a promise of business order.

`batch.size` is a byte target; `linger.ms` gives a short batching opportunity. Compression operates on batches, so realistic traffic and payloads matter when benchmarking. `buffer.memory` bounds producer buffering; when metadata or capacity is unavailable, `send` can block up to `max.block.ms` even though delivery is asynchronous. Always observe the future or callback.

`delivery.timeout.ms` limits delivery attempts as a whole; `request.timeout.ms` governs individual request waiting. Idempotence prevents duplicate appends caused by supported producer retries using producer identity and sequences. It does not detect the same business event published again after a new application request. Keep event IDs. [Producer settings](https://kafka.apache.org/41/configuration/producer-configs/).

## 6. Consumer internals and groups

A consumer fetches batches and `poll()` returns records to the application. Position is where that consumer will fetch next. Committed offset is a recovery checkpoint stored for the group. Commit **last processed offset + 1**, not the last processed offset itself.

Within a traditional consumer group, one partition is assigned to at most one active member at a time. Different groups read independently. Three partitions can actively feed at most three members in one such group; a fourth member waits. One consumer can own many partitions. This constraint is about traditional groups, not share groups.

The group coordinator manages group membership and offsets. Rebalances happen when membership or subscriptions/partition topology change. Long processing can violate `max.poll.interval.ms` even with functioning heartbeats. Handle revocation deliberately and stop work on revoked partitions. The Kafka consumer is not thread-safe; `wakeup()` is the standard cross-thread interruption mechanism. Worker pools need per-partition completion tracking to avoid committing beyond unfinished records.

`auto.offset.reset=earliest` applies when no valid committed position exists. It does not rewind an established group on every restart. Classic and newer consumer group protocols have different assignor and heartbeat configuration ownership; do not copy properties between them blindly. [Consumer settings](https://kafka.apache.org/41/configuration/consumer-configs/).

## 7. Retention and compaction

Delete retention removes eligible old segments based on time/size independently of whether consumers read them. A stopped consumer can fall behind retention and lose access to history. Plan retention from maximum outage plus catch-up time.

Compaction eventually retains the latest value per key within its cleaning rules. It is asynchronous and does not turn the log into an immediate unique-key map. Null-valued records are tombstones; their retention matters for consumers rebuilding state. With `compact,delete`, old data can also expire, so do not promise a permanent latest-value catalog. [Topic configuration](https://kafka.apache.org/41/configuration/topic-configs/).

## 8. End-to-end trace exercise

Order service sends event E with key O17. Metadata routes it to p1's leader; the leader appends it and replication proceeds. The producer gets an acknowledgement. Payments polls E, executes its side effect, and commits offset+1. Audit uses a different group and reads E at its own pace.

Now crash payments after the side effect but before commit. E is delivered again. Kafka has behaved correctly; the payment adapter needs an idempotency key. Change the crash point to commit-before-side-effect and E can be skipped after restart. This is the reason commit timing belongs in architecture discussions.
