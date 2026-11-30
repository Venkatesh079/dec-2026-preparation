# 50 Interview Questions: Docker, Kubernetes, AWS, and Redis

Basic to advanced interview preparation, with practical examples and follow-up questions and answers.

Examples use an e-commerce application with product, order, and payment services. Commands and snippets are illustrative; adapt image names, permissions, and configuration to your environment.

## Docker — Questions 1–12

### 1. What is Docker? [Basic]

**Answer:** Docker packages an application and its dependencies into an image and runs it as an isolated container. This makes development, test, and production environments more consistent.

**Example:**
```bash
docker run -d --name web -p 8080:80 nginx:stable
```
This maps host port 8080 to container port 80.

**Follow-up: Does Docker eliminate environment differences?**
No. Host kernels, CPU architectures, configuration, storage, and networking can still affect behavior.

### 2. What is the difference between an image and a container? [Basic]

**Answer:** An image is a read-only application template. A container is a runtime instance with its own writable layer and process state.

**Example:** Run three containers from the same `orders-api:1.0` image.

**Follow-up: What happens to files written inside a container?**
They survive a stop/start of that container, but disappear when it is removed unless stored externally.

### 3. How do containers differ from virtual machines? [Basic]

**Answer:** Containers generally share the host kernel; VMs run separate guest operating systems. Containers usually start faster and consume fewer resources.

**Example:** Run multiple Linux application containers on one Linux host without a guest OS for each application.

**Follow-up: How do Linux containers run on macOS?**
Typically through a Linux VM managed by tooling such as Docker Desktop.

### 4. What is a Dockerfile? [Basic]

**Answer:** A Dockerfile defines instructions for building an image.

**Example:** Assuming `app.jar` already exists:
```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Follow-up: Does EXPOSE publish a port?**
No. It documents the intended port. Publish it using an option such as `-p 8080:8080`.

### 5. What is the difference between CMD and ENTRYPOINT? [Basic]

**Answer:** `ENTRYPOINT` defines the executable. `CMD` supplies default arguments or, without an entrypoint, the default command.

**Example:**
```dockerfile
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
CMD ["--server.port=8080"]
```
Running `docker run orders-api --server.port=9090` replaces the default argument.

**Follow-up: How do you replace ENTRYPOINT?**
Use `docker run --entrypoint ...`.

### 6. What is the difference between COPY and ADD? [Basic]

**Answer:** `COPY` copies files from the build context or another build stage. `ADD` has extra features, including local tar extraction and certain remote sources.

**Example:** `COPY target/app.jar /app/app.jar`.

**Follow-up: Which should you usually choose?**
Use `COPY` for ordinary copying because its behavior is easier to understand.

### 7. How do layers and build caching work? [Intermediate]

**Answer:** Docker reuses cached build steps when their instructions and relevant inputs have not changed. Changes invalidate the affected step and dependent later steps.

**Example:**
```dockerfile
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
```
Application-only changes can reuse the dependency installation step.

**Follow-up: Why use .dockerignore?**
It excludes unnecessary files from the build context, reducing transfers and unwanted cache invalidation.

### 8. What is a multi-stage build? [Intermediate]

**Answer:** It separates building from runtime packaging and copies only required artifacts into the final image.

**Example:** This assumes Gradle produces `build/libs/app.jar`:
```dockerfile
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/build/libs/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Follow-up: What is the benefit?**
The final image excludes compilers and build tooling, reducing size and unnecessary components.

### 9. How do volumes differ from bind mounts? [Intermediate]

**Answer:** Docker manages a named volume's storage location. A bind mount maps a specific host path into a container.

**Example:**
```bash
docker volume create redis-data
docker run -d --name redis \
  --mount source=redis-data,target=/data \
  redis:7 redis-server --appendonly yes
```

**Follow-up: Does removing the container delete the named volume?**
No. The named volume has a separate lifecycle.

### 10. How do containers communicate? [Intermediate]

**Answer:** Containers on the same user-defined network can communicate through container names and application ports.

**Example:**
```bash
docker network create shop-net
docker run -d --name redis --network shop-net redis:7
docker run -d --name orders --network shop-net \
  -e REDIS_HOST=redis orders-api:1.0
```

**Follow-up: Why does localhost not reach Redis from orders?**
It refers to the orders container's own network namespace.

### 11. How do you troubleshoot a container that exits immediately? [Advanced]

**Answer:** Inspect logs, exit status, startup command, configuration, permissions, and resource usage.

**Example:**
```bash
docker ps -a
docker logs orders
docker inspect orders --format '{{json .State}}'
```

