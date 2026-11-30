# WhatsApp-style messaging: end-to-end system design

[Study collection](README.md) · Companion: [TinyURL](06-TINYURL-END-TO-END.md)

This is an educational design for a WhatsApp-like product. APIs, schemas, topology, limits, and traffic figures are proposed examples, not WhatsApp internals or production measurements. Meta's [published multi-device explanation](https://engineering.fb.com/2021/07/14/security/whatsapp-multi-device/) provides historical context for per-device identities and independent device connections; it does not validate the proposed database or delivery architecture below.

## 1. Scope and correctness requirements

Build one-to-one messaging, small/medium groups, multiple linked devices, offline delivery, encrypted attachments, delivery/read receipts, and approximate presence. Include an extension for calls and status stories, but prioritize the message lifecycle.

**User-visible promises:**

- A persisted acknowledgment means the server durably accepted the encrypted message and recipient-delivery work under the declared replication policy.
- Repeating one logical send does not create another logical message.
- Live delivery may repeat; devices deduplicate by message ID.
- A device can catch up while encrypted envelopes remain within retention.
- Per-conversation server acceptance order is defined; it is not a global order or a proof of causality.
- The server cannot decrypt message content in the intended end-to-end encrypted model.
- Presence, typing, push notifications, and receipts are separate from message durability.

Use an illustrative 30-day maximum retention for undelivered envelopes, with earlier deletion after acknowledgment plus a short recovery grace period. Long-term history lives on authorized devices and optional end-to-end encrypted backups. This design does **not** promise arbitrary server-side retrieval after retention expires.

## 2. Workload estimates

Assume 50 million daily active users, 40 logical messages/user/day, 5 million concurrent device connections, and a 10× peak factor:

```text
Logical messages/day = 50 million × 40 = 2 billion
Average ingress      = 2 billion / 86,400 ≈ 23,148 messages/s
Assumed peak ingress ≈ 231,480 messages/s
```

These numbers count sends once, not once per group member or device. If each send averages four destination-device envelopes across group recipients and sender companion devices, peak envelope processing is about 926,000/s. Real group-size and device-count distributions are essential; a mean hides expensive groups.

At 1 KB/envelope, the sustained daily raw envelope volume is approximately 8 TB before indexes, logs, and replication. Thirty days would be 240 TB if nothing were acknowledged and deleted—a worst-case retention illustration, not the expected live footprint. Three copies imply about 720 TB before overhead in that scenario.

At a hypothetical 50,000 connections per gateway under representative load, 5 million connections need at least 100 gateways for connection count alone. Add failure headroom and independently validate encryption transport CPU, file descriptors, memory, heartbeat traffic, and message fan-out. A 30-second heartbeat interval across 5 million devices is about 167,000 heartbeats/s, excluding replies.

Attachments and calls dominate bandwidth and must be sized separately. A ten-megabyte image is not “just another one-kilobyte message.”

## 3. End-to-end component architecture

```mermaid
flowchart TB
    A[Sender device with local encrypted DB] <-->|TLS WebSocket| G1[Connection gateway pool]
    B[Recipient devices with local encrypted DB] <-->|TLS WebSocket| G2[Connection gateway pool]
    A --> H[HTTPS API gateway]
    B --> H
    H --> AUTH[Account and device identity]
    H --> KEYS[Public key and prekey service]
    H --> GROUP[Conversation and membership service]
    G1 --> IN[Message ingress and authorization]
    IN --> OWN[Conversation owner routing]
    OWN --> CORE[Message shard leader]
    CORE --> STORE[(Replicated ciphertext and outbox store)]
    STORE --> RELAY[Outbox relay]
    RELAY --> LOG[Partitioned delivery stream]
    LOG --> FAN[Delivery fan-out workers]
    FAN --> MAIL[(Durable per-device mailbox)]
    MAIL --> ROUTE[Online delivery router]
    ROUTE --> PRES[(Ephemeral session registry)]
    ROUTE --> G2
    ROUTE --> PUSH[APNs or FCM push adapter]
    H --> SYNC[Mailbox sync API]
    SYNC --> MAIL
    H --> MEDIA[Media authorization API]
    MEDIA --> OBJ[(Private encrypted object storage)]
    B --> CDN[Authorized media CDN]
    CDN --> OBJ
```

