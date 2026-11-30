# 50 Core Java interview questions and answers with examples

Baseline: **Java 17**, without frameworks or external libraries. These are independent teaching snippets, not one combined application. Statements belong inside a method unless shown in a class declaration. Where used, assume imports from `java.util.*`, `java.util.stream.*`, `java.util.function.*`, `java.util.concurrent.*`, `java.util.concurrent.atomic.*`, `java.io.*`, `java.nio.file.*`, and `java.math.*`. Checked exceptions must be caught or declared by the enclosing method. Error examples are explicitly marked.

## Language fundamentals

### 1. How do the JDK, JVM, and runtime environment differ?

**Answer:** The JDK supplies development tools such as `javac`, plus a runtime. The JVM executes Java bytecode and provides services such as memory management. The runtime environment includes the JVM and libraries needed to run programs. A separately distributed JRE is a packaging choice; do not assume every modern JDK vendor ships one.

**Example:** Save this as `Hello.java`:

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, Java");
    }
}
```

Run `javac Hello.java`, then `java Hello`. Compilation produces bytecode; the JVM executes it, potentially compiling hot code to native instructions with a JIT compiler. Portability still depends on the target Java version and any native or operating-system dependencies.

### 2. What is the difference between primitive and reference types?

**Answer:** A primitive variable holds a primitive value. A reference variable holds a reference to an object, or `null`. Assigning a reference copies the reference, so two variables can refer to the same mutable object. Fields have default values; local variables must be definitely assigned before use.

**Example:**

```java
int a = 10;
int b = a;
b = 20;
System.out.println(a); // 10

int[] first = {10};
int[] second = first;
second[0] = 20;
System.out.println(first[0]); // 20
```

**Trap:** A reference is not the object itself, and Java does not expose it as a directly manipulable memory address.

### 3. Is Java pass-by-value or pass-by-reference?

**Answer:** Java is always pass-by-value. For an object argument, the copied value is a reference. A method can mutate the referenced object, but reassigning its parameter does not reassign the caller's variable.

**Example:**

```java
static void change(List<String> values) {
    values.add("B");
    values = new ArrayList<>(); // Changes only the local parameter.
    values.add("C");
}

// Inside a caller:
List<String> names = new ArrayList<>(List.of("A"));
change(names);
System.out.println(names); // [A, B]
```

### 4. What do `==` and `equals()` compare?

**Answer:** For primitives, `==` compares values after applicable numeric promotion. For references, it compares object identity. `equals()` expresses logical equality when the class overrides it; the inherited `Object.equals()` uses identity.

**Example:**

```java
String a = new String("Java");
String b = new String("Java");
System.out.println(a == b);      // false
System.out.println(a.equals(b)); // true
System.out.println(Objects.equals(null, b)); // false

int[] x = {1, 2};
int[] y = {1, 2};
System.out.println(x.equals(y));    // false: arrays inherit identity equality
System.out.println(Arrays.equals(x, y)); // true
```

### 5. What is the difference between `final`, `finally`, and `finalize()`?

**Answer:** `final` restricts reassignment, overriding, or inheritance depending on where it appears. `finally` runs cleanup when control leaves a `try`, including normal return and exception propagation. `finalize()` is a deprecated legacy cleanup hook with unreliable execution; use explicit resource management instead.

**Example:**

```java
final List<String> names = new ArrayList<>();
names.add("Ada"); // Valid: the object is still mutable.
// names = new ArrayList<>(); // Compile error: reference cannot be reassigned.

try {
    System.out.println("work");
} finally {
    System.out.println("cleanup");
}
```

**Trap:** `finally` is not guaranteed after abrupt JVM termination, and a return or exception inside it can mask an earlier result or failure.

### 6. What does `static` mean? When does initialization happen?

**Answer:** A static member belongs to a class rather than an instance. Class initialization executes static field initializers and blocks in textual order, with superclass initialization first. An active use such as calling a static method can trigger initialization; accessing an inlined constant need not do so.

**Example:**

```java
class Ticket {
    static int nextId = 100;
    final int id = nextId++;
}

Ticket first = new Ticket();
Ticket second = new Ticket();
System.out.println(first.id);  // 100
System.out.println(second.id); // 101
```

**Trap:** Shared static mutable state is not automatically thread-safe. A static method cannot directly access an instance field without an instance.

### 7. What are autoboxing and unboxing? What can go wrong?

**Answer:** Autoboxing converts a primitive to its wrapper; unboxing extracts a primitive from a wrapper. Unboxing `null` throws `NullPointerException`. Wrapper identity is unsuitable for numeric equality because caching and allocation affect whether references are identical.

**Example:**

```java
Integer boxed = 42;      // Boxing
int number = boxed;     // Unboxing
Integer missing = null;
int safe = missing == null ? 0 : missing;
// int broken = missing; // Throws NullPointerException.

