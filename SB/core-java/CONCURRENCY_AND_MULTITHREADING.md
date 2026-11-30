# Java concurrency and multithreading with examples

Baseline: **Java 17**, JDK APIs only. Snippets are independent: put statements inside a method and helper types at class or file scope. Catch or declare checked exceptions such as `InterruptedException` and `ExecutionException`. Assume these imports where needed:

```java
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
```

## 1. Process, thread, concurrency, and parallelism

A process has its own execution environment. Threads within a JVM share heap objects but have separate execution stacks. **Concurrency** means tasks make progress over overlapping periods. **Parallelism** means tasks execute simultaneously, requiring suitable execution resources.

```java
Thread worker = new Thread(() -> System.out.println("worker"), "report-worker");
worker.start();
System.out.println("main");
worker.join();
System.out.println("done");
```

`worker` and `main` can print in either order; `done` prints after both. Two threads do not guarantee execution on two CPU cores.

## 2. `start()` versus `run()`

`start()` schedules execution on a new thread and can be called only once per `Thread` instance. Calling `run()` directly is an ordinary method call on the current thread.

```java
Thread task = new Thread(
    () -> System.out.println(Thread.currentThread().getName()), "background");
task.run();   // Prints the caller's thread name, usually main.
task.start(); // Prints background.
task.join();
// task.start(); // Throws IllegalThreadStateException: cannot restart.
```

Prefer describing work with `Runnable` or `Callable` and using an executor for application task management.

## 3. Thread states

| State | Meaning |
| --- | --- |
| `NEW` | Created, not started |
| `RUNNABLE` | Executing or eligible for execution, possibly awaiting OS resources |
| `BLOCKED` | Waiting to acquire an intrinsic monitor |
| `WAITING` | Waiting without a timeout, such as untimed `wait()` or `join()` |
| `TIMED_WAITING` | Timed waiting, such as `sleep()` |
| `TERMINATED` | Execution finished |

```java
Thread task = new Thread(() -> { });
System.out.println(task.getState()); // NEW
task.start();
task.join();
System.out.println(task.getState()); // TERMINATED
```

State inspection is a snapshot, not a coordination mechanism. Waiting on `ReentrantLock` is not necessarily reported as `BLOCKED`; that state specifically concerns intrinsic monitors.

## 4. Race conditions and compound operations

A race condition occurs when correctness depends on uncontrolled timing. `count++` consists of reading, computing, and writing; concurrent executions can overwrite each other's updates.

```java
class UnsafeCounter {
    private int count;
    void increment() { count++; }
    int get() { return count; }
}
```

Two threads can both read 5 and both write 6, losing an increment. The incorrect result is possible, not guaranteed on every run. Making `count` volatile does not make the increment atomic.

## 5. `synchronized`: mutual exclusion and visibility

```java
class Counter {
    private int count;
    synchronized void increment() { count++; }
    synchronized int get() { return count; }
}
```

Only one thread can hold a particular object's monitor at a time. Releasing a monitor happens-before a subsequent acquisition of that monitor, making preceding writes visible to that acquiring thread.

Instance synchronized methods lock `this`; static synchronized methods lock the class object. They are different locks. Every relevant access must obey the same locking policy. Keep critical sections small and avoid slow network calls while holding locks.

## 6. Java Memory Model and happens-before

Happens-before rules define ordering and visibility guarantees, rather than relying on assumptions about processor caches. Important relationships include:

- Unlocking a monitor → subsequently locking the same monitor.
- Writing a volatile field → a subsequent read of that field.
- Actions before `Thread.start()` → actions in the started thread.
- Actions in a thread → another thread's successful return from `join()`.
- Actions in a submitted task → actions after successfully obtaining its result through `Future.get()`.

```java
int[] answer = {0};
Thread task = new Thread(() -> answer[0] = 42);
task.start();
task.join();
System.out.println(answer[0]); // 42: join establishes visibility.
```

Sleeping for an arbitrary duration establishes no such guarantee.

## 7. `volatile` for a stop flag

```java
class Worker implements Runnable {
    private volatile boolean running = true;
    void stop() { running = false; }
    public void run() {
        while (running) {
            Thread.onSpinWait();
        }
    }
}
```

