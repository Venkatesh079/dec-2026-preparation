###### Java collections and streams with examples

Collections store and organize data. Streams process data through operations such as filtering, transforming, grouping, and reducing.

Examples use **Java 17** and only the JDK. Snippets are independent; place statements inside a method. Assume these imports where needed:

```java
import java.util.*;
import java.util.function.*;
import java.util.stream.*;
```

## 1. Choosing a collection

| Requirement                                   | Common choice     | Important behavior                                          |
| --------------------------------------------- | ----------------- | ----------------------------------------------------------- |
| Ordered sequence with duplicates              | `ArrayList`     | Fast indexed access; middle edits shift elements            |
| Unique elements without ordering requirements | `HashSet`       | Expected constant-time lookup with suitable hashes          |
| Unique elements in insertion order            | `LinkedHashSet` | Predictable iteration order                                 |
| Sorted unique elements                        | `TreeSet`       | Comparison defines uniqueness; logarithmic basic operations |
| Key-value lookup                              | `HashMap`       | Unique keys; no iteration-order guarantee                   |
| Key-value entries in insertion order          | `LinkedHashMap` | Predictable iteration order by default                      |
| Sorted keys and range queries                 | `TreeMap`       | Logarithmic basic operations                                |
| Queue or stack                                | `ArrayDeque`    | Efficient operations at both ends; rejects null             |

`List`, `Set`, and `Queue` extend `Collection`. `Map` is a separate hierarchy. Ordinary mutable implementations above require coordination when shared across threads.

## 2. List: preserve order and duplicates

```java
List<String> names = new ArrayList<>();
names.add("Ada");
names.add("Bob");
names.add("Ada");
names.set(1, "Grace");

System.out.println(names);        // [Ada, Grace, Ada]
System.out.println(names.get(1)); // Grace
names.remove("Ada");             // Removes the first matching element.
System.out.println(names);        // [Grace, Ada]
```

`ArrayList.get()` is O(1), appending is amortized O(1), and searching or removing by value is O(n).

**Interview trap: overloaded `remove()`.**

```java
List<Integer> numbers = new ArrayList<>(List.of(10, 20, 30));
numbers.remove(1);                   // Removes index 1: value 20.
numbers.remove(Integer.valueOf(10)); // Removes value 10.
System.out.println(numbers);        // [30]
```

## 3. Set: remove duplicates

```java
List<String> input = List.of("Java", "SQL", "Java", "Python");
Set<String> unique = new LinkedHashSet<>(input);
System.out.println(unique); // [Java, SQL, Python]

Set<String> sorted = new TreeSet<>(input);
System.out.println(sorted); // [Java, Python, SQL]
System.out.println(unique.add("Java")); // false: already present
```

Use `HashSet` if iteration order does not matter. Hash-based sets use `equals()` and `hashCode()`; tree-based sets use ordering to identify duplicates. Keep fields used in those rules stable while elements are stored.

## 4. Map: associate keys with values

```java
Map<String, Integer> stock = new LinkedHashMap<>();
stock.put("Laptop", 5);
stock.put("Mouse", 10);
Integer old = stock.put("Laptop", 7);

System.out.println(old);                         // 5
System.out.println(stock.get("Laptop"));         // 7
System.out.println(stock.getOrDefault("Pen", 0)); // 0
stock.forEach((product, count) ->
    System.out.println(product + "=" + count));
// Laptop=7
// Mouse=10
```

Keys are unique; values can repeat. `getOrDefault()` returns a mapped null when the key explicitly maps to null. It does not replace that null with the default.

### Count occurrences with `merge()`

```java
Map<String, Integer> counts = new TreeMap<>();
for (String word : List.of("java", "sql", "java")) {
    counts.merge(word, 1, Integer::sum);
}
System.out.println(counts); // {java=2, sql=1}
```

### Build a map of lists with `computeIfAbsent()`

```java
Map<String, List<String>> teams = new HashMap<>();
teams.computeIfAbsent("Engineering", key -> new ArrayList<>()).add("Ada");
teams.computeIfAbsent("Engineering", key -> new ArrayList<>()).add("Bob");
System.out.println(teams.get("Engineering")); // [Ada, Bob]
```

These ordinary `HashMap` operations do not make shared access thread-safe. Even when a concurrent map protects its mappings, mutable list values need their own coordination.

## 5. Queue and stack with `ArrayDeque`

```java
Deque<String> queue = new ArrayDeque<>();
queue.offerLast("first");
queue.offerLast("second");
System.out.println(queue.pollFirst()); // first: FIFO
System.out.println(queue.peekFirst()); // second: inspect without removal

Deque<String> stack = new ArrayDeque<>();
stack.push("first");
stack.push("second");
System.out.println(stack.pop()); // second: LIFO
```