Integer left = 1000;
Integer right = 1000;
System.out.println(left.equals(right)); // true
```

### 8. How do access modifiers work?

**Answer:** `public` allows access wherever the enclosing type is accessible. `private` restricts access to the enclosing top-level class's nest. Package-private members are accessible in the same package. `protected` also permits subclass access across packages, subject to restrictions on the qualifying reference for instance members.

**Example:**

```java
public class Account {
    private long balance;
    String owner; // Package-private
    protected void audit() { }
    public long balance() { return balance; }
}
```

**Trap:** A subclass in another package cannot access a protected instance member through an arbitrary superclass object. Top-level classes can be public or package-private, not protected or private.

## Object-oriented programming

### 9. What are the four main OOP principles?

**Answer:** Encapsulation protects state and invariants. Abstraction exposes a useful contract. Inheritance models a subtype relationship. Polymorphism allows different implementations to respond through the same contract.

**Example:**

```java
interface Shape { double area(); } // Abstraction

class Circle implements Shape {
    private final double radius; // Encapsulation
    Circle(double radius) {
        if (radius < 0) throw new IllegalArgumentException("negative radius");
        this.radius = radius;
    }
    public double area() { return Math.PI * radius * radius; }
}

Shape shape = new Circle(2); // Subtyping and polymorphism
System.out.println(shape.area());
```

### 10. What is overloading versus overriding?

**Answer:** Overloading uses the same method name with different parameter lists; selection is based on compile-time types. Overriding supplies a subtype implementation of an inherited instance method; runtime dispatch selects the implementation. Return type alone cannot distinguish overloads.

**Example:**

```java
class Printer {
    String print(Object value) { return "object"; }
    String print(String value) { return "string"; }
    String name() { return "base"; }
}
class FastPrinter extends Printer {
    @Override String name() { return "fast"; }
}

Printer printer = new FastPrinter();
Object value = "hello";
System.out.println(printer.print(value)); // object
System.out.println(printer.name());       // fast
```

**Trap:** Static methods are hidden, not overridden. Private methods are not inherited, and final methods cannot be overridden.

### 11. When should you use an interface versus an abstract class?

**Answer:** Use an interface for a capability or contract that unrelated classes can implement. Use an abstract class for shared instance state, constructors, and implementation within a related hierarchy. A class can implement multiple interfaces but extend only one class.

**Example:**

```java
interface Payable {
    long amountInCents();
    default boolean isFree() { return amountInCents() == 0; }
}

abstract class Invoice implements Payable {
    protected final String number;
    Invoice(String number) { this.number = number; }
    abstract String description();
}
```

**Tradeoff:** Default methods support contract evolution, but conflicting inherited defaults may require an explicit override. Interface fields are constants, not per-instance state.

### 12. Why prefer composition over inheritance in many designs?

**Answer:** Composition delegates behavior to another object, allowing it to vary independently. Inheritance is appropriate when the subtype can honor the parent's behavioral contract. Inheriting merely to reuse code can expose unwanted methods and couple a class to parent internals.

**Example:**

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

The pricing policy can change without creating a new checkout subclass.

### 13. How do constructors, `this`, and `super` work?

**Answer:** Constructors initialize new instances and are not inherited or overridden. `this` refers to the current instance; `super` accesses superclass behavior. In Java 17, an explicit `this(...)` or `super(...)` constructor call must be the first statement. If neither is written, the compiler inserts `super()`.

**Example:**

```java
class Person {
    final String name;
    Person(String name) { this.name = name; }
}
class Employee extends Person {
    final int id;
    Employee(String name) { this(name, 0); }
    Employee(String name, int id) {
        super(name);
        this.id = id;
    }
}
```

**Trap:** Calling overridable methods from a constructor may dispatch into a subclass before its fields are initialized.

### 14. How do you create an immutable class?

**Answer:** Prevent observable state changes: restrict subclassing, keep fields private and final, validate constructor input, and make defensive copies of mutable inputs and outputs. A final reference alone does not make the referenced object immutable.

**Example:**

```java
final class Team {
    private final List<String> members;
    Team(List<String> members) {
        this.members = List.copyOf(members);
    }
    List<String> members() { return members; }
}

