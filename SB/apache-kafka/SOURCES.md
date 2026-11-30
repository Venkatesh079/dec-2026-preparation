# Official references and version scope

Checked November 30, 2026. Examples deliberately pin Kafka clients, Streams and the Docker image to **4.1.2**. The Apache site lists newer documentation branches; this collection does not claim to cover every newer feature. Share groups are preview in 4.1 and are discussed separately from the runnable traditional-consumer lab.

| Subject | Primary reference |
| --- | --- |
| Architecture and guarantees | [Design](https://kafka.apache.org/41/design/design/) |
| Docker image | [Docker guide](https://kafka.apache.org/41/getting-started/docker/) |
| Controller roles | [KRaft](https://kafka.apache.org/41/operations/kraft/) |
| Producer configuration | [Producer settings](https://kafka.apache.org/41/configuration/producer-configs/) |
| Transactions and futures | [KafkaProducer API](https://kafka.apache.org/41/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html) |
| Polling and offsets | [KafkaConsumer API](https://downloads.apache.org/kafka/4.1.2/javadoc/org/apache/kafka/clients/consumer/KafkaConsumer.html) |
| Consumer configuration | [Consumer settings](https://kafka.apache.org/41/configuration/consumer-configs/) |
| Retention and compaction | [Topic settings](https://kafka.apache.org/41/configuration/topic-configs/) |
| Stream processing | [Streams concepts](https://kafka.apache.org/41/streams/core-concepts/) |
| Integration runtime | [Connect overview](https://kafka.apache.org/41/kafka-connect/overview/) |
| Access protection | [Security](https://kafka.apache.org/41/security/) |
| Operational metrics | [Monitoring](https://kafka.apache.org/41/operations/monitoring/) |

Capacity numbers, architecture cases and operational exercises are educational assumptions, not Kafka benchmark results. Outbox, inbox, sagas, schema registry, database integrations and payment adapters are explanatory designs. They are not deployed by the lab. Kafka client versions, broker versions, group protocols and connector implementations can change support boundaries; consult the documentation for your actual deployment before applying configurations.