| Component               | Owns or does                                              | Must not be mistaken for                        |
| ----------------------- | --------------------------------------------------------- | ----------------------------------------------- |
| Client local DB         | Decrypted history, pending sends, durable receive cursor  | A disposable UI cache                           |
| Connection gateway      | Authenticated live sockets and bounded send buffers       | Durable message storage                         |
| Identity/device service | Verified accounts, device enrollment and revocation       | Proof that a phone number is permanently owned  |
| Public-key service      | Device public keys and one-time prekeys                   | Storage for device private keys                 |
| Membership service      | Conversation membership, roles, epochs                    | A stale cache as final authorization authority  |
| Message shard leader    | Serialize accepted sends, deduplicate, persist ciphertext | A global sequencer for the entire product       |
| Delivery stream         | Replayable trigger for fan-out                            | Sole long-term user history                     |
| Mailbox                 | Pending delivery references for each device               | An ephemeral socket queue                       |
| Session registry        | Device-to-gateway hints with TTL                          | Evidence that a device received a message       |
| Push adapter            | Wake-up hints for offline/background devices              | Guaranteed message delivery                     |
| Media storage/CDN       | Encrypted attachment bytes                                | Plaintext message search or scanning capability |

At modest scale, identity, membership, and ingress can be modules in one deployment. The diagram separates responsibilities so ownership and failure behavior are clear.

## 4. Client connections and authentication

