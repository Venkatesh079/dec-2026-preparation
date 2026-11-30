# 4. Worked real-world system designs

[Collection](README.md) · Previous: [Reliability](03-RELIABILITY-AND-OPERATIONS.md) · Next: [Practice](05-PRACTICE.md)

These are illustrative architectures for realistic workloads. They do not claim to reproduce any particular company's implementation. Start with the requirements and follow each design through success, failure, and recovery.

## A. E-commerce checkout during a flash sale

### Requirements and scale

Customers browse products, buy available stock, pay once per purchase intent, and track orders. Product descriptions can be slightly stale; reservations must never make available stock negative. Payment timeouts must not cause duplicate charges.

Assume 10,000 catalog reads/s, 500 checkout submissions/s at peak, and an average of 2 items per checkout. That is approximately 1,000 inventory-row reservation attempts/s before retries; contention on a popular item matters more than the aggregate alone.

Start with one transactional order/inventory database and separately scaled API instances. The logical catalog and checkout responsibilities need not be separate deployments initially.

### Architecture

```mermaid
flowchart TB
    U[Web or mobile client] --> E[Edge and admission control]
    E --> C[Catalog API]
    C --> K[(Product cache)]
    C --> D[(Transactional database)]
    E --> O[Checkout API]
    O --> D
    D -->|Outbox relay| B[Durable broker]
    B --> W[Payment workflow worker]
    W --> P[Payment provider]
    W --> D
    B --> N[Notification worker]
    N --> M[Email or push provider]
```

The database is authoritative for orders and reservations. The cache accelerates browsing. Workers keep slow integrations outside short inventory transactions. Broker messages are triggers to inspect durable workflow state; a notification worker sends confirmation only for the appropriate committed state.

### APIs and minimal model

```text
POST /orders                    Idempotency-Key required
GET  /orders/{orderId}           Owner authorization required
POST /payment-webhooks          Provider signature and replay checks required

orders(id, customer_id, status, total_minor_units, currency, created_at)
order_items(order_id, product_id, quantity, unit_price_minor_units)
inventory(product_id, available, version)
reservations(id, order_id, product_id, quantity, state, expires_at)
payments(id, order_id, provider_key UNIQUE, provider_ref, status)
idempotency(customer_id, operation, key, request_hash, order_id, state)
outbox(event_id, aggregate_id, event_type, payload, created_at, published_at)
```

Use exact monetary representations and explicit currency rules. Persist the accepted price in the order. Recompute trusted totals server-side, including discounts, tax, and shipping according to the product's rules.

### Successful checkout

```mermaid
sequenceDiagram
    participant U as Customer
    participant A as Checkout API
    participant D as Database
    participant W as Workflow worker
    participant P as Payment provider
    U->>A: Submit order with idempotency key
    A->>D: Transaction: claim key, reserve stock, create pending order and outbox
    D-->>A: Commit
    A-->>U: Accepted with order ID and pending status
    D-->>W: Outbox event via relay and broker
    W->>P: Authorize with stable payment key
    P-->>W: Authorization success
    W->>D: Transaction: verify reservation, confirm order, write event
    U->>A: Read order status
    A-->>U: Confirmed
```

If reservation fails, roll back all reservations in the order. If the API loses its response after commit, the client retries with the same key and receives the existing order reference.

The simplified flow uses payment authorization. A business may capture funds at confirmation or shipment; that needs additional states, idempotent operations, and reconciliation. Authorization expiry is another deadline to manage.

### Failure analysis

| Failure | Required behavior |
| --- | --- |
| API dies after commit, before response | Same key resolves to existing order |
| Relay publishes an event twice | Worker deduplicates or safely resumes durable state |
| Provider response is lost | Mark outcome unknown; query provider or consume verified callback |
| Payment definitely declined | Release reservation once and cancel order |
| Reservation expires while payment is pending | Serialize expiry versus confirmation; resolve late authorization explicitly |
| Notification fails | Retry notification without repeating checkout |
| Worker dies mid-operation | Another worker resumes from durable state using the same provider key |

A reservation sweeper must not blindly release stock while confirmation is committing. Use a guarded state transition or row lock. If the expiry path wins, confirmation must fail and late payment authorization must be voided or otherwise compensated. Track unresolved cases for operators.

### Scale and tradeoffs

Cache product descriptions, but keep inventory authority in the reservation path. Add indexes for customer history and pending workflow scans. Use bounded worker concurrency to protect the provider and database. For a single popular SKU, enforce admission control or a waiting room; adding application replicas cannot remove the row's serialization requirement.

Shard only when measured write capacity requires it. Sharding by customer can scatter inventory updates across shards and removes the simple local transaction. A dedicated inventory authority and saga may then be needed.