The volatile flag makes a stop request visible. This example spins and consumes CPU; real workers usually block on a queue or use interruptible operations. Volatile does not protect invariants spanning several variables or make a referenced mutable list thread-safe.

## 8. Atomic classes and compare-and-set

Atomic classes provide operations on one variable without requiring your own explicit lock.

```java
AtomicInteger counter = new AtomicInteger();
System.out.println(counter.incrementAndGet()); // 1
System.out.println(counter.compareAndSet(1, 10)); // true
System.out.println(counter.get()); // 10
```

For a conditional decrement, retry if another thread changed the value:

```java
static boolean reserve(AtomicInteger stock) {
    while (true) {
        int current = stock.get();
        if (current <= 0) return false;
        if (stock.compareAndSet(current, current - 1)) return true;
    }
}
```

Update functions used by atomic retry APIs must tolerate repeated evaluation; avoid sending messages or charging customers inside them. CAS compares the current value, not its history; algorithms sensitive to an A→B→A transition may need versioning, such as `AtomicStampedReference`.

## 9. `AtomicLong` versus `LongAdder`

```java
LongAdder requests = new LongAdder();
requests.increment();
requests.add(4);
System.out.println(requests.sum()); // 5 when no updates are concurrent
```

`LongAdder` spreads updates to reduce contention and suits metrics. Its sum is not an atomic snapshot during concurrent updates. Use an atomic variable or lock when exact conditional transitions are needed, such as enforcing an inventory limit.

## 10. `ReentrantLock` and `tryLock()`

Use an explicit lock when you need timed acquisition, interruptible acquisition, or multiple condition queues. Always release a successfully acquired lock in `finally`.

```java
Lock lock = new ReentrantLock();
if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {
    try {
        System.out.println("protected work");
    } finally {
        lock.unlock();
    }
} else {
    System.out.println("busy: retry or report failure");
}
```

Both intrinsic monitors and `ReentrantLock` support reentrancy. Fair lock policies can reduce barging but may reduce throughput; they do not guarantee OS scheduling fairness.

## 11. `wait()`, `notifyAll()`, and `Condition`

Wait for a predicate under its protecting lock, always in a loop:

```java
class Gate {
    private boolean open;
    synchronized void await() throws InterruptedException {
        while (!open) wait();
    }
    synchronized void open() {
        open = true;
        notifyAll();
    }
}
```

`wait()` releases the target monitor and reacquires it before returning. The loop handles spurious wakeups and changes before reacquisition. `notifyAll()` wakes waiters but does not release the monitor immediately. `sleep()` releases no held monitor. With explicit locks, `Condition.await()` and `signalAll()` play similar roles and require the associated lock.

## 12. Producer-consumer with `BlockingQueue`

A blocking queue handles coordination and publication between producers and consumers. A bounded queue limits buffered work and makes producers wait when full.

```java
BlockingQueue<String> queue = new ArrayBlockingQueue<>(10);
Thread consumer = new Thread(() -> {
    try {
        String item;
        while (!(item = queue.take()).equals("STOP")) {
            System.out.println(item);
        }
    } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
    }
});
consumer.start();
queue.put("order-1");
queue.put("order-2");
queue.put("STOP");
consumer.join();
// Prints order-1, then order-2.
```

This example has one consumer and reserves `STOP` as a control value. Multiple consumers need an appropriate termination protocol, such as one stop marker per consumer. Handle failed consumers so producers cannot block forever on a full queue.

## 13. `Runnable`, `Callable`, and `Future`

```java
ExecutorService pool = Executors.newFixedThreadPool(2);
try {
    Callable<Integer> calculation = () -> 21 * 2;
    Future<Integer> future = pool.submit(calculation);
    System.out.println(future.get(1, TimeUnit.SECONDS)); // 42
} finally {
    pool.shutdown();
}
```

`Runnable` has no return value and cannot declare checked exceptions. `Callable` returns a value and may throw checked exceptions. `Future.get()` waits for the result and exposes task failure through `ExecutionException`. A timeout stops waiting; it does not automatically cancel the task.