List<String> source = new ArrayList<>(List.of("Ada"));
Team team = new Team(source);
source.add("Grace");
System.out.println(team.members()); // [Ada]
```

Here strings are immutable. A list of mutable elements would require a suitable copy strategy for those elements too. Avoid allowing `this` to escape during construction.

### 15. What are records, and are they deeply immutable?

**Answer:** Records are concise data carriers with component accessors, a canonical constructor, and generated `equals()`, `hashCode()`, and `toString()`. Records are final, but their components can reference mutable objects. Generated equality compares components; it does not automatically perform deep array comparison.

**Example:**

```java
record Customer(String name, List<String> tags) {
    Customer {
        Objects.requireNonNull(name);
        tags = List.copyOf(tags);
    }
}

Customer customer = new Customer("Ada", List.of("premium"));
System.out.println(customer.name()); // Ada
```

The defensive list copy protects this record because its elements are strings. Records suit value data, while classes offer more control over representation and inheritance.

## Strings and value semantics

### 16. Why is `String` immutable, and what is the string pool?

**Answer:** A string's character content cannot change after construction. This supports safe sharing, stable hash keys, and reuse of literals. String literals and constant string expressions are interned; `intern()` returns a canonical representative with equal content.

**Example:**

```java
String a = "Java";
String b = "Ja" + "va"; // Compile-time constant
String c = new String("Java");
System.out.println(a == b);          // true
System.out.println(a == c);          // false
System.out.println(a == c.intern()); // true

String upper = a.toUpperCase(Locale.ROOT);
System.out.println(a);     // Java
System.out.println(upper); // JAVA
```

Use `equals()` for content regardless of pooling.

### 17. How do `String`, `StringBuilder`, and `StringBuffer` differ?

**Answer:** Strings are immutable. `StringBuilder` is a mutable character sequence without synchronization and is usually suitable for local repeated appends. `StringBuffer` synchronizes individual methods, but a sequence of calls may still need external synchronization to be atomic.

**Example:**

```java
StringBuilder builder = new StringBuilder();
for (int i = 1; i <= 3; i++) {
    builder.append(i).append(',');
}
System.out.println(builder.toString()); // 1,2,3,
```

**Tradeoff:** Repeated immutable concatenation in a growing loop can copy accumulated content many times. Ordinary short concatenation expressions are readable and can be optimized by the compiler/runtime.

### 18. What is the `equals()` and `hashCode()` contract?

**Answer:** Equality must be reflexive, symmetric, transitive, consistent while relevant state is unchanged, and false for `null`. Equal objects must have equal hash codes; unequal objects may share a hash code. Override both methods together when defining value equality.

**Example:**

```java
record EmployeeKey(long id) { } // Generates both methods.

Set<EmployeeKey> keys = new HashSet<>();
keys.add(new EmployeeKey(7));
keys.add(new EmployeeKey(7));
System.out.println(keys.size()); // 1
```

**Trap:** Mutating fields used by equality or hashing while an object is a hash-based key can make lookups fail. Prefer immutable keys.

### 19. What is the difference between shallow and deep copying?

**Answer:** A shallow copy duplicates the outer container or object while retaining references to nested objects. A deep copy also copies the relevant mutable nested state. The required depth depends on the ownership model; immutable objects can safely be shared.

**Example:**

```Java
List<List<Integer>> original = new ArrayList<>();
original.add(new ArrayList<>(List.of(1)));

List<List<Integer>> shallow = new ArrayList<>(original);
List<List<Integer>> deep = original.stream()
    .map(row -> new ArrayList<>(row))
    .collect(Collectors.toList());

original.get(0).add(2);
System.out.println(shallow); // [[1, 2]]
System.out.println(deep);    // [[1]]
```

`Object.clone()` normally performs a shallow field copy; it does not automatically clone an object graph.

### 20. Why use `BigDecimal` for decimal arithmetic?

**Answer:** Binary floating-point cannot exactly represent many decimal fractions. `BigDecimal` represents decimal values with explicit precision and rounding choices. Construct it from decimal strings or suitable `valueOf` calls, and define the rounding policy for division and monetary results.

**Example:**

```java
BigDecimal total = new BigDecimal("0.10").add(new BigDecimal("0.20"));
System.out.println(total); // 0.30
BigDecimal share = BigDecimal.ONE.divide(
    new BigDecimal("3"), 2, RoundingMode.HALF_UP);
System.out.println(share); // 0.33

