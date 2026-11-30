# TinyURL: end-to-end URL shortener system design

[Study collection](README.md) · Companion: [WhatsApp-style messaging](07-WHATSAPP-END-TO-END.md)

This is a proposed URL-shortening service, not a claim about TinyURL's private implementation. All traffic, latency, and retention figures below are teaching assumptions.

## 1. What are we building?

A customer submits `https://shop.example/products/headphones?campaign=winter` and receives `https://sho.rt/aZ8k2Lm`. Opening the short URL looks up the destination and returns an HTTP redirect. The visitor's browser then contacts the destination directly; the shortener normally does not fetch or proxy the destination page.

Use cases include SMS campaigns, printed QR codes, shareable links, and customer-support links. They differ in their needs: QR codes may need years of stability, while marketing links may need editable destinations and approximate analytics.

### Functional contract

- Create an automatically generated code or a custom alias.
- Resolve a code to one destination URL.
- Allow the owner to inspect, edit, disable, or expire a link.
- Track approximate redirect activity asynchronously.
- Detect and block malicious links and creation abuse.

### Explicit decisions

| Concern                 | Decision for this design                                                                        |
| ----------------------- | ----------------------------------------------------------------------------------------------- |
| Public redirect methods | GET and HEAD only                                                                               |
| Destinations            | Absolute HTTP/HTTPS URLs; reject credentials and unsafe schemes                                 |
| Anonymous read access   | Anyone with an active short link can resolve it                                                 |
| Management access       | Authenticated owner or authorized operator                                                      |
| Destination edit        | Allowed with version checks                                                                     |
| Deletion                | Tombstone the code; do not reassign it                                                          |
| Click counting          | Approximate redirect requests, not verified human visits                                        |
| Revocation              | Normally visible within a defined 5-second cache window; emergency denylist for faster blocking |
| Lost analytics          | Bounded loss acceptable; redirects take priority                                                |

An unguessable link is not sufficient authorization for private documents. The destination must enforce its own access policy. International domains, fragments, query strings, and percent encoding require a real URL parser; do not “normalize” URLs by blindly lowercasing them.

## 2. Estimate traffic and storage

Assume 100 million new links/month, 10 billion redirect requests/month, and a 30-day month:

```text
Creation average = 100,000,000 / 2,592,000 ≈ 38.6/s
Redirect average = 10,000,000,000 / 2,592,000 ≈ 3,858/s
10× assumed peak ≈ 386 creates/s and 38,580 redirects/s
Read/write ratio ≈ 100:1
```

At an average 500 bytes per mapping including logical metadata, 1.2 billion links/year require about 600 GB/year before indexes, logs, free space, and backups. Three stored copies would be roughly 1.8 TB/year before those additions. Enforce URL size limits; averages alone do not bound storage.

If a redirect response averages 500 bytes, peak payload egress is around 19.3 MB/s, excluding transport overhead. The service does not serve the destination page's bytes.

A cache of 10 million hot records at 500 bytes each has 5 GB of logical values. Actual memory is larger because of keys, allocator overhead, expiry metadata, and replication. Benchmark rather than purchasing exactly 5 GB of memory.

## 3. Architecture and components

```mermaid
flowchart TB
    U[Browser or mobile app] --> DNS[DNS and TLS edge]
    DNS --> W[WAF and coarse rate limits]
    W --> RLB[Redirect load balancer]
    W --> MLB[Management API gateway]
    RLB --> R[Stateless redirect service]
    MLB --> M[Link management service]
    M --> AUTH[Identity and authorization]
    R --> C[(Shared mapping cache)]
    R --> DB[(Authoritative link database)]
    M --> DB
    DB --> O[Outbox relay]
    O --> INV[Cache invalidation workers]
    INV --> C
    R --> BUF[Bounded analytics buffer]
    BUF --> Q[Analytics broker]
    Q --> A[Aggregation workers]
    A --> AD[(Analytics store)]
    M --> SCAN[Isolated abuse scanning workers]
    SCAN --> DB
    M --> AD
```