`submit()` captures task exceptions in the returned future. Ignoring that future can hide failures. Calling `get()` immediately after each submission also serializes the caller's waiting pattern; submit independent work first when appropriate.

## 14. Thread pool sizing and bounded queues

`newFixedThreadPool()` uses an unbounded task queue. A fixed number of workers does not bound pending work. Configure queue capacity and rejection behavior when overload matters:

```java
ThreadPoolExecutor pool = new ThreadPoolExecutor(
    2, 4, 30, TimeUnit.SECONDS,
    new ArrayBlockingQueue<>(100),
    new ThreadPoolExecutor.AbortPolicy());
try {
    pool.execute(() -> System.out.println("task"));
} finally {
    pool.shutdown();
}
```

With this queue, tasks fill core workers first, then the queue, then additional workers up to the maximum. When all capacity is exhausted, `AbortPolicy` throws `RejectedExecutionException`. Handle rejection according to the application contract.

CPU-bound work often starts with a pool near available CPU capacity; blocking workloads require measurement against downstream limits. Do not solve slow dependencies by adding unlimited threads. Tasks waiting for subtasks submitted to the same saturated pool can starve or deadlock.

## 15. Executor shutdown

`shutdown()` rejects new tasks and allows submitted work to complete. `shutdownNow()` attempts to interrupt active tasks and returns tasks that never started. Neither forcibly terminates code that ignores cancellation.

```java
static void shutdownAndAwait(ExecutorService pool) {
    pool.shutdown();
    try {
        if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
            pool.shutdownNow();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Workers did not terminate");
            }
        }
    } catch (InterruptedException interrupted) {
        pool.shutdownNow();
        Thread.currentThread().interrupt();
    }
}
```

Java 17 executors require explicit lifecycle management; they cannot be used as try-with-resources resources on this baseline.

## 16. Interruption and cancellation

Interruption is cooperative. Propagate `InterruptedException` when possible. If a method handles it locally, restore the flag and honor cancellation.

```java
static void delayedTask() {
    try {
        Thread.sleep(1000);
    } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
        return;
    }
    System.out.println("completed");
}
```

`isInterrupted()` inspects without clearing; `Thread.interrupted()` checks and clears the current thread's flag. `Future.cancel(true)` requests interruption when supported, but success does not prove the underlying work has stopped. Configure timeouts on external operations too.

## 17. Compose asynchronous work with `CompletableFuture`

```java
ExecutorService pool = Executors.newFixedThreadPool(2);
try {
    CompletableFuture<Integer> price = CompletableFuture.supplyAsync(() -> 100, pool);
    CompletableFuture<Integer> shipping = CompletableFuture.supplyAsync(() -> 10, pool);
    CompletableFuture<Integer> total = price.thenCombine(shipping, Integer::sum);
    System.out.println(total.join()); // 110
} finally {
    pool.shutdown();
}
```

- `thenApply()`: transform a completed value.
- `thenCompose()`: flatten a transformation that returns another completion stage.
- `thenCombine()`: combine two independent results.
- `allOf()`: complete after all supplied futures complete; retrieve their values separately.
- `exceptionally()`: replace a failed result with a fallback.
- `whenComplete()`: observe success or failure, typically for logging or cleanup.

```java
CompletableFuture<String> label = CompletableFuture.completedFuture(42)
    .thenCompose(id -> CompletableFuture.completedFuture("Order-" + id));
System.out.println(label.join()); // Order-42
```

Non-async continuations may run on the completing thread. Async operations without an explicit executor normally use the common pool. `join()` wraps failure in unchecked `CompletionException`; `get()` uses checked exceptions. `orTimeout()` completes exceptionally on timeout but does not guarantee cancellation of underlying work. Never turn every failure into a success-shaped fallback without a business reason.

## 18. `CountDownLatch`: wait for a fixed number of events

```java
CountDownLatch finished = new CountDownLatch(2);
Runnable task = () -> {
    try {
        System.out.println("working");
    } finally {
        finished.countDown();
    }
};
Thread first = new Thread(task);
Thread second = new Thread(task);
first.start();
second.start();
if (!finished.await(2, TimeUnit.SECONDS)) {
    throw new IllegalStateException("Timed out");
}
first.join();
second.join();
```