`pollFirst()` returns null on an empty deque; `removeFirst()` and `pop()` throw when empty. Prefer `Deque` for new stack code over the legacy `Stack` class.

## 6. Mutable lists, unmodifiable views, and copies

```java
List<String> original = new ArrayList<>(List.of("A"));
List<String> view = Collections.unmodifiableList(original);
List<String> copy = List.copyOf(original);
original.add("B");

System.out.println(view); // [A, B]: reflects backing-list changes
System.out.println(copy); // [A]: isolated from structural changes
// view.add("C"); // Throws UnsupportedOperationException.
```

Both are shallow: mutable elements can still change. `List.of()` and `List.copyOf()` reject null elements.

```java
String[] array = {"A", "B"};
List<String> fixed = Arrays.asList(array);
fixed.set(0, "X");
System.out.println(array[0]); // X: backed by the array
// fixed.add("C"); // Throws UnsupportedOperationException: fixed size.
```

## 7. Sort and remove safely

```java
List<String> names = new ArrayList<>(List.of("Bob", "Ada", "Christopher"));
names.sort(Comparator.comparingInt(String::length)
    .thenComparing(Comparator.naturalOrder()));
System.out.println(names); // [Ada, Bob, Christopher]

names.removeIf(name -> name.length() > 5);
System.out.println(names); // [Ada, Bob]
```

Changing an ordinary list structurally inside its enhanced `for` loop can trigger `ConcurrentModificationException`. Use `removeIf()` or the iterator's own `remove()` when supported. Fail-fast detection is best effort, not a thread-safety mechanism.

## 8. Collection versus stream

| Collection                        | Stream                                         |
| --------------------------------- | ---------------------------------------------- |
| Holds data                        | Describes a computation over a source          |
| Can be traversed repeatedly       | A pipeline can be consumed only once           |
| May support direct mutation       | Operations usually produce transformed results |
| Can add or remove stored elements | Does not store elements itself                 |

A typical pipeline is **source → intermediate operations → terminal operation**.

```java
List<Integer> source = List.of(1, 2, 3, 4, 5, 6);
List<Integer> result = source.stream()
    .filter(n -> n % 2 == 0) // Keep matching values.
    .map(n -> n * n)        // Transform each remaining value.
    .toList();             // Trigger processing and collect results.

System.out.println(result); // [4, 16, 36]
System.out.println(source); // [1, 2, 3, 4, 5, 6]
```

`filter()` and `map()` are lazy intermediate operations. `toList()` is terminal and returns an unmodifiable list in Java 17. The source remains unchanged here because the functions do not mutate it or its elements.

## 9. Create streams from different sources

```java
Stream<String> fromList = List.of("A", "B").stream();
Stream<String> fromArray = Arrays.stream(new String[]{"A", "B"});
Stream<String> fromValues = Stream.of("A", "B");
IntStream range = IntStream.rangeClosed(1, 3); // 1, 2, 3
Stream<Integer> generated = Stream.iterate(1, n -> n + 1).limit(3);

System.out.println(range.sum());        // 6
System.out.println(generated.toList()); // [1, 2, 3]
```

Limit an infinite source when the terminal operation needs a finite traversal. Streams from I/O sources such as `Files.lines()` must be closed using try-with-resources.

## 10. Filter, transform, deduplicate, and sort

```java
List<String> result = List.of("java", "sql", "java", "python").stream()
    .filter(word -> word.length() >= 4)
    .map(word -> word.toUpperCase(Locale.ROOT))
    .distinct()
    .sorted()
    .toList();
System.out.println(result); // [JAVA, PYTHON]
```

`distinct()` uses equality. `sorted()` is stateful and generally needs to buffer the input before emitting sorted results. Operation order matters: filtering before sorting can reduce the amount of sorting work.

## 11. Flatten nested data with `flatMap()`

```java
List<List<String>> groups = List.of(
    List.of("Ada", "Bob"), List.of("Cara", "Ada"));

List<Integer> sizes = groups.stream().map(List::size).toList();
List<String> people = groups.stream()
    .flatMap(List::stream)
    .distinct()
    .toList();

System.out.println(sizes);  // [2, 2]
System.out.println(people); // [Ada, Bob, Cara]
```

`map()` gives one result per source element. `flatMap()` maps to streams and combines their elements into one stream.

## 12. Find values and test conditions

```java
List<Integer> values = List.of(3, 8, 12, 5);
Optional<Integer> first = values.stream().filter(n -> n > 10).findFirst();
System.out.println(first.orElse(-1));                       // 12
System.out.println(values.stream().anyMatch(n -> n > 10)); // true
System.out.println(values.stream().allMatch(n -> n > 0));  // true
System.out.println(values.stream().noneMatch(n -> n < 0)); // true
```