**Signals:** reservation conflict rate, accepted-to-confirmed latency, oldest pending payment, outbox age, and duplicate-attempt rate. Test crashes at every point between database commits and external calls.

**Where this design applies:** retail checkout, ticket booking, hotel room allocation, and limited-capacity class enrollment, with domain-specific reservation and refund rules.

## B. Real-time chat with offline delivery

### Requirements and scale

Support direct/group messages, offline catch-up, per-conversation ordering, reconnects, and delivery receipts. Define whether “sent” means accepted by a gateway, durably stored, delivered to a device, or read by a person; these are different states.

Assume 100,000 concurrent connections and 5,000 messages/s at peak. If an instance sustains 10,000 connections under representative load, ten instances are only the theoretical connection minimum. Add headroom and failure capacity, then validate message throughput, memory, TLS cost, and fan-out separately.

At 500 bytes per stored message, 5,000 messages/s sustained for a day would produce about 216 GB of raw message data. Peak is not necessarily sustained; actual daily volume must use the traffic curve. Attachments and replication add substantial storage.

### Architecture

```mermaid
flowchart TB
    A[Device A] <-->|WebSocket| G1[Connection gateway]
    B[Device B] <-->|WebSocket| G2[Connection gateway]
    G1 --> I[Message ingress and authorization]
    I --> S[Conversation owner or partition]
    S --> D[(Durable message history and outbox)]
    D -->|Publish committed messages| Q[Delivery stream]
    Q --> R[Delivery router]
    R --> P[(Ephemeral presence registry)]
    R --> G2
    R --> N[Offline push service]
    B --> H[History API]
    H --> D
```

Gateways own live connections, not message truth. Presence may be stale and is an optimization. Offline recipients can retrieve durable history even if push notification delivery fails.

### Protocol and storage

```text
Client send:
{ conversationId, clientMessageId, body }

Server persisted acknowledgment:
{ clientMessageId, messageId, conversationSequence }

GET /conversations/{id}/messages?afterSequence=1042&limit=100

messages(conversation_id, sequence, message_id, sender_id,
         client_message_id, body, created_at)
UNIQUE(conversation_id, sequence)
UNIQUE(conversation_id, sender_id, client_message_id)

membership(conversation_id, user_id, role, membership_state)
read_positions(conversation_id, user_id, last_read_sequence)
```

Authorize conversation membership on send and history retrieval. Decide how removals and history visibility interact. Partition history by conversation plus a time/size bucket if unbounded conversations would exceed partition limits.

### Ordering and reconnect

Route one conversation's writes through an authoritative sequencer or equivalent serialization mechanism. Fence previous owners during ownership changes. Assign and persist sequence numbers as part of a safe write protocol; timestamps alone do not establish order.

```mermaid
sequenceDiagram
    participant A as Sender
    participant S as Message service
    participant D as Durable history
    participant B as Recipient
    A->>S: Send clientMessageId=abc
    S->>D: Persist once, assign conversation sequence
    D-->>S: Commit message 1043
    S-->>A: Persisted acknowledgment 1043
    S-->>B: Deliver 1043
    B-->>S: Device delivery acknowledgment
    B->>S: Reconnect after last contiguous sequence 1042
    S->>D: Fetch sequence greater than 1042
    D-->>S: 1043 and later
    S-->>B: Catch-up batch
```

If the sender did not receive its acknowledgment, it retries `clientMessageId=abc`. The uniqueness constraint returns the existing message rather than creating another. Clients also deduplicate delivered message IDs.

The stored message plus outbox is committed before acknowledging persistence. Otherwise a crash between acknowledgment and durable storage can lose a supposedly sent message. Delivery is at least once across reconnects; client reconciliation creates a consistent user experience.

### Failure analysis and scaling

A dead gateway causes reconnects. Spread reconnection attempts with backoff/jitter to avoid a surge. A slow receiver gets a bounded output buffer; disconnect and catch up from history instead of buffering without limit.

Presence heartbeats expire with TTLs, so a user can briefly appear online after disconnection. This should not affect message durability. A push notification is a hint to fetch; it is not the message store.

Small group fan-out can deliver to each member directly. Huge groups can overwhelm per-recipient writes; consider shared conversation history plus online fan-out and per-user cursors. This changes read cost and notification behavior. One global sequencer would unnecessarily couple all conversations.

**Signals:** persist acknowledgment latency, delivery lag, reconnect rate, live connections, output-buffer pressure, and hot-conversation throughput.

**Where this design applies:** team chat, customer-support messaging, multiplayer lobbies, and collaborative activity streams. End-to-end encryption adds device key distribution, encrypted attachment handling, and limits on server-side search/moderation; it requires a separate protocol design.

