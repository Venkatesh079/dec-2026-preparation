# Runnable real-time order lab

## Prerequisites and boundaries

Java 17+, Maven 3.8+, Docker with Compose v2, and available host port 9092. Run all commands in this `examples` directory. Maven and Docker need network access on the first run. The examples use Kafka 4.1.2 explicitly; they do not require Spring Boot.

This is one combined KRaft broker/controller with plaintext on a loopback host port, RF=1 and no configured persistent volume. It is a disposable local lab. Removing/recreating the container loses its data. It cannot demonstrate replicated failover. Host Java clients use `localhost:9092`; container CLI clients use `kafka:19092`.

The event wire value is `eventId|customerId|amountCents`; the Kafka key is orderId. This is a constrained teaching format without escaping, registry or currency support. All amounts in a real application require currency semantics. The router's “approved” label means **schema-valid**, not payment authorization. No real payment or database write occurs.

## 1. Start and compile

```bash
docker compose up -d --wait
mvn test
mvn exec:java -Dexec.mainClass=tutorial.kafka.CreateTopics
```

`CreateTopics` creates four topics with three partitions and RF=1. Existing topics are accepted but their settings are not reconciled; use a fresh lab or inspect them if settings were changed.

## 2. Run the router (terminal A)

```bash
mvn exec:java -Dexec.mainClass=tutorial.kafka.TransactionalRouter
```

It writes schema-valid records to `approved-orders`, invalid records to `orders-dlq`, and atomically commits the consumed offsets. Headers contain original coordinates and validation errors. Failures terminate the process; restart it to recover from committed positions. A transaction left unresolved by failure can delay read_committed visibility until recovery/timeout.

For another simultaneous instance use a distinct stable identity:

```bash
TRANSACTIONAL_ID=orders-router-local-2 mvn exec:java -Dexec.mainClass=tutorial.kafka.TransactionalRouter
```

Both share group `orders-router`. Do not run two active instances with the same transactional ID.

## 3. Run Streams (terminal B)

```bash
mvn exec:java -Dexec.mainClass=tutorial.kafka.CustomerCounts
```

This counts valid order events by customer, with transactional state/output processing. Repeated business event IDs in distinct input records are still counted twice. Internal repartition/changelog topics appear after startup. Let Streams flush/commit before expecting every update; outputs are running updates, not necessarily one record per input.

## 4. Produce and observe (terminal C)

```bash
mvn exec:java -Dexec.mainClass=tutorial.kafka.OrderProducer -Dexec.args=12

docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:19092 --topic customer-counts --from-beginning --isolation-level read_committed --property print.key=true
```

With a fresh cluster and one 12-record producer run, each of customer-0, customer-1 and customer-2 eventually has count 4. Intermediate count values can vary because of caching. Stop only the console consumer with Ctrl-C when done. Further producer runs have new event IDs and increase counts.

## 5. Independent manual-commit audit group

```bash
mvn exec:java -Dexec.mainClass=tutorial.kafka.ManualConsumer -Dexec.args=audit-demo
```

It prints raw orders and commits after each successfully processed poll batch. Restart the same group: committed records are skipped. Start `audit-demo-2`: the new group reads retained history independently. A console print is not a durable exactly-once side effect. Crashing before commit can print the same records again.

## 6. Send invalid input and inspect DLQ

```bash
printf 'order-bad:not-an-order\n' | docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:19092 --topic orders --property parse.key=true --property key.separator=:

docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:19092 --topic orders-dlq --from-beginning --isolation-level read_committed --property print.key=true --property print.headers=true
```

Expected: `not-an-order` appears with source/error headers; customer counts do not increase for it. A null value is also invalid input for this append-event contract. Only validation failures are routed to DLQ; broker/transaction failures are surfaced to the operator.

## 7. Inspect partitions and offsets

```bash
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:19092 --describe --topic orders

docker compose exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:19092 --describe --group orders-router
```

For each partition compare current offset and log end. Restarting a group uses committed progress; earliest does not override it. Never compare offset values across partitions as a global order.

## 8. Failure and replay exercises

| Exercise | Expected evidence |
| --- | --- |
| Stop router, produce 12 more records | Source lag grows; restarting router drains it |
| Kill/restart router during load | No partially committed batch visible to read_committed readers; offsets and output recover together |
| Start audit with a new group | Retained source history appears again |
| Start 4 routers with unique transactional IDs | At most 3 have source partition assignments |
| Publish malformed input | DLQ header identifies source record; valid flow continues |
| Stop Streams, keep router running | Approved topic grows; Streams catches up and restores state |

The crash-timing experiment is nondeterministic at low volume: repeat with load and inspect read_committed output and source checkpoints. Unit tests do not prove these broker-backed guarantees. Broker outage on this RF=1 setup stops the entire cluster; use a separate three-broker environment to test ISR/failover behavior.

## 9. Cleanup

Stop all Java applications first. To stop the broker while retaining the current container writable layer use `docker compose stop`. To discard the disposable cluster:

```bash
docker compose down
```

Before starting a completely fresh cluster, remove the local `.state/customer-counts` directory as well. Local state from an old cluster must not be treated as valid state for a new cluster with the same application ID. For production state reset use the documented Kafka Streams reset procedure and coordinate input/output topics.

## Code map

| Class | Demonstrates |
| --- | --- |
| Config | Explicit serializers, acknowledgements, isolation and manual commits |
| CreateTopics | Admin API and explicit partition counts |
| OrderProducer | Keyed asynchronous sends and observed futures |
| ManualConsumer | Process-then-commit loop and wakeup shutdown |
| TransactionalRouter | Validation DLQ plus atomic output/source checkpoints |
| CustomerCounts | Rekey, repartition, stateful count and exactly_once_v2 |
| OrderTest | Poison-input validation, numeric overflow and tombstone cases |

Production extensions: inbox/outbox with a real database, structured schemas, per-service security, RF=3, deduplication, tracing and broker-backed integration tests. See the companion guides for the design and failure boundaries.