These operations can short-circuit. For an empty stream, `anyMatch()` is false, while `allMatch()` and `noneMatch()` are true. `findFirst()` respects encounter order when present; `findAny()` may return any matching element, especially in parallel execution.

## 13. Numeric streams and reduction

```java
List<Integer> values = List.of(10, 20, 30);
int sum = values.stream().mapToInt(Integer::intValue).sum();
double average = values.stream().mapToInt(Integer::intValue)
    .average().orElse(0.0);
int product = values.stream().reduce(1, (a, b) -> a * b);
IntSummaryStatistics stats = values.stream()
    .mapToInt(Integer::intValue).summaryStatistics();

System.out.println(sum);           // 60
System.out.println(average);       // 20.0
System.out.println(product);       // 6000
System.out.println(stats.getMax()); // 30
```

Primitive streams avoid boxing for their numeric operations. Reduction needs an associative operation and a valid identity to combine partial results correctly. Subtraction is not associative. Choose `long` or `BigInteger` when the numeric range requires it; streams do not prevent overflow.

## 14. Shared data for the following examples

Place the record at class scope and the list inside the method containing the examples:

```java
record Employee(int id, String name, String department, int salary) { }

List<Employee> employees = List.of(
    new Employee(1, "Ada", "Engineering", 120_000),
    new Employee(2, "Bob", "Sales", 80_000),
    new Employee(3, "Cara", "Engineering", 100_000),
    new Employee(4, "Dan", "Sales", 90_000),
    new Employee(5, "Eva", "HR", 70_000));
```

Salaries here are simple integer sample values in a single currency and period.

## 15. Group by department

```java
Map<String, List<Employee>> byDepartment = employees.stream()
    .collect(Collectors.groupingBy(Employee::department));

System.out.println(byDepartment.get("Engineering").stream()
    .map(Employee::name).toList()); // [Ada, Cara]
```

To collect names directly and keep department keys sorted:

```java
Map<String, List<String>> namesByDepartment = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        TreeMap::new,
        Collectors.mapping(Employee::name, Collectors.toList())));
System.out.println(namesByDepartment);
// {Engineering=[Ada, Cara], HR=[Eva], Sales=[Bob, Dan]}
```

Do not assume the default `groupingBy()` map has a particular iteration order.

## 16. Count, sum, and average within groups

```java
Map<String, Long> headcount = employees.stream()
    .collect(Collectors.groupingBy(Employee::department, Collectors.counting()));
Map<String, Integer> payroll = employees.stream()
    .collect(Collectors.groupingBy(Employee::department,
        Collectors.summingInt(Employee::salary)));
Map<String, Double> averageSalary = employees.stream()
    .collect(Collectors.groupingBy(Employee::department,
        Collectors.averagingInt(Employee::salary)));

System.out.println(headcount.get("Engineering"));     // 2
System.out.println(payroll.get("Engineering"));       // 220000
System.out.println(averageSalary.get("Engineering")); // 110000.0
```

Use `summingLong()` if totals may exceed the integer range.

## 17. Partition into two groups

```java
Map<Boolean, List<Employee>> partitioned = employees.stream()
    .collect(Collectors.partitioningBy(e -> e.salary() >= 100_000));

System.out.println(partitioned.get(true).stream()
    .map(Employee::name).toList()); // [Ada, Cara]
System.out.println(partitioned.get(false).stream()
    .map(Employee::name).toList()); // [Bob, Dan, Eva]
```

`partitioningBy()` creates true and false groups. `groupingBy()` supports arbitrary classifier keys and includes groups encountered in the input.

## 18. Convert to a map and handle duplicate keys

```java
Map<Integer, String> nameById = employees.stream()
    .collect(Collectors.toMap(Employee::id, Employee::name));
System.out.println(nameById.get(1)); // Ada
```

The two-argument `toMap()` throws `IllegalStateException` for duplicate keys. Supply a deliberate merge policy when duplicates are valid:

```java
Map<String, Integer> highestSalary = employees.stream()
    .collect(Collectors.toMap(
        Employee::department,
        Employee::salary,
        Integer::max,
        TreeMap::new));
System.out.println(highestSalary);
// {Engineering=120000, HR=70000, Sales=90000}
```

Choose the merge rule from the requirement: highest value, sum, first, last, or collecting all values. Avoid silently dropping data. Do not rely on `toMap()` accepting null mapped values.

## 19. Highest salary, top three, and second distinct salary

```java
Optional<Employee> highest = employees.stream()
    .max(Comparator.comparingInt(Employee::salary));
System.out.println(highest.map(Employee::name).orElse("none")); // Ada

List<String> topThree = employees.stream()
    .sorted(Comparator.comparingInt(Employee::salary).reversed()
        .thenComparing(Employee::name))
    .limit(3)
    .map(Employee::name)
    .toList();
System.out.println(topThree); // [Ada, Cara, Dan]

Optional<Integer> secondDistinct = employees.stream()
    .map(Employee::salary)
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(1)
    .findFirst();
System.out.println(secondDistinct.orElse(-1)); // 100000
```

