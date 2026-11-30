# Other important Core Java topics with examples

Baseline: **Java 17**. These independent snippets supplement the [50-question guide](CORE_JAVA_INTERVIEW_QUESTIONS.md), [collections and streams guide](STREAMS_AND_COLLECTIONS.md), and [concurrency guide](CONCURRENCY_AND_MULTITHREADING.md). Place statements inside methods; catch or declare checked exceptions. Imports are shown where useful.

## 1. Immutability and defensive copying

Immutable objects simplify reasoning and sharing. Final fields prevent reassignment, but referenced objects may still be mutable.

```java
import java.util.List;

record Team(String name, List<String> members) {
    Team {
        members = List.copyOf(members);
    }
}
```

The list is copied and unmodifiable, and strings are immutable. Mutable element types would need their own ownership or copying policy. Records generate component-based equality; they do not make arbitrary component objects deeply immutable.

**Interview follow-up:** What changes if `members` contains mutable employee objects?

## 2. Equality, hashing, and mutable keys

Equal objects must have equal hash codes. Hash collisions do not imply equality.

```java
record CustomerKey(long id) { }

java.util.Map<CustomerKey, String> names = new java.util.HashMap<>();
names.put(new CustomerKey(10), "Ada");
System.out.println(names.get(new CustomerKey(10))); // Ada
```

Do not change fields used by equality or hashing while an object is stored as a hash key. Arrays use identity-based `equals()`; use `Arrays.equals()` for array contents. Tree collections use comparison rather than hashing to determine key uniqueness.

## 3. Generics, invariance, and PECS

`List<Integer>` is not a `List<Number>`. Use producer-extends and consumer-super when designing flexible APIs.

```java
static <T> void copy(java.util.List<? extends T> source,
                     java.util.List<? super T> target) {
    for (T item : source) target.add(item);
}

// Inside a caller:
java.util.List<Integer> source = java.util.List.of(1, 2);
java.util.List<Number> target = new java.util.ArrayList<>();
copy(source, target);
System.out.println(target); // [1, 2]
```

Type erasure removes most runtime type-argument information. Avoid raw collections, which bypass checks and can produce delayed `ClassCastException` failures.

## 4. Exceptions, causes, and resource ownership

Use try-with-resources for resources implementing `AutoCloseable`. Preserve the original exception cause when translating failures.

```java
static String firstLine(java.nio.file.Path path) throws java.io.IOException {
    try (java.io.BufferedReader reader = java.nio.file.Files.newBufferedReader(path)) {
        return reader.readLine();
    }
}
```

Resources close in reverse declaration order. If both the body and close fail, close failures are suppressed behind the body exception. Do not return from `finally`, because it can discard a result or failure. Document whether your method closes a caller-provided resource; do not assume ownership.

## 5. `Optional` and missing values

```java
java.util.Optional<String> name = java.util.Optional.empty();
String label = name.map(String::trim)
    .filter(value -> !value.isEmpty())
    .orElseGet(() -> "guest");
System.out.println(label); // guest
```

Use `Optional` primarily for return values with meaningful absence. `orElse(expression)` evaluates its expression eagerly; `orElseGet(supplier)` computes a fallback only when empty. Avoid returning null in place of an optional or calling `get()` without establishing presence.

## 6. Date and time semantics

Choose a type based on meaning: `LocalDate` for a calendar date, `Instant` for a point on the timeline, `ZonedDateTime` for date-time with zone rules, and `LocalDateTime` for date and time without a zone.

```java
import java.time.*;

Instant instant = Instant.parse("2026-01-01T00:00:00Z");
ZonedDateTime india = instant.atZone(ZoneId.of("Asia/Kolkata"));
System.out.println(india.toLocalTime()); // 05:30

LocalDate date = LocalDate.of(2026, 1, 31);
System.out.println(date.plusMonths(1)); // 2026-02-28
```

A calendar day is not always 24 hours in zones with daylight-saving transitions. `Period` models calendar amounts; `Duration` models time-based amounts. Resolve ambiguous or nonexistent local times deliberately. Use `Clock` injection when code needs a controllable current time in tests.

## 7. Decimal arithmetic and rounding

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

BigDecimal amount = new BigDecimal("10.00");
BigDecimal share = amount.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);
System.out.println(share); // 3.33
```

Avoid constructing decimals from binary floating-point literals when exact decimal input is intended. Define currency, scale, and rounding policy. `BigDecimal.equals()` includes scale; `compareTo()` compares numeric value. Floating-point is still appropriate for many approximate scientific computations.

## 8. JVM memory, GC, and retention

Thread stacks contain execution frames; objects are conceptually allocated on the heap. Runtime optimizations may eliminate allocations. Garbage collection reclaims unreachable objects, with no promise of immediate reclamation.

```java
class Cache {
    private final java.util.Map<String, byte[]> entries = new java.util.HashMap<>();
    void put(String key, byte[] value) { entries.put(key, value); }
    void invalidate(String key) { entries.remove(key); }
}
```

This cache retains arrays while entries remain reachable; production cache design needs capacity and eviction rules. A memory leak can be reachable but no-longer-useful data. Use heap dumps and retained-reference analysis to distinguish retention from high temporary allocation. GC does not replace closing files, sockets, or database connections.

## 9. Class loading and initialization

Loading brings a class definition into the JVM. Linking includes verification, preparation, and resolution, which may occur lazily. Initialization executes static initializers when required by active use.

```java
class Example {
    static final int CONSTANT = 42;
    static { System.out.println("initialized"); }
    static int value() { return 42; }
}