A latch is one-shot and cannot be reset. Decrement in `finally` when completion, including failure, should release waiters. A zero latch count does not itself mean tasks succeeded; collect their failures separately.

## 19. `CyclicBarrier`, `Phaser`, and `Semaphore`

| Tool | Purpose | Typical use |
| --- | --- | --- |
| `CountDownLatch` | Wait for a fixed count to reach zero | Wait for startup tasks |
| `CyclicBarrier` | Reusable rendezvous for a fixed number of parties | Coordinate computation rounds |
| `Phaser` | Coordinate phases with dynamic registration | Multi-stage tasks with changing participants |
| `Semaphore` | Limit simultaneous access using permits | Bound concurrent calls to a dependency |

```java
Semaphore permits = new Semaphore(3);
permits.acquire();
try {
    System.out.println("call dependency");
} finally {
    permits.release();
}
```

Place `acquire()` before the `try` so an interrupted acquisition does not lead to releasing an unacquired permit. A semaphore limits concurrency, not requests per second. Barrier participants need failure and timeout handling so one missing participant does not strand the rest.

## 20. Concurrent collections

```java
ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();
counts.computeIfAbsent("success", key -> new LongAdder()).increment();
System.out.println(counts.get("success").sum()); // 1 without concurrent updates
```

`ConcurrentHashMap` offers atomic per-key operations and rejects null keys and values. Its iterators are weakly consistent, not atomic snapshots. The example assumes counters are retained; concurrent removal can detach a counter while another thread updates it.

Other useful choices:

- `CopyOnWriteArrayList`: snapshot iteration for small, read-heavy collections; writes copy the backing array.
- `ConcurrentLinkedQueue`: concurrent non-blocking queue; `poll()` does not wait for work.
- `ArrayBlockingQueue`: bounded blocking producer-consumer queue.
- `Collections.synchronizedList()`: synchronized individual methods; iteration and compound actions require synchronization on the wrapper.

Thread-safe containers do not automatically make mutable elements or multi-step business operations thread-safe.

## 21. `ReadWriteLock` and `StampedLock`

A read/write lock permits concurrent readers while giving writers exclusive access.

```java
class Catalog {
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, String> data = new HashMap<>();

    String get(String key) {
        lock.readLock().lock();
        try { return data.get(key); }
        finally { lock.readLock().unlock(); }
    }
    void put(String key, String value) {
        lock.writeLock().lock();
        try { data.put(key, value); }
        finally { lock.writeLock().unlock(); }
    }
}
```

This is useful only when read concurrency outweighs lock overhead. Upgrading a held read lock to a write lock can deadlock. `StampedLock` offers optimistic reads that must be validated and retried under a read lock if invalid; it is not reentrant and requires careful handling of speculative reads.

## 22. Deadlock, livelock, and starvation

**Deadlock:** a cycle of threads waits for resources held by each other. Prevent it with a consistent global lock order or a design avoiding nested locks.

```java
class Pair {
    private final Object first = new Object();
    private final Object second = new Object();
    void update() {
        synchronized (first) {
            synchronized (second) {
                // Every path must acquire these locks in this order.
            }
        }
    }
}
```

**Livelock:** threads keep reacting or retrying but make no useful progress. Use bounded retries, backoff, or an ownership rule.

**Starvation:** a task repeatedly loses access to execution capacity or resources. Inspect scheduling, queue lengths, long lock holds, and pool saturation. A system can have starvation without a monitor deadlock.

## 23. `ThreadLocal` and pooled threads

`ThreadLocal` gives each thread its own associated value; it does not copy context automatically between executor tasks.

```java
private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();

static void handle(String id) {
    REQUEST_ID.set(id);
    try {
        System.out.println(REQUEST_ID.get());
    } finally {
        REQUEST_ID.remove();
    }
}
```

Clean up task-scoped values because pooled threads are reused. Otherwise data can leak between requests and retained values can waste memory. Pass context explicitly when that makes ownership clearer. `InheritableThreadLocal` does not solve general executor context propagation.

## 24. Safe publication and singleton initialization

