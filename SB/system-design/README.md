# System design: concepts, diagrams, and real-world use cases

System design turns product requirements into a system that remains correct, responsive, and operable under expected load and failures. The goal is to justify each component with a requirement and understand the cost it introduces.

This collection progresses from a single application to distributed systems. It targets developers who know HTTP, basic SQL, and application development. Java and Spring Boot experience helps but is not required.

## Study path

| Guide | What you will learn |
| --- | --- |
| [Foundations and request flow](01-FOUNDATIONS.md) | Requirements, sizing, latency, scaling, DNS, load balancing, APIs, and service boundaries |
| [Data and distributed systems](02-DATA-AND-DISTRIBUTED-SYSTEMS.md) | Indexes, transactions, replication, sharding, caching, consistency, CAP, queues, and event processing |
| [Reliability and production operation](03-RELIABILITY-AND-OPERATIONS.md) | Timeouts, retries, idempotency, outbox, sagas, overload, observability, security, and disaster recovery |
| [Worked system designs](04-REAL-WORLD-DESIGNS.md) | E-commerce checkout, real-time chat, and video streaming with architecture, APIs, storage, failure analysis, and scaling |
| [Practice and decision guide](05-PRACTICE.md) | Component selection, interview questions with answers, exercises, and a design review checklist |
| [TinyURL: end-to-end design](06-TINYURL-END-TO-END.md) | Short-code generation, API contracts, SQL schema, redirects, cache freshness, analytics, abuse protection, sharding, and failover |
| [WhatsApp-style messaging: end-to-end design](07-WHATSAPP-END-TO-END.md) | Device APIs, WebSocket protocol, encrypted delivery, mailbox schemas, offline sync, groups, media, receipts, calls, and regional recovery |

Read in order on the first pass. Then pick a worked design, draw it without looking, and explain what happens when each dependency fails.

For a complete product walkthrough, start with TinyURL for a read-heavy lookup service, then WhatsApp-style messaging for persistent connections, ordering, fan-out, and offline delivery. Both guides include component responsibilities, sizing assumptions, storage ownership, failure matrices, and implementation verification scenarios.

## How to read the diagrams

Diagrams use Mermaid. Open these Markdown files in a Mermaid-capable preview or repository viewer. Rectangles represent components or processing steps; cylinders represent persistent stores; arrow labels explain requests, events, or replication. Diagrams show logical responsibilities, not a prescribed number of machines. Some diagrams omit return arrows to keep the main flow readable.

```mermaid
flowchart LR
    U[User] -->|HTTPS request| A[Application]
    A -->|Read or write| D[(Database)]
    A -->|Return result| U
```

## Example conventions

- All traffic numbers, budgets, capacities, and retention periods are **hypothetical teaching assumptions**, not production measurements.
- Examples describe realistic product categories, not the private architectures of named companies.
- SQL and API fragments illustrate a design decision; they are not complete deployable applications.
- Start with the simplest design that meets the requirements. Add distribution when capacity, reliability, team ownership, or geographic requirements justify its cost.
- Official references are linked where implementation semantics matter. Version-specific behavior should be checked against the version you deploy.

## One design habit to keep

For every box, answer: **What requirement makes this necessary, what is its source of truth, what can fail, and how do we know the system recovered?**