BigDecimal a = new BigDecimal("1.0");
BigDecimal b = new BigDecimal("1.00");
System.out.println(a.equals(b));       // false: scale differs
System.out.println(a.compareTo(b) == 0); // true: numeric value is equal
```

## Exceptions and resource management

### 21. What are checked and unchecked exceptions?

**Answer:** Checked exceptions must be caught or declared. Runtime exceptions and errors are unchecked. Checked exceptions can express recoverable conditions callers should explicitly consider; runtime exceptions often represent violated preconditions or programming failures. Recoverability depends on context, not only the exception hierarchy.

**Example:**

```java
static String readConfig(Path path) throws IOException {
    return Files.readString(path); // Checked IOException
}

static int positive(int value) {
    if (value <= 0) throw new IllegalArgumentException("must be positive");
    return value;
}
```

**Trap:** Catching `Exception` everywhere can hide defects. `Error` usually indicates serious runtime conditions and is not something ordinary application recovery should broadly swallow.

### 22. How do `throw`, `throws`, and exception chaining differ?

**Answer:** `throw` raises a specific exception. `throws` declares possible checked exceptions in a method signature. Exception chaining wraps a lower-level failure while preserving its cause for diagnosis.

**Example:**

```java
static int parsePort(String text) {
    try {
        return Integer.parseInt(text);
    } catch (NumberFormatException cause) {
        throw new IllegalArgumentException("Invalid port: " + text, cause);
    }
}
```

**Trap:** Replacing an exception with only its message loses the cause and useful stack information. Validate the port range separately if this method represents an actual network port.

### 23. How does try-with-resources work?

**Answer:** It closes `AutoCloseable` resources on scope exit, in reverse declaration order. If the body throws and closing also throws, the body exception remains primary and close failures are recorded as suppressed exceptions. Successfully initialized earlier resources are closed if a later initializer fails.

**Example:**

```java
static String firstLine(Path path) throws IOException {
    try (BufferedReader reader = Files.newBufferedReader(path)) {
        return reader.readLine(); // null for an empty file
    }
}
```

To inspect close failures during diagnosis, use `exception.getSuppressed()`. Try-with-resources also applies to resources such as streams returned by `Files.lines()`.

### 24. What is `Optional`, and how should you use it?

**Answer:** `Optional<T>` represents a present non-null value or absence. It is useful as a return type when absence is expected. Use mapping and explicit fallback behavior instead of unconditional `get()`. It is not a universal replacement for every nullable field or parameter.

**Example:**

```java
static String fallback() {
    System.out.println("computing fallback");
    return "guest";
}

Optional<String> name = Optional.of("Ada");
String first = name.orElse(fallback());    // Calls fallback anyway.
String second = name.orElseGet(() -> fallback()); // Does not call it.
System.out.println(second); // Ada
```

Use `ofNullable()` for potentially null inputs; `Optional.of(null)` throws.

## Collections and generics

### 25. How do `List`, `Set`, and `Map` differ?

**Answer:** A list is an ordered sequence that permits duplicates. A set enforces element uniqueness according to its equality or ordering rules. A map associates unique keys with values and is not a subtype of `Collection`. Ordering and null support depend on the implementation.

**Example:**

```java
List<String> list = List.of("A", "A", "B");
Set<String> set = new HashSet<>(list);
Map<String, Integer> counts = new HashMap<>();
for (String value : list) counts.merge(value, 1, Integer::sum);

System.out.println(list.size());       // 3
System.out.println(set.size());        // 2
System.out.println(counts.get("A")); // 2
```

### 26. When should you use `ArrayList` versus `LinkedList`?

**Answer:** `ArrayList` uses a resizable array: indexed access is O(1), end append is amortized O(1), and middle insertion/removal usually shifts elements in O(n). `LinkedList` is doubly linked: indexed access is O(n), while insertion/removal at a known iterator position or endpoint is O(1).

**Example:**

```java
List<String> indexed = new ArrayList<>(List.of("A", "B"));
System.out.println(indexed.get(1)); // B