Safe publication ensures a receiving thread can observe properly initialized state. Class initialization, locks, volatile references, and concurrent handoff mechanisms provide useful guarantees.

```java
class Settings {
    private Settings() { }
    private static class Holder {
        static final Settings INSTANCE = new Settings();
    }
    static Settings instance() { return Holder.INSTANCE; }
}
```

The holder uses class initialization for lazy, safe construction. Avoid leaking `this` during construction. Double-checked locking needs a volatile instance reference. Safe construction does not make subsequent mutable methods thread-safe, and a singleton is scoped to its defining class loader rather than an entire deployment cluster.

## 25. Scheduling recurring work

```java
ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
try {
    ScheduledFuture<?> once = scheduler.schedule(
        () -> System.out.println("scheduled"), 10, TimeUnit.MILLISECONDS);
    once.get();
} finally {
    scheduler.shutdown();
}
```

`scheduleAtFixedRate()` targets a regular cadence. `scheduleWithFixedDelay()` waits the delay after one execution finishes before starting the next. Executions of the same periodic task do not overlap, but slow fixed-rate tasks can start late. If an execution throws, subsequent executions of that periodic task are suppressed; observe failures and define recovery deliberately.

## 26. Fork/join and parallel streams

Fork/join suits recursive, divisible CPU work and uses work stealing. Parallel streams commonly share the fork/join common pool.

```java
long sum = LongStream.rangeClosed(1, 100_000)
    .parallel()
    .map(n -> n * n)
    .sum();
System.out.println(sum); // 333338333350000
```

Add `import java.util.stream.LongStream;` for this snippet. Keep functions stateless and reductions associative. Avoid shared mutable accumulators and blocking dependency calls on the common pool. Benchmark before choosing parallel execution; small workloads often lose to coordination overhead.

## 27. Diagnosing concurrency problems

Start from a symptom and gather evidence:

| Symptom | What to inspect |
| --- | --- |
| Requests hang | Repeated thread dumps, lock owners, external calls, missing timeouts |
| High CPU, little progress | Hot thread stacks, retry loops, spinning, allocation pressure |
| Growing latency and memory | Pool active count, queue depth, task duration, downstream limits |
| Incorrect counts | Read-modify-write races and incomplete synchronization |
| Shutdown hangs | Ignored interrupts, blocked I/O, leaked executors |

For an accessible local JVM, JDK commands such as `jcmd <pid> Thread.print` can capture thread information. A single dump is a snapshot; compare multiple samples. Use Java Flight Recorder for time-based evidence when needed. Avoid logging secrets from task context.

## 28. Interview scenarios and suggested answers

1. **Two threads decrement the last stock item.** Use one atomic conditional transition or a lock guarding check-and-decrement. Across services, enforce the invariant in the shared transactional system.
2. **A service calls price and shipping independently.** Submit both, combine with `thenCombine()`, configure dependency timeouts, define failure behavior, and use bounded execution capacity.
3. **A producer is faster than consumers.** Use a bounded queue and an explicit waiting, rejection, or load-shedding policy. Monitor backlog and consumer failures.
4. **You need request statistics under contention.** Consider `LongAdder`; explain why its concurrent sum is unsuitable for an exact capacity constraint.
5. **Several fields must change together.** Guard the full invariant with one lock, or replace one immutable state object atomically. Separate atomic fields do not make their combined update atomic.
6. **A task submits a child to its own single-worker pool and calls `get()`.** The child cannot start while the parent holds the only worker. Restructure the computation or use non-blocking composition with appropriate capacity.

## Run the companion demo

[ConcurrencyDemo.java](ConcurrencyDemo.java) demonstrates exact atomic increments, a bounded producer-consumer queue, and independent asynchronous result composition. From this folder:

```sh
javac --release 17 -d /tmp/core-java-concurrency-demo ConcurrencyDemo.java
java -cp /tmp/core-java-concurrency-demo ConcurrencyDemo
```

Expected output:

```text
Atomic count: 40000
Consumed sum: 55
Combined total: 110
```

The output order is deterministic because the main method waits for each demonstration. Thread scheduling inside each demonstration remains concurrent. See also [other important Core Java topics](OTHER_IMPORTANT_TOPICS.md).
