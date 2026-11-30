# Verification record

November 30, 2026.

- Maven compilation and JUnit tests: **passed**, Java 21 compiling with Java 17 release target; Kafka client/Streams dependencies pinned to 4.1.2.
- Tests: 2 passed, covering valid integer money parsing and rejection of malformed, missing-field, nonpositive, overflow and tombstone input.
- Docker Compose configuration validation: **passed** (`docker compose config --quiet`).
- Local Markdown link check: **passed** throughout the collection.
- Live Kafka flow, transactional crash recovery, Streams restoration and consumer group exercises: **not run**. Docker daemon was unavailable on this host.

The host's normal Maven settings pointed at an unreachable corporate artifact mirror. Verification used a temporary Maven settings file directing dependency downloads to Maven Central and a temporary repository cache. User Maven configuration was not changed. On a host with a functioning repository configuration, run `mvn test` normally.

Successful compilation and unit tests establish API compatibility and input validation; they do not establish broker-side transaction, replication or failure behavior. Follow the exercises in README.md with Docker running to validate those boundaries.