Deque<String> queue = new ArrayDeque<>();
queue.addLast("first");
queue.addLast("second");
System.out.println(queue.removeFirst()); // first
```

**Tradeoff:** Finding a linked-list position still costs time. `ArrayList` often benefits from locality; `ArrayDeque` is commonly useful for stacks and queues. Choose by operations, not by the slogan that linked insertion is always faster.

### 27. How does `HashMap` work?

**Answer:** A hash map uses a key's hash to choose a bucket, then checks candidate keys for equality. Collisions share a bucket. Lookup and insertion are expected O(1) with well-distributed hashes; resizing costs extra work. The JDK implementation can turn sufficiently crowded buckets into trees under suitable capacity conditions.

**Example:**

```java
Map<String, Integer> inventory = new HashMap<>();
inventory.put("pen", 10);
Integer previous = inventory.put("pen", 12);
System.out.println(previous);             // 10
System.out.println(inventory.get("pen")); // 12
System.out.println(inventory.get("book")); // null
```

**Trap:** `HashMap` offers no iteration-order guarantee and is not thread-safe. It permits a null key and null values, so `get() == null` alone cannot distinguish absence from a null mapping; use `containsKey()` when needed.

### 28. When should you use `HashMap`, `LinkedHashMap`, or `TreeMap`?

**Answer:** Use `HashMap` for general lookup without ordering requirements. `LinkedHashMap` maintains insertion order by default and can be configured for access order. `TreeMap` sorts keys using natural ordering or a comparator, with O(log n) basic operations and range-query support.

**Example:**

```java
Map<Integer, String> insertionOrder = new LinkedHashMap<>();
insertionOrder.put(2, "B");
insertionOrder.put(1, "A");
System.out.println(insertionOrder.keySet()); // [2, 1]

NavigableMap<Integer, String> sorted = new TreeMap<>(insertionOrder);
System.out.println(sorted.keySet()); // [1, 2]
System.out.println(sorted.ceilingKey(2)); // 2
```

**Trap:** A tree map treats keys whose comparison is zero as the same key. Its comparator should be consistent with `equals()` to honor the general map contract.

### 29. How do `Comparable` and `Comparator` differ?

**Answer:** `Comparable` defines a type's natural ordering through `compareTo()`. `Comparator` defines an external ordering and supports multiple sorting policies. Comparison must obey its ordering contract; careless subtraction can overflow and violate it.

**Example:**

```java
record Candidate(String name, int score) { }
List<Candidate> candidates = new ArrayList<>(List.of(
    new Candidate("Bob", 90), new Candidate("Ada", 90),
    new Candidate("Cara", 80)));

candidates.sort(Comparator.comparingInt(Candidate::score)
    .reversed().thenComparing(Candidate::name));
System.out.println(candidates.get(0).name()); // Ada
```

Use `Integer.compare(a, b)` instead of `a - b` when writing integer comparisons manually.

### 30. What is a fail-fast iterator? How do you remove safely?

**Answer:** Many ordinary collection iterators detect structural changes made outside that iterator and throw `ConcurrentModificationException` on a best-effort basis. This can happen in one thread. It is a bug detector, not a synchronization mechanism or guarantee.

**Example:**

```java
List<Integer> values = new ArrayList<>(List.of(1, 2, 3, 4));
Iterator<Integer> iterator = values.iterator();
while (iterator.hasNext()) {
    if (iterator.next() % 2 == 0) iterator.remove();
}
System.out.println(values); // [1, 3]
// Equivalent for this case: values.removeIf(n -> n % 2 == 0);
```

Concurrent collections have different iterator semantics; `ConcurrentHashMap` iterators are weakly consistent and do not provide an atomic snapshot.

### 31. What is the difference between an unmodifiable view and a copy?

**Answer:** An unmodifiable view prevents mutation through that view but can reflect changes to its backing collection. A copy isolates the outer collection from subsequent structural changes to the source. Neither automatically copies mutable elements.

**Example:**

```java
List<String> source = new ArrayList<>(List.of("A"));
List<String> view = Collections.unmodifiableList(source);
List<String> copy = List.copyOf(source);
source.add("B");
System.out.println(view); // [A, B]
System.out.println(copy); // [A]
```

**Trap:** `Arrays.asList()` is a fixed-size list backed by the array: `set()` works, while `add()` and `remove()` fail. `List.of()` is unmodifiable and rejects null elements.

### 32. What are generics and type erasure?

**Answer:** Generics provide compile-time type checking and reduce casts. Most type arguments are erased in bytecode; casts and bridge methods preserve necessary behavior. A parameterized type does not generally carry its element type as runtime object metadata.

**Example:**

```java
List<String> names = new ArrayList<>();
names.add("Ada");
String name = names.get(0); // No explicit cast.
// names.add(10); // Compile error.

System.out.println(new ArrayList<String>().getClass()
    == new ArrayList<Integer>().getClass()); // true