## C. Video upload and adaptive streaming

### Requirements and sizing

Creators upload large videos. Processing produces multiple resolutions. Viewers start playback quickly and switch quality as bandwidth changes. A failed worker should not corrupt a published video.

Assume 100,000 simultaneous viewers at an average delivered bitrate of 3 Mb/s. Payload egress is about 300 Gb/s. This points toward CDN delivery rather than routing video bytes through ordinary application servers.

A ten-minute video at 3 Mb/s is approximately 225 MB for that rendition, ignoring overhead. Total storage is the source plus every encoded rendition, audio track, thumbnail, manifest, and retained version. Use measured codec/quality results rather than multiplying by a guessed constant.

### Architecture

```mermaid
flowchart TB
    C[Creator] --> A[Upload API]
    A --> D[(Video metadata)]
    A -->|Scoped upload authorization| C
    C -->|Direct multipart upload| O[(Private source storage)]
    O --> V[Validate upload and ownership]
    V --> Q[Encoding job queue]
    Q --> W[Transcoding workers]
    W --> R[(Versioned renditions and manifests)]
    W --> D
    U[Viewer] --> P[Playback authorization API]
    P --> D
    P -->|Authorized playback reference| U
    U --> CDN[CDN edge]
    CDN -->|Cache miss| R
```

The upload API authorizes and tracks an upload; direct upload keeps large bytes away from API servers. The processing queue absorbs bursts. Workers can scale according to job age and resource requirements. The CDN handles high-volume reads.

### API, model, and state machine

```text
POST /videos/uploads           Create owned upload session
POST /videos/{id}/complete     Verify uploaded object and schedule processing
GET  /videos/{id}              Read processing status and metadata
GET  /videos/{id}/playback     Authorize playback

videos(id, owner_id, state, source_object_key, current_version, duration)
encoding_jobs(id, video_id, source_version, profile, state, attempt)
renditions(video_id, version, profile, object_prefix, checksum, state)
```

```mermaid
stateDiagram-v2
    [*] --> Uploading
    Uploading --> Validating: Upload completed
    Validating --> Processing: Accepted source
    Validating --> Rejected: Invalid source
    Processing --> Ready: Required outputs verified and published
    Processing --> Failed: Retry policy exhausted
    Failed --> Processing: Authorized retry
    Ready --> Deleted: Owner deletion
```

Treat object notifications as potentially duplicated or delayed. Deduplicate jobs by source version and encoding profile. A worker writes to an attempt-specific prefix, verifies outputs, and performs a guarded metadata update to publish the completed version. A stale worker must not replace a newer version.

### Why adaptive streaming uses segments

An adaptive stream offers several bitrate renditions and a manifest describing playable segments. The player requests segments and can choose a different rendition as network conditions change.

```mermaid
flowchart LR
    M[Playback manifest] --> L[Low bitrate segments]
    M --> H[Medium bitrate segments]
    M --> X[High bitrate segments]
    L --> P[Player selects next segment]
    H --> P
    X --> P
```

Shorter segments can improve switching responsiveness but increase request and packaging overhead. Renditions need compatible segment boundaries for seamless switching. CDN-friendly immutable paths let a new version publish without overwriting an old cached segment.

Keep incomplete assets private and unpublished. A manifest referencing missing segments causes playback failures even if the metadata says “ready.” Publication is a coordinated visibility decision, not simply the last worker finishing.

### Failure analysis and tradeoffs

| Failure | Handling |
| --- | --- |
| Upload interrupted | Resume multipart upload; expire abandoned sessions and parts |
| Malicious or malformed upload | Validate, restrict resources, isolate processing, reject safely |
| Worker crashes | Retry durable job; ignore incomplete attempt output |
| Same event arrives twice | Deduplicate job identity and guard publication |
| CDN miss surge | Origin protection, caching, and controlled rollout/warming where justified |
| Creator deletes video | Revoke playback access and remove derived objects under retention policy |

Signed playback references and private origins help control access. If access must be revoked promptly, account for CDN cache lifetime and token validation; deleting a database row does not erase already cached public bytes.

Encoding every possible quality improves coverage but increases cost. Encode an initial supported ladder, then expand based on device needs and viewing patterns. Define whether processing must finish every rendition before publication or whether carefully controlled partial availability is allowed.

**Signals:** upload completion rate, encoding queue age, processing time by duration/profile, playback start time, rebuffer ratio, CDN hit ratio, and origin egress.

**Where this design applies:** course platforms, social video, recorded webinars, and internal media libraries. Live streaming adds ingest continuity, real-time latency budgets, and different buffering/recovery tradeoffs.