**Follow-up: Does exit code 137 always mean out of memory?**
No. It commonly indicates SIGKILL. Check `OOMKilled` and host evidence before concluding an OOM event caused it.

### 12. How do you secure a Docker application? [Advanced]

**Answer:** Run as non-root, minimize packages, scan dependencies, restrict privileges, protect secrets, and rebuild with patched dependencies.

**Example:** For an application supporting a read-only filesystem:
```bash
docker run --user 10001:10001 \
  --read-only --tmpfs /tmp \
  --cap-drop ALL \
  --security-opt no-new-privileges \
  orders-api:1.0
```

**Follow-up: Should passwords be embedded using Dockerfile ARG or ENV?**
No. Use build secret mounts for build credentials and a suitable runtime secret delivery mechanism.

## Kubernetes — Questions 13–26

### 13. What is Kubernetes? [Basic]

**Answer:** Kubernetes manages containerized workloads across machines and reconciles desired state with actual state.

**Example:** A Deployment requesting three replicas maintains three application Pods when resources are available.

**Follow-up: Does Kubernetes build images?**
No. CI normally builds images and publishes them to a registry.

### 14. What are the main Kubernetes components? [Basic]

**Answer:** The control plane includes the API server, scheduler, controller manager, and etcd. Nodes run the kubelet, a container runtime, and networking components.

**Example:** The scheduler selects a node; its kubelet coordinates running the Pod's containers.

**Follow-up: What does etcd store?**
Kubernetes cluster state and configuration.

### 15. What is a Pod? [Basic]

**Answer:** A Pod is the smallest deployable Kubernetes unit. Its containers share networking and can share volumes.

**Example:** An application and supporting sidecar communicate using localhost inside one Pod.

**Follow-up: Should all microservices share one Pod?**
No. Independently deployed and scaled services normally use separate Pods.

### 16. How does a Deployment differ from a StatefulSet? [Intermediate]

**Answer:** Deployments manage interchangeable replicas. StatefulSets provide stable Pod identities and support persistent storage associated with those identities.

**Example:** Use a Deployment for a stateless product API and consider a StatefulSet or operator for a self-managed database.

**Follow-up: Does StatefulSet configure database replication?**
No. Replication and failover require application-specific configuration or an operator.

### 17. What are Kubernetes Service types? [Basic]

**Answer:** `ClusterIP` provides internal access, `NodePort` exposes a port on nodes, `LoadBalancer` requests an external load balancer through an integration, and `ExternalName` maps to an external DNS name.

**Example:** Orders accesses Redis through `redis.default.svc.cluster.local`.

**Follow-up: Does a Service create application Pods?**
No. A workload controller manages Pods; a Service provides access to endpoints.

### 18. What is Ingress? [Intermediate]

**Answer:** Ingress defines HTTP/HTTPS routing rules to Services using hosts and paths. An Ingress controller implements the rules.

**Example:** Route `/products` to the product Service and `/orders` to the orders Service.

**Follow-up: Is the Ingress resource alone sufficient?**
No. A compatible controller must be installed and configured.

### 19. How do ConfigMaps differ from Secrets? [Basic]

**Answer:** ConfigMaps hold non-sensitive configuration. Secrets are intended for sensitive values and support separate access controls.

**Example:** Put `LOG_LEVEL=INFO` in a ConfigMap and database credentials in a Secret or external secret system.

**Follow-up: Is base64 encoding encryption?**
No. Configure encryption at rest, restrictive RBAC, and appropriate secret handling.

### 20. What are readiness, liveness, and startup probes? [Intermediate]

**Answer:** Readiness controls eligibility for normal Service traffic. Liveness detects a stuck container and can trigger restart. Startup probes give slow-starting containers time before readiness and liveness checks begin.

**Example:** Give a Java application a startup probe while it initializes.

**Follow-up: Should a database outage fail liveness?**
Usually no. Restarting all application containers can worsen a dependency outage.

### 21. What are resource requests and limits? [Intermediate]

**Answer:** Requests influence scheduling and allocation. Limits constrain consumption.

**Example:**
```yaml
resources:
  requests:
    cpu: "250m"
    memory: "256Mi"
  limits:
    cpu: "1000m"
    memory: "512Mi"
```

**Follow-up: What happens when a limit is exceeded?**
CPU is generally throttled; exceeding a memory limit can cause an OOM kill.

### 22. How does Horizontal Pod Autoscaling work? [Intermediate]

**Answer:** HPA adjusts replica counts using observed resource or custom metrics.

**Example:**
```bash
kubectl autoscale deployment orders --cpu-percent=70 --min=3 --max=10
```