Use HTTPS for account/device setup, key retrieval, sync, and media authorization. Use TLS WebSocket for real-time bidirectional messages and receipts. The [WebSocket protocol](https://www.rfc-editor.org/rfc/rfc6455.html) defines framing and Ping/Pong control frames; durable acknowledgments and reconnect synchronization remain application responsibilities.

The client authenticates the connection with a short-lived device-scoped credential. Avoid long-lived tokens in URLs, which may appear in logs. For browser clients, validate the WebSocket Origin and use an appropriate secure authentication handshake; native clients still need device authentication.

After authentication, register `(user_id, device_id) → (gateway_id, connection_generation, lease_expiry)`. Gateways refresh their leases. Deleting a stale connection must compare its generation so an old disconnect event does not remove a newer session.

An established connection stays on its gateway. On failure, the client may reconnect anywhere and resume from durable state. Use exponential backoff with jitter, stagger heartbeats, and drain connections gradually during deployments. Load-balancer idle timeouts must align with keepalive behavior.

**Phone verification:** rate-limit OTP creation and attempts by account, destination, IP/risk signals, and provider budget. OTP verification alone does not defend against SIM swaps. Device linking should require explicit approval from an already trusted device or a carefully defined account-recovery process.

## 5. API and message protocol

All endpoints below belong to this proposed system; they are not official WhatsApp APIs.

| Endpoint                                 | Purpose                                | Critical constraints                            |
| ---------------------------------------- | -------------------------------------- | ----------------------------------------------- |
| `POST /v1/auth/challenges`             | Request account-verification challenge | Abuse limits and non-enumerating responses      |
| `POST /v1/auth/verify`                 | Complete verification                  | Attempt limits, expiry, session binding         |
| `POST /v1/devices`                     | Link a device                          | Trusted-device approval and key binding         |
| `DELETE /v1/devices/{id}`              | Revoke a device                        | Revoke credentials and future fan-out           |
| `GET /v1/users/{id}/device-bundle`     | Retrieve public device keys            | Auth, discovery policy, anti-scraping limits    |
| `POST /v1/conversations`               | Create direct chat or group            | Idempotency and membership policy               |
| `PATCH /v1/conversations/{id}/members` | Change group membership                | Role checks and expected membership epoch       |
| `GET /v1/sync?cursor=...&limit=100`    | Fetch pending device envelopes         | Device-scoped cursor; bounded batches           |
| `POST /v1/media/uploads`               | Authorize encrypted media upload       | Quotas, declared size, ownership                |
| `POST /v1/media/{id}/complete`         | Finalize uploaded object               | Verify object and ciphertext integrity metadata |

### Send frame

```json
{
  "type": "message.send",
  "protocolVersion": 1,
  "conversationId": "c-72",
  "clientMessageId": "sender-device-uuid-00042",
  "membershipEpoch": 19,
  "deviceListVersion": 8,
  "envelopes": [
    {
      "recipientDeviceId": "device-b1",
      "keyId": "public-key-version-7",
      "ciphertext": "<base64 opaque bytes>"
    }
  ]
}
```

This is a shortened example with one destination; a real multi-device send may include several recipient and sender companion envelopes. The authenticated connection establishes the sender device. Enforce message/envelope size, recipient count, membership epoch, allowed device targets, and quotas before persistence.

### Acknowledgment and errors

```json
{
  "type": "message.persisted",
  "clientMessageId": "sender-device-uuid-00042",
  "messageId": "m-9851",
  "conversationSequence": 1043
}
```

```json
{
  "type": "message.error",
  "clientMessageId": "sender-device-uuid-00042",
  "code": "MEMBERSHIP_CHANGED",
  "retryable": true,
  "currentEpoch": 20
}
```

A membership/key-list change may require the client to fetch new public keys and re-encrypt before retrying. It is not safe to replay an old recipient set unchanged. Other application errors include `NOT_A_MEMBER`, `DEVICE_REVOKED`, `PAYLOAD_TOO_LARGE`, and `RATE_LIMITED` with retry guidance. These are proposed protocol codes.

For a previously accepted message ID, return the original result only if the retry matches the stored request digest. A client must not reuse a logical operation ID for different content or a different recipient set after acceptance.

## 6. Database model, indexes, and partitioning

Use relational storage for accounts/devices and group metadata initially. At scale, use a partition-oriented store for ciphertext and mailboxes if its conditional-write/transaction capabilities meet the required atomicity. Naming a NoSQL product does not by itself solve cross-record consistency.

| Logical table       | Key/index                                                  | Important fields                                                      |
| ------------------- | ---------------------------------------------------------- | --------------------------------------------------------------------- |
| `users`           | `user_id`; protected unique login identity               | Account state, creation time                                          |
| `devices`         | `(user_id, device_id)`                                   | Public identity key, enrollment version, revoked flag                 |
| `prekeys`         | `(device_id, key_id)`                                    | Public prekey, consumption state                                      |
| `conversations`   | `conversation_id`                                        | Type, current membership epoch, owner partition                       |
| `memberships`     | `(conversation_id, user_id, joined_epoch)`               | Role, joined/left epoch                                               |
| `messages`        | `(conversation_id, sequence_bucket, sequence)`           | Message ID, sender, ciphertext envelope references, epoch             |
| `send_dedup`      | `(conversation_id, sender_device_id, client_message_id)` | Request digest, original message ID and sequence                      |
| `delivery_outbox` | `(conversation_partition, event_id)`                     | Message reference, membership snapshot/epoch, progress                |
| `device_mailbox`  | `(device_id, mailbox_bucket, mailbox_sequence)`          | Envelope reference, message ID, expiry                                |
| `fanout_dedup`    | `(device_id, message_id)`                                | Assigned mailbox sequence                                             |
| `device_cursors`  | `device_id`                                              | Last contiguous acknowledged mailbox position                         |
| `receipt_state`   | `(conversation_id, user_id, device_id)`                  | Monotonic delivered/read position or explicit message acknowledgments |
| `media`           | `media_id`                                               | Owner, ciphertext object key, size, state, expiry                     |

**Three different sequences:** conversation sequence orders accepted conversation events; mailbox sequence orders delivery work for one device; client message ID identifies the sender's retryable operation. They are not interchangeable.

Shard message ownership by conversation hash. Bucket long histories/mailboxes to avoid unbounded partitions. Hash device IDs for mailbox placement. A very large active group remains a potential hot conversation; adding unrelated shards does not eliminate its ordering bottleneck.

**Atomic acceptance invariant:** the dedup record, conversation sequence assignment, encrypted message, and outbox record must commit together in one transactional partition or replicated state-machine command. If the selected store cannot do that, change the storage protocol; do not pretend four independent writes are atomic.

**Atomic mailbox invariant:** appending a delivery and recording its `(device_id, message_id)` dedup result must be atomic in the device partition. Sequence allocation must not leave unexplained permanent cursor gaps; represent skipped/tombstoned entries or use a protocol that explicitly identifies resolved positions.

The server retains encrypted material only under its declared delivery policy. The server's operational acceptance order and device mailboxes are authoritative for pending transport, while the device database is authoritative for that device's retained readable history.

## 7. One-to-one message lifecycle

```mermaid
sequenceDiagram
    participant A as Alice device
    participant K as Public key service
    participant G as Gateway and ingress
    participant S as Conversation shard
    participant F as Fan-out worker
    participant M as Bob device mailbox
    participant B as Bob device
    A->>K: Get authorized recipient device bundle
    K-->>A: Device public keys and version
    A->>A: Encrypt locally and save pending send
    A->>G: Send with stable clientMessageId
    G->>S: Authenticate, authorize, route
    S->>S: Atomic dedup, sequence, ciphertext, outbox commit
    S-->>A: Persisted acknowledgment via gateway
    S-->>F: Outbox event via delivery stream
    F->>M: Idempotent append per recipient device
    M-->>B: Deliver through current gateway or sync
    B->>B: Dedup, decrypt, commit local message and cursor
    B->>M: Acknowledge contiguous durable receipt
    B-->>A: Delivery receipt through durable protocol
```

A send starts in Alice's local pending queue. If the network fails before acknowledgment, she retries the same operation identity. If the server committed it, the dedup result returns the original message. If it never committed, the retry can safely create it.

Bob must commit his local message and receive cursor together before acknowledging durable receipt. A socket write succeeding on the server only shows bytes entered the transport path, not that Bob's application durably received or read them.

Delivery receipts also need durable/idempotent handling if promised reliably. They can be coalesced where their semantics are monotonic. Typing indicators can be ephemeral and dropped under load.

### User-visible states

```mermaid
stateDiagram-v2
    [*] --> PendingLocal
    PendingLocal --> ServerPersisted: Durable server acknowledgment
    PendingLocal --> Failed: Permanent rejection
    ServerPersisted --> Delivered: Recipient device durable acknowledgment
    Delivered --> Read: Authorized read receipt
```

There can be multiple device/user receipt states behind one icon. This design defines one-to-one “delivered” as at least one currently targeted recipient device durably receiving the message; “read” follows the recipient's privacy settings. A group UI needs a per-member breakdown or an explicitly defined aggregate. “Read” does not prove human comprehension.

## 8. Offline sync, replay, and retention

```mermaid
sequenceDiagram
    participant B as Offline recipient device
    participant S as Sync API
    participant M as Durable mailbox
    participant L as Device local database
    B->>S: Reconnect with device credential and cursor 900
    S->>M: Fetch bounded entries after 900
    M-->>S: Entries 901 through 950
    S-->>B: Encrypted batch and continuation
    B->>L: Atomic persist/dedup batch and advance cursor
    B->>S: Acknowledge through 950
    S->>M: Advance durable acknowledgment and schedule retention cleanup
```

Live delivery and sync may overlap. Deduplicate by message/envelope identity on the device and advance only a contiguous resolved mailbox cursor. Receiving entry 950 does not prove entries 901–949 were received.

Avoid a catch-up/subscription race: a durable mailbox cursor is the source of truth, while live notifications mean “new work may exist.” The client can always resume reads from its committed cursor; it does not rely on a one-time live event.

If a cursor is older than retention, return an explicit `RESET_REQUIRED` or gap response. Recover existing history from trusted devices or an encrypted backup if available. Never silently tell the client it is fully synchronized when messages have expired.

Keep message dedup identities for the declared retry window even after envelope bytes are removed, or an old replay can recreate a logical message. Communicate the retry/retention limit to clients. Backup restoration must reconcile cursors and dedup state; a restored server must not falsely acknowledge delivery positions it no longer has.

## 9. Caching, presence, and invalidation

| Cached item          | Example key                    | Policy                                    | Failure behavior                                   |
| -------------------- | ------------------------------ | ----------------------------------------- | -------------------------------------------------- |
| Session location     | `session:{deviceId}`         | Short lease with connection generation    | Retry registry lookup or rely on mailbox sync      |
| Presence hint        | `presence:{userId}`          | Short TTL, privacy-aware                  | Display unknown/offline rather than block messages |
| Group metadata       | `group:{id}:{epoch}`         | Immutable versioned snapshot              | Fetch authoritative current epoch for acceptance   |
| Public device bundle | `devices:{userId}:{version}` | Versioned, refresh on mismatch/revocation | Reject stale recipient set when accepting send     |
| Recent ciphertext    | Partition/message key          | Optional bounded cache                    | Fall back to retained authoritative store          |
| Rate-limit counters  | Device/account scope           | Atomic bucket/window updates              | Explicit conservative or degraded policy           |

The gateway keeps local connection objects; Redis stores routing hints, not socket objects. Redis loss should not lose accepted messages. Rebuild routing from live connections as leases refresh.

Membership and device revocation are security-sensitive. Stale cache data may accelerate reads but must not independently authorize a send after removal. One approach routes membership changes through the same conversation leader/log as messages. A removal event advances the epoch, and later sends must reference the new epoch and valid recipients. The metadata API can orchestrate that command rather than updating an unrelated database and hoping invalidation is fast.

For global device revocation, reject revoked credentials, stop new envelope creation for that device under the defined revocation contract, and disconnect active sessions. Reconcile public-key caches and rotate affected encryption sessions. Data already received cannot be remotely made unreadable by merely invalidating a cache.

Do not cache plaintext server-side in an end-to-end encrypted design. Local client search indexes and decrypted previews require device-side protection.

## 10. Groups: membership, ordering, and fan-out

For a small group, fan out accepted encrypted envelopes to each member's devices. Suppose a 100-member group has two devices per member: one send may target roughly 200 devices, with adjustments for the originating device and policy. This is why envelope throughput exceeds logical message throughput.

```mermaid
flowchart LR
    S[Group sender] --> C[Conversation leader validates epoch]
    C --> D[(Committed message and membership version)]
    D --> F[Replayable fan-out batches]
    F --> A[(Member A device mailboxes)]
    F --> B[(Member B device mailboxes)]
    F --> X[(Other member device mailboxes)]
```

Fan-out workers checkpoint progress so a crash halfway through can resume. Repeated batch execution is safe because each destination append deduplicates by message ID. Resolve recipients according to the accepted membership epoch, not whatever the membership happens to be hours later.

Define policy for newly joined members, removed members, and messages accepted immediately before removal. This design does not give newcomers old history by default. A removal prevents access to future epochs but cannot retract old plaintext or keys already delivered. Re-key the group encryption state after membership changes using an established protocol.

Per-conversation order is assigned by the leader. If delivery tasks execute out of order, clients can display by accepted sequence and reconcile gaps using authorized pending envelopes. A group may have gaps in visible event sequences because of control events or policy; the sync protocol must distinguish hidden/skipped events from missing deliverable messages.

For massive broadcast channels, per-device durable fan-out becomes expensive. Shared retained encrypted content plus subscriber cursors can reduce write amplification, but changes offline retention, key distribution, access control, and read cost. Treat it as a separate workload, not an invisible optimization for the initial group design.

## 11. End-to-end encryption and multi-device behavior

TLS protects the client-server connection. End-to-end encryption protects content so intermediary servers do not hold message decryption keys. They address different threats.

Use an audited messaging protocol and maintained cryptographic implementation with authenticated encryption, forward secrecy, key-change handling, and appropriate recovery properties. This guide intentionally does not invent a cryptographic algorithm or claim a few schema fields implement secure messaging.

```mermaid
flowchart LR
    P[Alice plaintext on device] --> E[Client encrypts using established sessions]
    E --> C[Ciphertext envelopes]
    C --> S[Server stores and routes opaque content]
    S --> B[Bob authorized device decrypts]
    S --> A[Alice companion device decrypts its envelope]
```

Each linked device has its own identity and session state. Device private keys stay on that device. A public prekey service enables session initiation when the recipient is offline; one-time prekey claiming requires atomic handling, and depleted pools need a defined protocol response.

Meta's historical [multi-device architecture article](https://engineering.fb.com/2021/07/14/security/whatsapp-multi-device/) describes per-device identity keys, server-maintained device mappings, and encrypting for multiple devices. The proposed design uses those public concepts without asserting current device limits or WhatsApp's storage choices.

Device enrollment is a security boundary: require trusted approval and show device changes to users. Key transparency or user-verifiable safety codes can help detect malicious key/device substitution, depending on the chosen protocol. Handle identity changes explicitly rather than silently trusting every replacement key.

New-device history transfer is a separate encrypted protocol between trusted devices or through an encrypted backup. The server cannot take old ciphertext for another device and decrypt/re-encrypt it for a new one. Backups need an explicit key ownership and recovery model; losing every device and every backup key may mean losing message history.

E2EE still exposes some routing metadata unless additional protections are designed. Server-side plaintext search and blanket plaintext content scanning are incompatible with this model. Abuse handling can use rate limits, block lists, metadata minimization, and user-initiated reports with clearly disclosed content sharing.

## 12. Images, videos, files, and voice notes

```mermaid
sequenceDiagram
    participant A as Sender device
    participant API as Media API
    participant O as Private object storage
    participant M as Messaging system
    participant B as Recipient device
    A->>A: Encrypt attachment with fresh media key
    A->>API: Request scoped upload session
    API-->>A: Expiring upload authorization
    A->>O: Upload encrypted bytes directly
    A->>API: Complete upload with object metadata
    API-->>A: Media ID ready
    A->>M: E2EE message containing media ID, key, hash
    M-->>B: Deliver opaque message
    B->>API: Authorize media retrieval
    API-->>B: Scoped download authorization
    B->>O: Download ciphertext through private CDN path
    B->>B: Verify and decrypt locally
```

The key and sensitive attachment metadata belong inside the E2EE message. Object URLs contain no decryption key. Use authenticated encryption and the protocol's integrity checks; a hash alone is not a substitute for cryptographic authentication.

The media API enforces upload quotas, maximum sizes, object ownership, completion checks, and download policy. The server can validate ciphertext size and object existence but cannot inspect plaintext file type or scan encrypted content without changing the trust model. Client-side checks and isolated client processing remain important.

Use resumable uploads, expire incomplete objects, and track references so cleanup does not delete attachments still required by the stated delivery policy. Recipients downloading years later need their own retained copy or a separately promised long-term media store. A signed CDN URL and server retention do not guarantee permanent attachment availability.

CDN caching should contain ciphertext and require the chosen access control. A leaked ciphertext URL still exposes metadata/bytes; encrypting the file does not eliminate all privacy or cost concerns.

## 13. Presence, receipts, typing, and notifications

Presence uses heartbeats and short TTLs, not per-keystroke database updates. It is approximate: a backgrounded phone can look offline even when push can wake it. Apply last-seen/privacy settings before exposing presence to another user.

Typing indicators are transient conversation events with expiry and throttling. Drop them under overload and clear them after inactivity. Do not replay an hour-old “typing” event from the durable message queue.

Read receipts are opt-in according to product policy. Per-device monotonic positions can reduce writes if the protocol defines what each position covers; otherwise use explicit message acknowledgments. A conversation sequence maximum alone is insufficient if it skips undelivered eligible messages.

APNs/FCM sends a minimal wake-up notification. Avoid plaintext message content in push payloads in this server-blind model. Push may be delayed, duplicated, suppressed by OS policy, or never delivered; opening the app still syncs from the mailbox.

User blocking needs send-path enforcement as well as client UI controls. Define whether rejected messages reveal blocking, whether existing pending envelopes remain deliverable, and how group interactions differ from direct messages.

## 14. Voice/video calls and status stories: extensions

Calls use a separate real-time media path. The messaging/session layer can carry encrypted signaling, but audio/video should not be queued as ordinary chat messages.

```mermaid
flowchart LR
    A[Caller] <-->|Signaling| S[Call signaling service]
    S <-->|Signaling| B[Callee]
    A <-->|Direct encrypted media when possible| B
    A <-->|NAT traversal fallback| T[TURN relay]
    T <-->|Relayed media| B
```

A proposed call design uses a standard real-time communication stack with ICE/STUN/TURN support. Signaling exchanges setup information; STUN helps discover connectivity; TURN relays when direct paths fail. Group calls commonly need a media forwarding architecture such as an SFU. End-to-end encrypted group media requires an additional key/security design beyond transport encryption.

Track call setup success, time to connect, loss, jitter, round-trip time, and relay bandwidth. A call invite can have an expiry and a durable missed-call record, but stale call setup should not ring hours later.

Status stories can reuse encrypted media storage with a separate audience policy and expiration lifecycle. Server TTL cleanup is insufficient by itself: authorization must reject expired stories even before physical deletion. These extensions need their own capacity and privacy requirements before implementation.

## 15. Delivery reliability and failure recovery

| Failure point                                 | Required outcome                                                                          |
| --------------------------------------------- | ----------------------------------------------------------------------------------------- |
| Sender loses network before acknowledgment    | Keep local pending item; retry same logical ID                                            |
| Leader commits, acknowledgment is lost        | Dedup lookup returns original message ID/sequence                                         |
| Leader fails before quorum commit             | No persisted acknowledgment; new leader resolves retry                                    |
| Relay publishes twice                         | Destination mailbox deduplicates append                                                   |
| Fan-out worker dies mid-group                 | Resume checkpoint; no duplicate logical deliveries                                        |
| Gateway dies after socket write               | Recipient reconnects and replays mailbox                                                  |
| Recipient persists but acknowledgment is lost | Duplicate replay is ignored locally                                                       |
| Redis/session registry fails                  | Presence degrades; durable mailbox and sync continue                                      |
| Push provider fails                           | Message remains pending; app sync works later                                             |
| Device remains offline beyond retention       | Explicit gap/recovery response, no silent completeness claim                              |
| Broker backlog grows                          | Durable acceptance remains bounded by outbox/storage capacity; throttle before exhaustion |

At-least-once transport plus deduplication can give users one logical message. It does not establish magical exactly-once behavior across all clients, databases, and notifications.

Use bounded queues and per-tenant/conversation fairness. Slow devices must not consume infinite gateway memory; disconnect them with a resync path. Under overload, shed typing/presence first, then throttle new sends according to a published policy while prioritizing accepted-message delivery.

## 16. Regions, consistency, and disaster recovery

Assign each conversation partition a home leader with replicated state and fencing. Devices can connect to nearby gateways, which forward accepted writes to that authority. This keeps ordering and deduplication local to one logical owner while allowing globally distributed connections.

```mermaid
flowchart TB
    A[Region A client gateway] --> H[Conversation home leader]
    B[Region B client gateway] --> H
    H --> R[(Regional quorum replicas)]
    H --> X[(Cross-region standby)]
    R --> O[Committed delivery outbox]
    O --> D[Recipient-region mailbox routing]
```

A regional quorum can protect acknowledged writes against selected node/zone failures. If cross-region replication is asynchronous, total region loss may still lose acknowledged sends. Zero regional-loss RPO requires an appropriately durable cross-region commit policy and its extra latency/availability cost. State exactly what the persisted acknowledgment covers.

During a partition, a minority or disconnected old leader cannot continue accepting conflicting writes. Reject/wait rather than independently assign the same conversation sequence in both regions. Leader election without fencing old writers is insufficient.

Restore both message and dedup/outbox/cursor state consistently. Test failback, not only promotion. Backups contain sensitive metadata and ciphertext; control access and encryption keys. Respect retention/deletion promises in backup policies and document recovery limits.

## 17. Observability, cost, and rollout

**User outcomes:** sender-to-persisted acknowledgment latency, accepted-to-device delivery latency for online devices, offline catch-up success, permanent rejection rates, and expiry/gap frequency. Separate offline devices from failures when computing delivery SLOs.

**System pressure:** active connections, reconnect rate, heartbeat load, per-gateway memory, oldest outbox and mailbox age, fan-out lag, partition skew, dedup conflicts, prekey depletion, storage growth, and media/CDN/relay egress.

Use message IDs and correlation IDs in structured telemetry while minimizing identifiable metadata. Never log plaintext, private keys, OTPs, tokens, or full encrypted payloads. Ciphertext can still be sensitive data worth minimizing.

Deploy backward-compatible protocol versions; old mobile apps can remain active for months. Introduce optional fields first, negotiate capabilities, keep migration windows, and define a minimum supported version. Drain gateways and progressively roll out routing/storage changes.

Main cost drivers are media egress, connection capacity, per-device/group write amplification, replicated envelope storage, and calls through relays. Tune retention and fan-out only within the user-visible guarantees.

## 18. Build order and verification scenarios

Start with direct messages, one device/user, a durable local client outbox, a transactional server message/outbox store, and offline sync. Then add multi-device encryption, membership changes, group fan-out, media, and regional failover. Establish the encryption protocol early; bolting it on after relying on server plaintext features causes redesign.

A Java prototype can use Spring Boot for HTTP/auth APIs and WebSocket gateways, a relational database for the first transactional message path, Redis for expiring routing hints, and object storage for encrypted media. Introduce a partitioned broker/store after measuring the workload. Load-test connection count and fan-out independently.

Verify at least these scenarios:

1. Retry the same send concurrently and after leader failover: one accepted logical message.
2. Crash between persistence, outbox publication, fan-out, socket write, and recipient acknowledgment.
3. Remove a group member while sends are in flight: enforce the defined epoch boundary.
4. Revoke a linked device: reject new credentials/targets and handle key changes.
5. Reconnect during ongoing sends: no gap between catch-up and live delivery.
6. Drop a receipt acknowledgment: replay without losing local history or duplicating messages.
7. Take Redis and push offline: persisted messages remain recoverable within retention.
8. Leave a device offline beyond retention: explicit recovery-gap response.
9. Upload media then abandon the send: reclaim orphaned encrypted objects safely.
10. Simulate total region loss: verify the stated RPO and cursor/dedup recovery behavior.

**Explain it in one minute:** devices encrypt content and keep local history; gateways hold authenticated connections; conversation leaders durably deduplicate and order sends; an outbox drives replayable per-device fan-out; mailboxes preserve offline delivery; devices acknowledge only after local persistence; caches and push improve reachability but never replace durable delivery state.