```

**Trap:** You cannot use `new T()`, `new T[]`, or `instanceof List<String>` for an ordinary type parameter. Raw types bypass useful checks and can cause heap pollution and later `ClassCastException`.

### 33. What does PECS mean for generic wildcards?

**Answer:** Producer Extends, Consumer Super. Use `? extends T` when reading values as `T`, and `? super T` when adding values of type `T`. Generics are invariant: `List<Integer>` is not a subtype of `List<Number>`.

**Example:**

```java
static void copyNumbers(List<? extends Number> source,
                        List<? super Number> target) {
    for (Number value : source) target.add(value);
}

List<Integer> source = List.of(1, 2);
List<Object> target = new ArrayList<>();
copyNumbers(source, target);
System.out.println(target); // [1, 2]
```

You cannot safely add an arbitrary `Number` to a `List<? extends Number>` because its actual element type might be `Integer`. Reading from `? super Number` only guarantees `Object`.

## Lambdas and streams

### 34. What is a functional interface? How do lambdas capture variables?

**Answer:** A functional interface has one abstract method, excluding qualifying public `Object` methods; it may also have default and static methods. A lambda supplies its implementation. Captured local variables must be final or effectively final.

**Example:**

```java
int minimum = 18;
Predicate<Integer> adult = age -> age >= minimum;
Function<String, Integer> length = String::length;
System.out.println(adult.test(21)); // true
System.out.println(length.apply("Java")); // 4
// minimum++; // Compile error if the lambda captures minimum.
```

**Trap:** A captured final reference can still refer to a mutable object. Capturing it provides no thread-safety guarantee. Lambda `this` refers to the enclosing instance, unlike an anonymous class's `this`.

### 35. How do streams differ from collections? What is lazy evaluation?

**Answer:** A collection stores elements; a stream describes a traversal and transformation pipeline. Intermediate operations are lazy and usually run when a terminal operation requests results. A stream is single-use and may short-circuit.

**Example:**

```java
List<String> result = Stream.of("Ada", "Bob", "Anita")
    .filter(name -> name.startsWith("A"))
    .map(String::toUpperCase)
    .limit(1)
    .toList();
System.out.println(result); // [ADA]
```

**Trap:** Do not depend on side effects inside intermediate operations; optimizations may elide work when the result permits it. Java 17's `Stream.toList()` returns an unmodifiable list; request an `ArrayList` explicitly when mutation is needed.

### 36. What is the difference between `map()` and `flatMap()`?

**Answer:** `map()` transforms each element into one result, potentially a nested container. `flatMap()` transforms each element into a stream and flattens those streams into one stream of elements.

**Example:**

```java
List<List<String>> teams = List.of(
    List.of("Ada", "Bob"), List.of("Cara"));
List<Integer> sizes = teams.stream().map(List::size).toList();
List<String> people = teams.stream().flatMap(List::stream).toList();
System.out.println(sizes);  // [2, 1]
System.out.println(people); // [Ada, Bob, Cara]
```

The same distinction applies to `Optional`: use `flatMap()` when the mapper already returns an optional to avoid nesting.

### 37. How do `reduce()` and `collect()` differ?

**Answer:** Reduction combines values into a result using an associative operation and, when supplied, a valid identity. Collection supports mutable result containers through a supplier, accumulator, and combiner. Parallel processing requires those pieces to obey their contracts.

**Example:**

```java
int sum = Stream.of(1, 2, 3).reduce(0, Integer::sum);
Map<String, Long> frequencies = Stream.of("A", "B", "A")
    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
ArrayList<String> mutable = Stream.of("A", "B")
    .collect(Collectors.toCollection(ArrayList::new));
System.out.println(sum);                  // 6
System.out.println(frequencies.get("A")); // 2
```

**Trap:** Subtraction is not associative, so it is unsuitable for general parallel reduction. Do not mutate a shared list as the identity of `reduce()`; use `collect()`.

### 38. When should you use parallel streams?

**Answer:** Consider them for sufficiently large, splittable, CPU-intensive workloads with independent operations. Benchmark with realistic input. Parallel overhead, ordering requirements, blocking work, and contention can erase any benefit.

**Example:**

```java
long sumOfSquares = LongStream.rangeClosed(1, 100_000)
    .parallel()
    .map(n -> n * n)
    .sum();