Second distinct salary differs from the second employee after sorting when salaries tie. Empty or insufficient input produces an empty optional. Sorting costs O(n log n); finding only the maximum costs O(n). For very large input and small k, consider a bounded priority queue for top-k selection.

## 20. Frequency and duplicate detection

```java
List<String> words = List.of("java", "sql", "java", "python", "sql");
Map<String, Long> frequency = words.stream()
    .collect(Collectors.groupingBy(
        Function.identity(), TreeMap::new, Collectors.counting()));

List<String> duplicates = frequency.entrySet().stream()
    .filter(entry -> entry.getValue() > 1)
    .map(Map.Entry::getKey)
    .toList();

System.out.println(frequency);  // {java=2, python=1, sql=2}
System.out.println(duplicates); // [java, sql]
```

The sorted map makes this example's output deterministic. Avoid a shared mutable `seen` set inside a stream predicate, especially in parallel pipelines.

## 21. Join strings and request a mutable result

```java
String names = employees.stream()
    .map(Employee::name)
    .collect(Collectors.joining(", ", "[", "]"));
System.out.println(names); // [Ada, Bob, Cara, Dan, Eva]

ArrayList<String> editable = employees.stream()
    .map(Employee::name)
    .collect(Collectors.toCollection(ArrayList::new));
editable.add("Finn");
```

`Stream.toList()` is unmodifiable. `Collectors.toList()` does not promise a specific implementation or mutability; use `toCollection(ArrayList::new)` when mutation is part of the requirement.

## 22. Handle null deliberately

```java
List<String> raw = Arrays.asList("Ada", null, "Bob");
List<String> upper = raw.stream()
    .filter(Objects::nonNull)
    .map(name -> name.toUpperCase(Locale.ROOT))
    .toList();
System.out.println(upper); // [ADA, BOB]
```

Filtering is appropriate only when missing values should be ignored. Validate or report invalid input when silently discarding it would change the business result. Prefer empty collections over null collection return values.

## 23. Common stream mistakes

### Reusing a consumed stream

```java
Stream<Integer> once = Stream.of(1, 2, 3);
System.out.println(once.count()); // 3
// once.toList(); // Throws IllegalStateException: already consumed.
```

Create a new stream from the source for another computation, or collect once and reuse the resulting collection.

### Mutating shared state in parallel

```java
// Unsafe approach:
// List<Integer> result = new ArrayList<>();
// IntStream.range(0, 1000).parallel().forEach(result::add);

List<Integer> result = IntStream.range(0, 1000)
    .parallel()
    .map(n -> n * 2)
    .boxed()
    .toList();
System.out.println(result.size()); // 1000
```

The collector/terminal operation manages result construction. Individual transformations should be stateless and should not interfere with the source.

### Depending on `peek()` for required work

`peek()` is useful for temporary observation, but stream optimizations may avoid executing it when traversal is unnecessary. Put required effects in an explicit processing step with suitable failure handling. Do not use `peek()` to enforce business validation.

### Assuming parallel always means faster

Parallel processing introduces splitting, scheduling, and combining overhead. Benchmark realistic CPU workloads. Blocking I/O in parallel streams can occupy shared execution resources; use an executor designed for that workload. Parallel `forEach()` does not guarantee encounter order; `forEachOrdered()` preserves it where defined, potentially reducing parallel benefits.

## 24. Complete runnable example

The companion [StreamsCollectionsDemo.java](StreamsCollectionsDemo.java) combines deduplication, grouping, counting, map merging, and top-salary selection. From this folder run:

```sh
javac --release 17 -d /tmp/core-java-streams-demo StreamsCollectionsDemo.java
java -cp /tmp/core-java-streams-demo StreamsCollectionsDemo
```

Expected output:

```text
Unique skills: [Java, SQL, Python]
Engineering: [Ada, Cara]
Headcount: {Engineering=2, HR=1, Sales=2}
Highest salaries: {Engineering=120000, HR=70000, Sales=90000}
Top three: [Ada, Cara, Dan]
Second distinct salary: 100000
```

## Practice exercises

1. Find the first non-repeated word while preserving input order. Use a `LinkedHashMap` for frequencies, then filter entries with count one.
2. Return the top two earners in each department. Group employees, then sort and limit each group's stream; define how to handle salary ties.
3. Merge two lists without duplicates while preserving first encounter order. Use `Stream.concat()`, `distinct()`, and `toList()`.
4. Sort a map by value descending, then key ascending. Sort its entry stream and collect into a `LinkedHashMap` with an explicit merge rule.
5. Compare a loop and a stream solution for counting words. Explain readability, null handling, ordering, and expected O(n) counting cost before choosing one.