System.out.println(Example.CONSTANT); // Constant access need not initialize Example.
System.out.println(Example.value());  // Triggers initialization if needed.
```

Class identity includes its defining class loader. Two classes with the same name from different defining loaders can be distinct types. Static initialization failures can leave a class unusable for later active uses in that loader.

## 10. Serialization and `transient`

Java object serialization writes supported object graphs. `transient` excludes an instance field from default serialization; it does not encrypt data or prevent custom code from writing it.

```java
class Session implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final String user;
    private transient String token;
    Session(String user, String token) {
        this.user = user;
        this.token = token;
    }
}
```

Under default serialization, `token` is absent and becomes null when read back. Static fields are class state and are not part of default instance serialization. Avoid native deserialization of untrusted data; prefer explicit, validated data formats at service boundaries. `serialVersionUID` participates in compatibility checks but does not make arbitrary class changes compatible.

## 11. Reflection and annotations

Reflection inspects types and invokes members dynamically. Runtime-retained annotations provide metadata that frameworks can inspect; annotations do not execute behavior by themselves.

```java
import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface Label { String value(); }

@Label("billing")
class BillingService { }

// Inside a method:
Label label = BillingService.class.getAnnotation(Label.class);
System.out.println(label.value()); // billing
```

Use reflection only when dynamic behavior is needed. It reduces compile-time checking, and module access rules can restrict reflective access. Do not assume `setAccessible(true)` bypasses all boundaries.

## 12. Enums and sealed hierarchies

Enums represent a closed set of named instances. Sealed types restrict which types can directly extend or implement them.

```java
enum Status { NEW, APPROVED, REJECTED }

sealed interface Result permits Success, Failure { }
record Success(String value) implements Result { }
record Failure(String reason) implements Result { }
```

Direct permitted subclasses must declare an appropriate continuation policy: final, sealed, or non-sealed. Records are implicitly final. Use sealed types when a controlled family of variants is useful; use ordinary interfaces when independent extension is intended. This example does not require preview features.

## 13. File I/O, charsets, and large inputs

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.stream.Stream;

try (Stream<String> lines = Files.lines(Path.of("input.txt"), StandardCharsets.UTF_8)) {
    long nonBlank = lines.filter(line -> !line.isBlank()).count();
    System.out.println(nonBlank);
}
```

Specify encoding when exchanging text. `readAllLines()` loads the full file; streaming reduces retained data for operations such as this count, although a single huge line still requires memory. File streams must be closed even after a short-circuiting terminal operation. Handle malformed data and I/O failures according to the application contract.

## 14. Complexity and measurement

```java
java.util.Set<String> allowed = new java.util.HashSet<>(java.util.List.of("A", "B"));
long matches = java.util.List.of("A", "C", "B").stream()
    .filter(allowed::contains)
    .count();
System.out.println(matches); // 2
```

With suitable hashing, building a set of m allowed items and checking n inputs has expected O(m + n) cost, versus O(m × n) for repeated linear list membership checks. Account for memory, input size, and construction overhead. JVM warmup, dead-code elimination, and GC can distort ad hoc timings; use a proper benchmark harness for performance claims.

## 15. Design principles interviewers expect

- **Encapsulation:** protect invariants, not merely fields with getters and setters.
- **Composition:** inject replaceable behavior rather than inheriting solely for code reuse.
- **Substitutability:** a subtype should honor the contract callers expect from its parent.
- **Dependency inversion:** business logic should depend on a meaningful abstraction when implementations vary.

```java
interface Discount { long apply(long cents); }
class Checkout {
    private final Discount discount;
    Checkout(Discount discount) { this.discount = discount; }
    long total(long cents) { return discount.apply(cents); }
}

Checkout checkout = new Checkout(cents -> cents * 90 / 100);
System.out.println(checkout.total(1000)); // 900
```

This small example lets pricing vary independently. Real pricing must define rounding, valid input ranges, and overflow behavior.

## Practice prompts

1. Explain why a final list field can still expose mutable state.
2. Compare `HashMap` and `TreeMap` when a comparator treats unequal objects as equal.
3. Model a birthday and a globally timestamped audit event with appropriate date-time types.
4. Diagnose an unbounded static cache using retained references rather than guessing a GC setting.
5. Explain why adding threads does not fix a slow shared downstream service.
6. Design a resource-owning API and state exactly who closes each resource.