System.out.println(sumOfSquares); // 333338333350000
```

**Trap:** Appending into a shared `ArrayList` inside parallel `forEach()` is unsafe. Prefer reductions or collectors. Parallel stream tasks commonly use the shared fork/join common pool; blocking calls there can interfere with other work. Parallel `forEach()` does not preserve encounter order.

## Concurrency

### 39. How do `Thread`, `Runnable`, `Callable`, and executors differ?

**Answer:** A thread is an execution mechanism. `Runnable` describes work without a return value or declared checked exception. `Callable<V>` returns a value and may throw a checked exception. An executor separates task submission from thread management.

**Example:**

```java
ExecutorService pool = Executors.newFixedThreadPool(2);
try {
    Future<Integer> answer = pool.submit(() -> 40 + 2);
    System.out.println(answer.get()); // 42; waits for completion
} finally {
    pool.shutdown();
}
```

In Java 17, explicitly shut down an executor. `shutdown()` accepts no new tasks but allows submitted tasks to finish; it does not itself wait. A production pool also needs suitable capacity, queuing, rejection, and lifecycle policies.

### 40. What does `synchronized` guarantee?

**Answer:** It provides mutual exclusion on a monitor and memory visibility: unlocking a monitor happens-before a subsequent lock on that same monitor. Instance synchronized methods lock `this`; static synchronized methods lock the class object. Java monitors are reentrant.

**Example:**

```java
class Counter {
    private int value;
    synchronized void increment() { value++; }
    synchronized int get() { return value; }
}
```

All accesses to the protected state must follow the same locking protocol. Synchronizing the write while reading without the lock does not establish the required visibility for that reader.

### 41. What does `volatile` guarantee? Is `count++` atomic?

**Answer:** A volatile write happens-before a subsequent read of that field, supporting visibility and ordering. It does not make compound read-modify-write operations atomic. `count++` reads, computes, and writes, so concurrent increments can lose updates.

**Example:**

```java
class Worker implements Runnable {
    private volatile boolean running = true;
    void stop() { running = false; }
    public void run() {
        while (running) {
            Thread.onSpinWait(); // Demonstration only: consumes CPU.
        }
    }
}

AtomicInteger count = new AtomicInteger();
System.out.println(count.incrementAndGet()); // 1
```

Use blocking coordination for waiting in most applications. A volatile reference does not make the entire referenced object graph thread-safe.

### 42. How do `AtomicInteger` and `LongAdder` differ?

**Answer:** `AtomicInteger` supports atomic reads, updates, and compare-and-set on one value. `LongAdder` spreads updates across internal cells to reduce contention, making it useful for frequently updated metrics. Its `sum()` is not an atomic snapshot during concurrent updates.

**Example:**

```java
AtomicInteger stock = new AtomicInteger(1);
boolean reserved = stock.compareAndSet(1, 0);
System.out.println(reserved); // true

LongAdder requests = new LongAdder();
requests.increment();
requests.add(4);
System.out.println(requests.sum()); // 5, with no concurrent updates
```

**Trap:** A get-then-set sequence is not automatically atomic. CAS handles one transition; more complex invariants may need a retry loop, a lock, or a different design. Do not use a `LongAdder` sum to enforce an exact inventory limit.

### 43. How do `sleep()`, `wait()`, and `join()` differ?

**Answer:** `sleep()` pauses the current thread without releasing held monitors. `wait()` requires ownership of the target monitor, releases that monitor while waiting, and reacquires it before returning. `join()` waits for another thread to terminate.

**Example:**

```java
class Signal {
    private boolean ready;
    synchronized void await() throws InterruptedException {
        while (!ready) wait();
    }
    synchronized void signal() {
        ready = true;
        notifyAll();
    }
}
```

Always test the condition in a loop because of spurious wakeups and competition for the condition. `notifyAll()` does not immediately release the monitor. Higher-level tools such as `CountDownLatch` and blocking queues often express coordination more clearly.

### 44. What is deadlock, and how do you prevent it?

**Answer:** Deadlock occurs when threads cannot proceed because each waits for a resource held by another in a cycle. Consistent global lock ordering prevents circular lock acquisition. Other options include avoiding nested locks or using timed lock attempts with correct release and retry behavior.

**Example:**

```java
class Ledger {
    private final Object first = new Object();
    private final Object second = new Object();