| Component              | Responsibility                                 | Why separate it?                                          |
| ---------------------- | ---------------------------------------------- | --------------------------------------------------------- |
| DNS/TLS edge           | Resolve the service, secure incoming traffic   | Public entry point and certificate management             |
| WAF/rate limits        | Reject obvious abuse and excess traffic early  | Protect expensive application/database work               |
| Redirect service       | Validate code, read mapping, return redirect   | High-volume latency-critical path                         |
| Management service     | Owner CRUD, custom aliases, quotas             | Lower volume; stronger auth and write semantics           |
| Database               | Unique codes and authoritative lifecycle state | Cache eviction must not lose links                        |
| Shared cache           | Store frequently resolved mappings             | Reduce repeated database reads                            |
| Outbox and invalidator | Reliably propagate committed changes           | Recover from failed invalidation                          |
| Analytics pipeline     | Aggregate redirect events                      | Analytics outages should not block navigation             |
| Scanner                | Evaluate suspicious destinations               | Network fetching needs isolated resources and permissions |

These are logical components. The first version can use one application with separate management and redirect handlers, PostgreSQL, Redis, and background jobs. A separate service per diagram box is unnecessary.

A CDN may cache redirects later, but the baseline diagram does not cache them at the edge. Browser and CDN caches make rapid destination edits and takedowns harder to control.

## 4. API contract

### Create a link

```http
POST /v1/links
Authorization: Bearer <token>
Idempotency-Key: campaign-42-request-1
Content-Type: application/json

{
  "destinationUrl": "https://shop.example/products/headphones?campaign=winter",
  "customAlias": null,
  "expiresAt": "2027-12-01T00:00:00Z"
}
```

```http
HTTP/1.1 201 Created
Location: /v1/links/aZ8k2Lm
Content-Type: application/json

{
  "code": "aZ8k2Lm",
  "shortUrl": "https://sho.rt/aZ8k2Lm",
  "status": "ACTIVE",
  "version": 1
}
```

A repeat with the same authenticated owner, operation, key, and payload returns the stored result. A changed payload with the same key returns a conflict. Persist the idempotency result and mapping in one transaction, with a uniqueness constraint on the idempotency scope.

| API                                            | Purpose                   | Important behavior                                          |
| ---------------------------------------------- | ------------------------- | ----------------------------------------------------------- |
| `GET /{code}`                                | Public redirect           | Resolve active mapping, no management fields                |
| `HEAD /{code}`                               | Inspect redirect headers  | Same resolution rules; exclude from click metric            |
| `GET /v1/links/{code}`                       | Owner reads link details  | Enforce ownership                                           |
| `PATCH /v1/links/{code}`                     | Change destination/expiry | `If-Match` with current version; stale update returns 412 |
| `DELETE /v1/links/{code}`                    | Disable link              | Idempotent tombstone; never recycle code                    |
| `GET /v1/links?cursor=...&limit=50`          | Owner's links             | Stable cursor and maximum page size                         |
| `GET /v1/links/{code}/stats?from=...&to=...` | Analytics                 | Bounded date range, eventual freshness                      |

Reserve paths such as `v1`, `health`, and `admin` so aliases cannot shadow operational routes. Bound alias length and permitted characters. Define case sensitivity; this design uses case-sensitive Base62 codes.

Use 400 for invalid input, 401 for missing/invalid authentication, 403 for a permitted-to-disclose authorization denial, 409 for an alias/idempotency conflict, 429 for rate limits, and 503 for unavailable resolution infrastructure. Management endpoints may return 404 instead of disclosing another user's object.

### Resolve a link

```http
GET /aZ8k2Lm HTTP/1.1
Host: sho.rt
```

```http
HTTP/1.1 302 Found
Location: https://shop.example/products/headphones?campaign=winter
Cache-Control: no-store
Referrer-Policy: no-referrer
```

