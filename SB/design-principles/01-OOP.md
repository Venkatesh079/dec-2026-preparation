# Object-oriented programming in Java

OOP organizes a program around objects that combine state and behavior. Good object design makes valid operations easy and invalid states difficult to create.

Complete runnable examples: [OopDemo.java](examples/OopDemo.java).

## 1. Class and object

A **class** defines fields, constructors, and methods. An **object** is a runtime instance with its own instance state.

```java
BankAccount account = new BankAccount();
account.deposit(new BigDecimal("100.00"));
account.withdraw(new BigDecimal("30.00"));
System.out.println(account.balance()); // 70.00
```

`account` is a reference to an object. Another variable assigned `account` refers to the same object; it does not copy the balance. Instance fields belong to each object; static fields belong to the loaded class.

## 2. Encapsulation: protect invariants

An invariant is a condition that must remain true after every public operation. For a simple account, the balance must never become negative.

Poor design:

```java
class Account {
    public BigDecimal balance = BigDecimal.ZERO;
}
// Any caller can assign a negative balance.
```

Better design:

```java
static final class BankAccount {
    private BigDecimal balance = BigDecimal.ZERO;

    public BigDecimal balance() { return balance; }

    public void deposit(BigDecimal amount) {
        requirePositive(amount);
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        requirePositive(amount);
        if (balance.compareTo(amount) < 0)
            throw new IllegalArgumentException("Insufficient balance");
        balance = balance.subtract(amount);
    }

    private static void requirePositive(BigDecimal amount) {
        if (Objects.requireNonNull(amount).signum() <= 0)
            throw new IllegalArgumentException("Amount must be positive");
    }
}
```

Private fields alone do not provide useful encapsulation if unrestricted setters expose the same invalid mutations. Prefer domain operations such as `withdraw` to `setBalance`.

`BigDecimal` is immutable, so returning the balance does not expose mutable internal state. Use decimal strings for exact decimal construction. This demo does not implement concurrent transactions, currency rules, or banking persistence; a concurrent read/check/update would require coordination.

## 3. Abstraction: expose a useful contract

Abstraction hides implementation decisions behind operations that matter to the caller.

```java
interface Shape { double area(); }

record Circle(double radius) implements Shape {
    Circle {
        if (!Double.isFinite(radius) || radius <= 0)
            throw new IllegalArgumentException("radius");
    }
    @Override public double area() { return Math.PI * radius * radius; }
}

record Rectangle(double width, double height) implements Shape {
    Rectangle {
        if (!Double.isFinite(width) || !Double.isFinite(height)
                || width <= 0 || height <= 0)
            throw new IllegalArgumentException("dimensions");
    }
    @Override public double area() { return width * height; }
}
```

The caller requests an area without knowing its formula. Encapsulation protects an implementation's state; abstraction defines the view clients work with.

## 4. Inheritance: specialize a valid is-a relationship

```java
static abstract class Employee {
    private final String name;
    Employee(String name) { this.name = Objects.requireNonNull(name); }
    public String name() { return name; }
    public abstract BigDecimal monthlyPay();
}

static final class SalariedEmployee extends Employee {
    private final BigDecimal salary;
    SalariedEmployee(String name, BigDecimal salary) {
        super(name);
        if (Objects.requireNonNull(salary).signum() < 0)
            throw new IllegalArgumentException("salary");
        this.salary = salary;
    }
    @Override public BigDecimal monthlyPay() { return salary; }
}
```

`SalariedEmployee` inherits the name behavior and supplies its pay calculation. Java supports one direct superclass and multiple implemented interfaces. Constructors are not inherited. Avoid inheritance solely to reuse a few methods: changes to a parent can affect every subclass.

## 5. Polymorphism: one contract, different behavior

```java
List<Shape> shapes = List.of(new Circle(2), new Rectangle(3, 4));
for (Shape shape : shapes) {
    System.out.printf("%.2f%n", shape.area());
}
// 12.57
// 12.00
```

The declared type is `Shape`; the runtime object determines which overridden `area()` implementation runs. A new shape can participate without modifying this loop.

### Overriding versus overloading

| | Overriding | Overloading |
| --- | --- | --- |
| Meaning | Implement an inherited instance method | Same method name, different parameter lists |
| Selection | Runtime receiver type | Compile-time argument types |
| Return type alone sufficient? | Must be compatible with inherited signature | No |
| Example | `Circle.area()` | `describe(Object)`, `describe(String)` |

```java
static String describe(Object value) { return "Object"; }
static String describe(String value) { return "String"; }

Object text = "hello";
System.out.println(describe(text));    // Object
System.out.println(describe("hello")); // String
```

Static methods are hidden, not dynamically overridden. Private methods are not overridden by subclasses. Final methods cannot be overridden.

## 6. Composition: assemble behavior from collaborators

```java
interface Sender { void send(String message); }

static final class NotificationService {
    private final Sender sender;
    NotificationService(Sender sender) {
        this.sender = Objects.requireNonNull(sender);
    }
    void orderPlaced(String id) { sender.send("Order placed: " + id); }
}

List<String> sent = new ArrayList<>();
new NotificationService(sent::add).orderPlaced("ORD-1");
// sent contains "Order placed: ORD-1"
```

The service **has a** sender. A different sender can be supplied without changing the service's inheritance hierarchy. This also gives tests a convenient recording implementation.

### Object relationships

| Relationship | Example | Meaning |
| --- | --- | --- |
| Association | Doctor uses Patient | Objects know about or interact with one another |
| Aggregation | Department refers to Employees | Whole/part association; parts exist independently |
| Composition in domain modeling | Order owns OrderLines | Whole controls the conceptual lifetime of parts |
| Dependency | Exporter accepts a Writer parameter | One type temporarily uses another |
| Inheritance | SalariedEmployee extends Employee | Subtype must honor the parent's contract |

Java does not enforce UML ownership/lifetime semantics. A field alone does not prove strict domain composition. “Prefer composition over inheritance” commonly also means assembling behavior through collaborators, even when those collaborators are injected and independently owned.

## 7. Immutability and defensive copies

```java
record OrderSummary(String id, List<String> items) {
    OrderSummary {
        Objects.requireNonNull(id);
        items = List.copyOf(items);
    }
}
```

Records provide final component fields and generated accessors, equality, hash code, and string representation. They do not automatically make referenced objects immutable. `List.copyOf` makes an unmodifiable snapshot of the list; it does not deeply copy mutable elements. Here the elements are immutable strings, so the snapshot is sufficient.

Immutable value objects reduce accidental sharing bugs. Mutable domain entities can still be appropriate when changes are controlled by meaningful operations.

## 8. Interface or abstract class?

| Choose | When |
| --- | --- |
| Interface | Unrelated implementations share a capability; callers need a stable contract |
| Abstract class | A cohesive family needs shared instance state or a fixed algorithm skeleton |
| Concrete class | There is no useful variation or shared contract yet |

Interfaces can contain default and static methods, but do not provide per-instance fields. Avoid adding an interface for every class without a concrete design benefit.

## Common mistakes

- Exposing a mutable collection through a getter.
- Calling overridable methods from constructors before subclass initialization completes.
- Modeling “can use” as “is a,” such as `OrderService extends DatabaseConnection`.
- Downcasting throughout business logic instead of defining an appropriate contract.
- Treating equality as identity: `==` compares references; `equals` can express value equality.
- Using mutable fields in hash-based collection keys and changing them after insertion.

Next: [SOLID principles](02-SOLID.md).