**Follow-up: Why might CPU-based scaling fail?**
Check metrics availability, CPU requests, scaling limits, and whether CPU reflects the actual bottleneck.

### 23. How do rolling updates and rollbacks work? [Intermediate]

**Answer:** A Deployment replaces old Pods gradually. `maxSurge` and `maxUnavailable` control rollout capacity and availability.

**Example:**
```bash
kubectl set image deployment/orders orders=registry.example.com/orders:2.0
kubectl rollout status deployment/orders
kubectl rollout undo deployment/orders
```

**Follow-up: Does rollback undo database migrations?**
No. Migrations need a separate compatibility and recovery strategy.

### 24. How do you troubleshoot common Pod failures? [Advanced]

**Answer:** For `CrashLoopBackOff`, check previous logs, configuration, probes, and exit codes. For `Pending`, check resources, scheduling constraints, and PVCs. For `ImagePullBackOff`, check image references, registry connectivity, and credentials.

**Example:**
```bash
kubectl describe pod orders-abc
kubectl logs orders-abc --previous
kubectl get events --sort-by=.metadata.creationTimestamp
```

**Follow-up: Is CrashLoopBackOff the root cause?**
No. It describes restart backoff; logs and events identify the underlying cause.

### 25. How do you make Kubernetes workloads highly available? [Advanced]

**Answer:** Use multiple replicas distributed across nodes and zones, readiness checks, spare capacity, and reliable dependencies.

**Example:** Spread three orders replicas across three Availability Zones.

**Follow-up: Does a PodDisruptionBudget prevent all outages?**
No. It constrains supported voluntary disruptions, not node failures, and does not directly control Deployment rolling updates.

### 26. How do you avoid customer-visible deployment downtime? [Advanced]

**Answer:** Combine readiness checks, rollout capacity, graceful shutdown, connection draining, and backward-compatible application and database changes.

**Example:** Add a nullable column, deploy compatible code, backfill data, and remove old behavior later.

**Follow-up: Why can readiness probes still leave failed requests?**
In-flight requests, delayed endpoint updates, abrupt shutdown, and dependency incompatibility can still cause failures.

## AWS — Questions 27–38

### 27. What are Regions and Availability Zones? [Basic]

**Answer:** A Region is a geographic area containing multiple Availability Zones designed as separate failure domains.

**Example:** Run application instances across AZs to tolerate an AZ failure.

**Follow-up: Does Multi-AZ protect against a Region-wide outage?**
No. Regional disaster recovery requires a separate design.

### 28. How do EC2, ECS, EKS, and Lambda differ? [Basic]

**Answer:** EC2 provides virtual machines, ECS provides AWS container orchestration, EKS provides managed Kubernetes, and Lambda executes event-driven functions.

**Example:** Run an existing Kubernetes application on EKS or an S3 upload handler on Lambda.

**Follow-up: What is Fargate?**
A managed compute option for supported ECS and EKS workloads that removes direct worker-server management.

### 29. What is IAM, and why use roles? [Basic]

**Answer:** IAM controls access to AWS resources. Roles provide assumable identities and temporary credentials.

**Example:** Give an EC2 application a role allowing reads from one S3 bucket.

**Follow-up: Why avoid hardcoded access keys?**
They are harder to protect and rotate. Prefer temporary credentials with least-privilege permissions.

### 30. What is a VPC, and what makes a subnet public? [Basic]

**Answer:** A VPC is a logically isolated network. A public subnet has a route to an internet gateway; a private subnet lacks that direct route.

**Example:** Place an internet-facing load balancer in public subnets and application workloads in private subnets.

**Follow-up: Is an instance in a public subnet automatically reachable?**
No. Public addressing, routes, security rules, and application listeners must also permit access.

### 31. How do security groups differ from network ACLs? [Intermediate]

**Answer:** Security groups provide stateful rules associated with supported resources or network interfaces. NACLs provide stateless subnet-level allow and deny rules.

**Example:** Allow database connections only from the application security group.

**Follow-up: What does stateful mean?**
Response traffic for an allowed connection is automatically permitted by the security group. NACLs need suitable rules in both directions.

### 32. What are ALB, NLB, and Auto Scaling? [Intermediate]

**Answer:** ALB handles application-layer HTTP/HTTPS routing, NLB handles transport-level traffic, and EC2 Auto Scaling adjusts instance capacity.

**Example:** An ALB routes `/orders` to a target group backed by an Auto Scaling group.

**Follow-up: Does a load balancer add application servers?**
No. A separate workload scaling mechanism adds capacity.

### 33. How do S3, EBS, and EFS differ? [Basic]