This service returns 302 for editable GET/HEAD links with explicit `no-store` to avoid persistent downstream redirect caching. RFC 9110 defines 301/308 as permanent redirects, and 307/308 preserve the method; 301/302 can permit POST-to-GET rewriting. See [HTTP redirection semantics](https://www.rfc-editor.org/rfc/rfc9110.html#name-redirection-3xx).

The internal mapping cache is separate from the HTTP response cache. `no-store` does not prevent the service from using Redis for its own lookup data. A permanent redirect may suit truly immutable links, but browser caching can bypass later analytics and takedowns.

Unknown, expired, and disabled links return a generic 404 in this design to limit state disclosure, with `Cache-Control: no-store`. Using 410 for publicly known permanent expiry is another valid product choice. Infrastructure failure must return 503 rather than falsely claiming the code does not exist.

## 5. Database schema and access patterns

```sql
-- Illustrative PostgreSQL schema; production validation is also required.
CREATE TABLE links (
    code VARCHAR(32) COLLATE "C" PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    destination_url TEXT NOT NULL,
    status VARCHAR(16) NOT NULL
        CHECK (status IN ('ACTIVE', 'BLOCKED', 'DELETED')),
    version BIGINT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at TIMESTAMPTZ,
    CHECK (expires_at IS NULL OR expires_at > created_at)
);

CREATE INDEX links_owner_created_code
    ON links(owner_id, created_at DESC, code);

CREATE TABLE link_idempotency (
    owner_id BIGINT NOT NULL,
    operation VARCHAR(32) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    request_hash TEXT NOT NULL,
    response_json JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (owner_id, operation, idempotency_key)
);

CREATE TABLE link_outbox (
    event_id UUID PRIMARY KEY,
    code VARCHAR(32) NOT NULL,
    link_version BIGINT NOT NULL,
    event_type VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);
```

The critical query is `SELECT ... FROM links WHERE code = ?`. A relational database is a sensible starting point because uniqueness, ownership, and atomic creation are easy to express. At larger scale, a distributed key-value store can fit the lookup, but custom-alias uniqueness, idempotency, and lifecycle updates still require conditional operations or coordination.

Do not globally deduplicate by destination URL by default: two owners may need independent expiry, aliases, and analytics for the same target. Never reuse a deleted code, because old emails, printed QR codes, and browser history can outlive database retention.

For privacy-driven deletion, remove destination/owner data according to policy while preserving a non-reassignable code tombstone. Define retention separately for mappings, idempotency keys, and analytics.

## 6. Generating short codes

Use seven independently sampled Base62 characters from a cryptographically secure random generator for the initial design. The alphabet is `0–9`, `a–z`, `A–Z`; the namespace has `62^7 = 3,521,614,606,208` possible codes.

At one billion occupied codes, a new uniformly generated candidate collides with probability approximately `1e9 / 62^7 = 0.000284`, or 0.0284%. That is the per-attempt collision probability at that occupancy, not the probability of any collision over the system's lifetime. Across many creations, collisions are expected.

```text
repeat up to a small configured attempt limit:
    sample candidate code
    attempt INSERT guarded by the primary key
    if inserted: commit mapping, idempotency response, and outbox
    if code collision: generate a new candidate
if repeated collisions: alert and fail safely
```

Use a savepoint or a fresh transaction after a uniqueness violation according to the database's behavior. Custom aliases return 409 instead of choosing an unexpected replacement. A concurrent retry of the same creation key must resolve through the durable idempotency record, not create an additional mapping.

| Option                                    | Advantages                                     | Costs                                                       |
| ----------------------------------------- | ---------------------------------------------- | ----------------------------------------------------------- |
| Random Base62 plus conditional insert     | Decentralized candidates, less predictable     | Must detect collisions; still enumerable at scale           |
| Sequence encoded in Base62                | Compact, no collisions within allocation scope | Predictable, allocation coordination, leaks volume          |
| Distributed numeric IDs encoded in Base62 | Distributed generation                         | Clock/worker-ID correctness, potentially longer codes       |
| Hash of URL                               | Deterministic candidate                        | Collisions, owner semantics, URL canonicalization ambiguity |

Randomness reduces casual guessing but does not make sensitive destinations private. Increase code length as occupancy or abuse requirements warrant it. Do not accept user-supplied code text without validation.

## 7. Creation flow, end to end

```mermaid
sequenceDiagram
    participant C as Customer
    participant A as Management API
    participant D as Primary database
    participant R as Outbox relay
    participant K as Mapping cache
    C->>A: Create URL with stable idempotency key
    A->>A: Authenticate, validate URL, enforce quotas
    A->>D: Begin transaction and claim idempotency scope
    A->>D: Insert unique mapping and outbox record
    A->>D: Store response and commit
    D-->>A: Durable commit
    A-->>C: 201 with short URL
    D-->>R: Committed change
    R->>K: Invalidate old or negative entry
```

At creation, cache population is optional. The first redirect can load the mapping. Use primary/consistent reads on misses so a newly created code is not falsely missing because of replica lag. In multi-region designs, route authoritative misses to the home region unless replication visibility is guaranteed.

If the response is lost after commit, a retry returns the stored creation result. If a custom alias was already taken, return a conflict; do not overwrite it.

## 8. Redirect flow and caching

```mermaid
sequenceDiagram
    participant B as Browser
    participant R as Redirect service
    participant K as Redis mapping cache
    participant D as Authoritative database
    participant Q as Analytics buffer
    B->>R: GET /aZ8k2Lm
    R->>K: Lookup code
    alt Valid cached mapping
        K-->>R: Destination, status, expiry, version, freshness deadline
    else Miss or stale entry
        R->>D: Read authoritative mapping with bounded deadline
        D-->>R: Mapping or confirmed absence
        R->>K: Populate with bounded freshness
    end
    R->>R: Check status and expiry
    R-->>B: 302 and Location, or error
    R->>Q: Best-effort bounded event enqueue
    B->>B: Follow destination in a separate request
```

Cache key: `link:{code}`. Cache value: destination, status, expiry, version, and a freshness deadline. A separate authenticated management request never relies on a public lookup cache to establish ownership.

**Freshness:** the assumed revocation window is 5 seconds, so positive caches must not remain usable beyond 5 seconds from the authoritative read's start (and never beyond link expiry). Ordinary cache TTLs alone can be extended accidentally by delayed fills. Carry the original freshness deadline through local/shared caches, reject expired fills, bound read duration, and account for clock skew when using wall-clock deadlines. Cache hits do not reset freshness.

Writes commit first, then an outbox invalidates caches. A reader can race an invalidation and repopulate an old value, so invalidation alone is insufficient. The bounded freshness deadline limits that race; event versions can additionally prevent older updates overwriting newer entries. Do not promise immediate global revocation with this design.

Negative cache confirmed absence for a short interval, for example one second, to reduce repeated bogus lookups. Creation invalidates negatives, but define the short visibility delay if that invalidation is delayed. Avoid trusting a lagging replica's absence result. Never negative-cache timeouts as missing links.

**Hot links:** coalesce concurrent fills, replicate cache reads, and optionally use tiny local caches that inherit the same deadline. TTL jitter should only shorten the allowed freshness window. For large viral links, consider explicit edge caching only after accepting its revocation and measurement consequences.

**Cache outage:** cap database concurrency, shed excess work, and return 503 when necessary. At 95% hit ratio, 38,580 peak redirects/s generate around 1,929 DB reads/s; a complete cache failure could raise that by 20×. Provisioning the database for the miss rate alone is insufficient.

## 9. Expiry, edits, and emergency blocking

Expiry is checked on every resolution, including cache hits. A background cleanup job is housekeeping; correctness does not depend on the job running exactly on time.

For edits, use `UPDATE ... WHERE code = ? AND owner_id = ? AND version = ?`, increment the version, and insert an invalidation event in one transaction. This prevents a stale browser tab from silently overwriting a newer edit.

For malicious links, push a separate denylist to redirect nodes and monitor its acknowledgment/freshness. If takedowns require immediate authoritative checks, they cost latency and reduce availability when that authority is unreachable. State that tradeoff explicitly; “use Redis” is not a complete takedown policy.

## 10. Analytics without slowing redirects

```mermaid
flowchart LR
    R[Redirect handlers] --> B[Bounded local buffers]
    B --> Q[Partitioned event broker]
    Q --> A[Deduplicate and aggregate]
    A --> S[(Hourly per-link counters)]
    S --> API[Owner analytics API]
    Q --> RAW[(Short-retention event archive)]
```

Events can include event ID, code, timestamp, coarse region, and a minimized client classification. Avoid storing full destination query strings, raw IP addresses, or identifiers without a defined need and retention policy.

Count eligible GET redirect responses; do not call the metric “people who visited the destination.” Bots, link previews, retries, and users abandoning navigation all distort that interpretation. HEAD probes are excluded by the stated contract.

Consumers deduplicate event IDs where practical and aggregate by `(code, time_bucket)`. Broker outage or process crash can lose buffered events in this best-effort design. If billing requires exact durable events, change the durability contract and accept added latency/availability cost. No asynchronous best-effort buffer can guarantee complete counts.

## 11. Scaling, partitions, and regions

Begin with one primary and protected backups, add healthy application replicas, then cache before considering sharding. A database replica can serve owner lists or analytics-like reads with a staleness contract; it must not silently become the authority for fresh negative lookups.

Shard by a hash of the code for balanced lookup distribution. An owner list then needs a separately maintained owner index or a management-oriented store. A custom alias is unique because every attempt for that alias routes to the same authoritative shard.

```mermaid
flowchart LR
    U[Global clients] --> E[Nearest region]
    E --> C[(Regional cache)]
    E --> RT[Hash or partition directory]
    RT --> A[(Shard group A with one fenced writer)]
    RT --> B[(Shard group B with one fenced writer)]
    A --> AR[(Replicas)]
    B --> BR[(Replicas)]
```

Replicate mappings across regions for reads while retaining one write authority per partition. During a partition, cached redirects may continue only until their freshness deadline; unresolved or expired-cache requests fail rather than inventing an answer. If this loses too much availability, relax the staleness requirement consciously.

Promotion requires fencing the old writer and verifying replication position. Asynchronous replication may lose recent links during failover. Define RPO/RTO and tell callers what is guaranteed by a creation acknowledgment.

## 12. Security and operational failure matrix

Link shortening intentionally redirects to other domains, so abuse is a core product concern. Rate-limit creation by account and risk signals, allow reporting, and restrict reserved brands/aliases under product policy. Prevent account enumeration and unauthorized analytics access.

A redirect does not require server-side destination fetching. If scanners or preview generators fetch URLs, isolate them and defend against SSRF: deny private/link-local/metadata endpoints, constrain DNS resolution and redirects at every hop, and enforce egress controls, timeouts, and response-size limits. Do not fetch arbitrary URLs from the redirect handler.

| Failure                   | User behavior                                   | Detection/recovery                             |
| ------------------------- | ----------------------------------------------- | ---------------------------------------------- |
| Cache down                | Controlled DB fallback; some 503 under overload | Cache errors, pool waits, warm gradually       |
| Primary unavailable       | Fresh cache entries only; writes fail           | Database alerts and fenced failover            |
| Invalidation delayed      | Bounded stale destinations                      | Oldest outbox age; replay safely               |
| Analytics down            | Redirects continue; counts may be incomplete    | Buffer drops, consumer lag                     |
| Viral link                | Remains fast within cache capacity              | Hot-key metrics, coalescing, admission control |
| Region lost               | Reroute under explicit RPO/RTO                  | Failover drill and replication checks          |
| Operator deletes mappings | Restore protected backups                       | Restore drills; replicas alone do not help     |

Monitor redirect p50/p95/p99, successful valid-link resolution rate, cache hit ratio, authoritative read latency, create conflicts, outbox age, blocked-link propagation, analytics drop count, and cost per million redirects. An illustrative target is p99 below 100 ms at the regional edge for valid-link requests under agreed peak load; measure destination latency separately.

## 13. Implementation and verification plan

A Java implementation could use Spring Boot controllers for the management API and GET/HEAD redirect handler, PostgreSQL for mapping transactions, Redis for shared cache, and a durable broker for analytics when volume justifies it. Bound JDBC pools and Redis/network timeouts. Keep logical responsibilities modular before splitting deployment units.

Verify these behaviors with integration/load/fault tests:

1. Concurrent requests for one custom alias yield one owner, never overwrite.
2. Replaying a creation key returns the same mapping; changed payload conflicts.
3. A redirect immediately after creation does not use a lagging absence result.
4. An edit racing a cache fill stops serving the old target within the freshness contract.
5. Expired links never redirect even if still physically present in Redis.
6. Cache/broker outages do not produce unbounded queues or connection growth.
7. Restoring a backup preserves tombstones and prevents code reassignment.

**Explain it in one minute:** creation makes a durable unique mapping; resolution reads a bounded-fresh cache and falls back to authority; the browser follows a temporary redirect; lifecycle changes propagate through an outbox; analytics are asynchronous; sharding and regional copies are added only when measured scale requires them.
