# Apache Kafka: architecture, real-time applications, and interview preparation

A guided collection for Java developers moving from fundamentals to production reasoning. Examples use **Java 17+, Maven, and Kafka 4.1.2** as a reproducible baseline, not a claim that 4.1 is the latest release. Official versioned documentation checked November 30, 2026.

| Guide | What you will learn |
| --- | --- |
| [Architecture](01-ARCHITECTURE.md) | Logs, partitions, brokers, KRaft, replication, storage, producer and consumer internals |
| [Delivery and application design](02-DELIVERY-AND-PATTERNS.md) | Ordering, transactions, idempotency, outbox, retries, DLQ, schemas, sagas |
| [Streams and integrations](03-STREAMS-AND-INTEGRATIONS.md) | Stateful processing, windows, joins, CDC, Connect, cross-region replication |
| [Production operations](04-PRODUCTION-OPERATIONS.md) | Sizing, tuning, security, monitoring, failures, recovery and upgrades |
| [Interview questions](05-INTERVIEW-QA.md) | Detailed answers and follow-ups across the complete learning path |
| [System design cases](06-SYSTEM-DESIGN-CASES.md) | Checkout, payments, fraud, IoT and audit pipelines |
| [Hands-on lab](examples/README.md) | Executable producer, manual consumer, transactional router, Streams counts and failure drills |
| [Sources](SOURCES.md) | Official Apache documentation and version boundaries |

## Suggested learning path

1. Trace one event through the architecture guide; explain every acknowledgement.
2. Run the lab and observe partitions, offsets, replay, and independent groups.
3. Explain the crash windows in the delivery guide before using transactions.
4. Work through the system designs and capacity calculations.
5. Answer the interview questions aloud, including every follow-up.

“Real-time” here means continuously processing arriving events with measurable latency; Kafka is not a hard real-time scheduler. The local single-node lab demonstrates APIs, not broker fault tolerance. Production topology and integrations described in the guides are design examples, not provisioned infrastructure.