**Answer:** S3 is object storage, EBS is block storage, and EFS is shared file storage.

**Example:** Use S3 for product images, EBS for an EC2 operating-system disk, and EFS for suitable shared application files.

**Follow-up: Can S3 directly replace a POSIX filesystem?**
Usually no. Object storage has different access and filesystem semantics.

### 34. How does RDS Multi-AZ differ from read replicas? [Intermediate]

**Answer:** Multi-AZ primarily provides availability and failover. Read replicas primarily offload reads and commonly replicate asynchronously.

**Example:** Use Multi-AZ for the order database and suitable read replicas for reporting.

**Follow-up: Can Multi-AZ standbys serve reads?**
A traditional Multi-AZ DB instance standby cannot. RDS Multi-AZ DB clusters have readable standby instances.

### 35. How do SQS, SNS, and EventBridge differ? [Intermediate]

**Answer:** SQS queues messages for consumers, SNS provides publish-subscribe fan-out, and EventBridge routes events using event buses and rules.

**Example:** An order event triggers separate inventory and notification workflows.

**Follow-up: Must consumers handle duplicates?**
Yes. Implement idempotent processing and understand the selected service's delivery guarantees.

### 36. How do you monitor and audit AWS applications? [Intermediate]

**Answer:** Use CloudWatch for operational logs, metrics, and alarms; CloudTrail for AWS API activity; and distributed tracing to follow requests across services.

**Example:** Alert on ALB errors, application latency, and database connections.

**Follow-up: Is average CPU enough to diagnose latency?**
No. Inspect latency percentiles, downstream calls, queue depth, connection pools, and traces.

### 37. How do you design disaster recovery? [Advanced]

**Answer:** Define RTO, the target restoration time, and RPO, the target maximum data-loss window. Select backups, pilot light, warm standby, or active-active architecture accordingly.

**Example:** An RPO of five minutes requires a recovery data strategy capable of meeting that target.

**Follow-up: Are successful backups enough?**
No. Test restoration, permissions, infrastructure recreation, routing, and application correctness.

### 38. Design a high-traffic e-commerce architecture on AWS. [Advanced]

**Answer:** Use edge protection and content delivery, a load balancer, scalable application compute, a relational database, caching, and asynchronous workers. Distribute critical components across AZs.

**Example:**
```text
Users -> CloudFront/WAF -> ALB -> ECS or EKS application
                                   |-- RDS
                                   |-- ElastiCache
                                   `-- SQS -> Workers

Static assets -> S3 through CloudFront
```

**Follow-up: How do you prevent duplicate orders during retries?**
Use idempotency keys backed by a durable uniqueness constraint or atomic database operation.

## Redis Cache — Questions 39–50

### 39. What is Redis, and why is it fast? [Basic]

**Answer:** Redis is an in-memory data structure server used for caching, counters, sessions, and other workloads. Memory access and efficient data structures make many operations fast.

**Example:** Cache a product response to reduce repeated database queries.

**Follow-up: Is Redis completely single-threaded?**
No. Many command execution paths are primarily serialized, while background work and some I/O can use additional threads or processes.

### 40. What data types does Redis support? [Basic]

**Answer:** Common types include strings, hashes, lists, sets, sorted sets, streams, bitmaps, and HyperLogLog.

**Example:**
```redis
SET product:101:name "Keyboard"
HSET user:42 name "Asha" city "Pune"
SADD product:101:tags electronics accessories
ZADD leaderboard 1500 player:42
```

**Follow-up: When would you use a sorted set?**
For leaderboards, rankings, or time-based indexes.

### 41. What is TTL? [Basic]

**Answer:** Time to live specifies when a key should expire.

**Example:**
```redis
SET product:101 '{"name":"Keyboard","price":2500}' EX 300
TTL product:101
```

**Follow-up: What do TTL results -1 and -2 mean?**
`-1` means the key exists without expiration; `-2` means it does not exist.

### 42. Explain cache-aside. [Intermediate]

**Answer:** The application checks the cache first, loads from the database on a miss, and populates the cache.

**Example:**
```text
value = cache.get(key)
if value is absent:
    value = database.find(id)
    if value exists:
        cache.set(key, value, ttl=300)