    void updateBoth() {
        synchronized (first) {
            synchronized (second) {
                // Update state guarded by both locks.
            }
        }
    }
}
```

Every path acquiring both locks must use `first` then `second`. Merely adding synchronization does not prevent deadlock. Thread dumps can reveal threads blocked in a lock cycle.

### 45. How does `ConcurrentHashMap` differ from a synchronized map?

**Answer:** `ConcurrentHashMap` supports concurrent access with scalable internal coordination and atomic per-key operations. A `Collections.synchronizedMap()` wrapper serializes individual operations on its monitor; compound actions and iteration require the documented external synchronization. `ConcurrentHashMap` rejects null keys and values.

**Example:**

```java
ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
counts.merge("success", 1, Integer::sum);
counts.merge("success", 1, Integer::sum);
System.out.println(counts.get("success")); // 2
```

**Trap:** `get()` followed by `put()` is not an atomic increment, even on a concurrent map. Atomic per-key operations do not make multi-key business invariants atomic, and mutable values still need their own concurrency policy.

### 46. How do `Future` and `CompletableFuture` differ?

**Answer:** `Future` exposes completion, cancellation, and blocking result retrieval. `CompletableFuture` also supports composition, callbacks, combination, and explicit completion. `thenApply()` transforms a value; `thenCompose()` flattens a function that returns another completion stage.

**Example:**

```java
ExecutorService pool = Executors.newFixedThreadPool(2);
try {
    CompletableFuture<String> result = CompletableFuture
        .supplyAsync(() -> 21, pool)
        .thenApply(n -> n * 2)
        .thenCompose(n -> CompletableFuture.completedFuture("Answer: " + n))
        .exceptionally(error -> "unavailable");
    System.out.println(result.join()); // Answer: 42
} finally {
    pool.shutdown();
}
```

**Trap:** Non-async stages may run on the thread completing the preceding stage. Async methods without an explicit executor normally use the common pool. `join()` wraps failures in unchecked `CompletionException`; `get()` uses checked exceptions. Cancellation does not guarantee underlying work stops.

### 47. How should Java code handle interruption?

**Answer:** Interruption is a cooperative cancellation signal. Blocking methods such as `sleep()` can throw `InterruptedException`, clearing the interrupt flag. Either propagate the exception or, if handling it locally, restore the flag and end or otherwise honor cancellation.

**Example:**

```java
static void pause() {
    try {
        Thread.sleep(1000);
    } catch (InterruptedException interrupted) {
        Thread.currentThread().interrupt();
        return;
    }
    System.out.println("finished waiting");
}
```

**Trap:** Swallowing interruption can prevent executor shutdown or cancellation from taking effect. `isInterrupted()` checks without clearing; `Thread.interrupted()` checks and clears the current thread's flag.

## JVM and practical scenarios

### 48. How do stack, heap, and garbage collection relate?

**Answer:** Each thread has a JVM stack with frames for method execution, including local variables and operand stacks. Objects and arrays are conceptually allocated on the heap, although the runtime may optimize allocation. Class metadata is managed separately by the JVM implementation. GC reclaims memory for objects that are no longer strongly reachable through live references.

**Example:**

```java
static int length() {
    StringBuilder builder = new StringBuilder("Java");
    return builder.length();
}
```

The local reference belongs to the method's execution state; the builder is conceptually a heap object. Once no live reference can reach it, its memory is eligible for reclamation, with no guaranteed collection time. Unbounded recursion can cause `StackOverflowError`; retaining too much heap data can cause `OutOfMemoryError`. `System.gc()` is a request, not a reclamation guarantee.

### 49. Can Java have memory leaks despite garbage collection?

**Answer:** Yes. Unneeded objects remain live if reachable through retained references, such as unbounded caches, registered listeners, static collections, or thread-local state on pooled threads. GC cannot determine that reachable data is no longer useful to the application.

**Example:**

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

Removing request state prevents retention and accidental reuse by a later task on the same pooled thread. Diagnose suspected leaks with heap usage over time, heap dumps, and retained-reference analysis; high allocation alone does not prove a leak.

### 50. How do you implement a thread-safe singleton correctly?

**Answer:** An enum singleton is concise, uses class initialization for safe publication, and has special serialization handling that preserves enum identity. A static holder is another lazy-initialization option. A singleton instance is scoped to its defining class loader, and singleton construction does not make mutable business methods thread-safe.

**Example:**

```java
enum Metrics {
    INSTANCE;
    private final AtomicLong requests = new AtomicLong();
    public long recordRequest() { return requests.incrementAndGet(); }
}

System.out.println(Metrics.INSTANCE.recordRequest()); // 1 on first call
```

**Follow-up:** Double-checked locking requires a `volatile` instance field for safe publication. Dependency injection often makes dependencies and testing easier than global singleton access. No in-process singleton guarantees one instance across multiple application processes.

## Suggested interview practice

1. Explain questions 1–20 without relying on definitions alone; predict each example's behavior.
2. For questions 21–38, describe one failure case and an appropriate API choice.
3. For questions 39–50, identify the shared state, required invariant, and visibility or lifecycle guarantee.
4. Write small programs for pass-by-value, hash-key equality, defensive copies, stream flattening, and atomic counters. Change one assumption and explain the new result.