return value
```

**Follow-up: What are the main drawbacks?**
Stale data and database load from concurrent cache misses.

### 43. How do you invalidate cached data after an update? [Intermediate]

**Answer:** Commonly, commit the database update and then delete the cache entry so a later reader repopulates it.

**Example:** Commit a product price change, then delete `product:101`.

**Follow-up: Does this guarantee strong consistency?**
No. A concurrent reader can repopulate old data. Consider version checks, reliable change events, or bypassing the cache for consistency-critical reads.

### 44. What are cache stampede, penetration, and avalanche? [Intermediate]

**Answer:** A stampede is many requests rebuilding the same missing key. Penetration is repeated requests for nonexistent data. An avalanche is widespread expiration or loss of cache capacity.

**Example:** Mitigate simultaneous expiration with a TTL of `300 + random(0, 60)` seconds. Use request coalescing for stampedes and short negative caching for nonexistent records.

**Follow-up: What is a risk of negative caching?**
Newly created data can appear missing until the cached absence expires or is invalidated.

### 45. What are eviction policies? [Intermediate]

**Answer:** At a configured memory threshold, Redis selects keys to remove according to its policy or rejects memory-growing writes.

**Example:**
```text
maxmemory 1gb
maxmemory-policy allkeys-lfu
```
This favors retaining frequently accessed keys.

**Follow-up: How do expiration and eviction differ?**
Expiration follows a key's lifetime; eviction responds to memory pressure.

### 46. What is the difference between RDB and AOF? [Intermediate]

**Answer:** RDB creates point-in-time snapshots. AOF records write operations for replay. Recovery characteristics and potential data loss depend on configuration.

**Example:** An `everysec` AOF policy commonly has a potential loss window of around one second under normal conditions.

**Follow-up: Does replication replace persistence or backups?**
No. Replication can propagate accidental deletion and does not provide independent historical recovery.

### 47. How do Sentinel and Redis Cluster differ? [Advanced]

**Answer:** Sentinel monitors a non-sharded deployment and coordinates failover. Cluster distributes keys across hash slots and supports failover when appropriately replicated.

**Example:** Use Cluster when data or throughput must be spread across multiple primaries.

**Follow-up: Can any multi-key operation span Cluster nodes?**
Many require keys in the same slot. Hash tags such as `cart:{42}:items` and `cart:{42}:total` colocate related keys.

### 48. How do you implement a distributed lock? [Advanced]

**Answer:** A basic single-instance lease uses an atomic conditional set, expiration, and unique ownership token.

**Example:**
```redis
SET lock:product:101 unique-owner-token NX PX 5000
```
Release it atomically only if the stored token still matches the owner.

**Follow-up: What if processing exceeds five seconds?**
Another worker can acquire the expired lease. Use carefully designed renewal and fencing where needed; a basic Redis lease alone cannot guarantee correctness during pauses or failovers.

### 49. How do you implement rate limiting? [Advanced]

**Answer:** A fixed-window limiter counts requests per identity and window. Increment and expiry initialization should be atomic, typically through a Lua script.

**Example:** Increment `rate:user:42:<minute>`, initialize expiration when created, and allow requests while the count is at most 100.

**Follow-up: What is the weakness of fixed windows?**
A client can burst at the end of one window and the start of the next. Sliding-window or token-bucket algorithms smooth this behavior.

### 50. What do you do if Redis fails during peak traffic? [Advanced]

**Answer:** Distinguish disposable cache data from correctness-critical dependencies. For an ordinary cache, use short timeouts, bounded retries, circuit breaking, request coalescing, and database load protection.

**Example:** Serve permitted stale product data while limiting database concurrency. Restore cache traffic gradually and warm popular keys.

**Follow-up: Should all failures fall back directly to the database?**
No. Unrestricted fallback can overload the database. Use controlled fallback, load shedding, and explicit behavior for critical operations.

## Official references

- [Docker build best practices](https://docs.docker.com/build/building/best-practices/): layer caching and build context guidance.
- [Docker multi-stage builds](https://docs.docker.com/build/building/multi-stage/): separating build and runtime stages.
- [Docker volumes](https://docs.docker.com/engine/storage/volumes): persistent container storage.
- [Kubernetes workloads](https://kubernetes.io/docs/concepts/workloads/): workload controllers.
- [Kubernetes probes](https://kubernetes.io/docs/concepts/workloads/pods/probes/): startup, readiness, and liveness behavior.
- [Kubernetes resources](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/): requests and limits.
- [AWS IAM best practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html): temporary credentials and least privilege.
- [RDS Multi-AZ](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Concepts.MultiAZ.html): instance versus cluster standby behavior.
- [Redis eviction](https://redis.io/docs/latest/reference/eviction/): memory policies.
- [Redis persistence](https://redis.io/docs/latest/operate/oss_and_stack/management/persistence/): RDB and AOF tradeoffs.
- [Redis distributed locks](https://redis.io/docs/latest/develop/clients/patterns/distributed-locks/): lock ownership and safety considerations.
