# Important design patterns in Java

Patterns describe recurring structures and their tradeoffs. The same Java mechanism can serve different patterns: identify the intent, not just the class diagram.

All 16 examples are implemented and exercised in [PatternsDemo.java](examples/PatternsDemo.java). Guide snippets use its nested types. Integer prices in that file represent **cents**. All services are local simulations; no network requests or real payments occur.

## Selection map

| Category | Pattern | Reach for it when |
| --- | --- | --- |
| Creational | Factory Method | Subclasses choose a product for a shared workflow |
| Creational | Abstract Factory | Related products must belong to one compatible family |
| Creational | Builder | Construction has meaningful optional settings or validation |
| Creational | Singleton | One instance per defining class loader is deliberately required |
| Creational | Prototype | New objects start from an existing configured object |
| Structural | Adapter | An existing API does not match the contract you need |
| Structural | Decorator | Optional behaviors must be combined without subclass explosion |
| Structural | Facade | A subsystem needs a simpler entry point |
| Structural | Proxy | Access to another object needs control or indirection |
| Structural | Composite | Leaves and nested groups need the same operation |
| Behavioral | Strategy | An algorithm varies independently of its caller |
| Behavioral | Observer | A publisher notifies multiple changing subscribers |
| Behavioral | State | Behavior depends on lifecycle state and legal transitions |
| Behavioral | Command | Requests need object identity, queuing, history, or undo |
| Behavioral | Template Method | A shared algorithm has a few subclass-specific steps |
| Behavioral | Chain of Responsibility | Ordered handlers may reject, handle, or forward a request |

## 1. Factory Method — defer product creation

**Problem:** delivery planning is shared, while road and sea logistics create different transports.

```java
interface Transport { String deliver(); }
static abstract class Logistics {
    protected abstract Transport createTransport();
    String planDelivery() {
        return "Planned: " + createTransport().deliver();
    }
}
static final class RoadLogistics extends Logistics {
    protected Transport createTransport() { return () -> "truck delivery"; }
}
static final class SeaLogistics extends Logistics {
    protected Transport createTransport() { return () -> "ship delivery"; }
}
// new RoadLogistics().planDelivery() -> "Planned: truck delivery"
```

`Logistics` is the creator, `createTransport` is the factory method, and `Transport` is the product contract. The inherited workflow uses the product without choosing its concrete type.

**Cost:** subclassing can be excessive when a supplied function would suffice. A static `create(type)` method containing a switch is usually a **simple factory**, not this subclass-based Factory Method pattern.

## 2. Abstract Factory — create a product family

**Problem:** a screen needs both buttons and checkboxes from one theme.

```java
interface Button { String render(); }
interface Checkbox { String render(); }
interface UiFactory { Button button(); Checkbox checkbox(); }
static final class DarkUi implements UiFactory {
    public Button button() { return () -> "dark button"; }
    public Checkbox checkbox() { return () -> "dark checkbox"; }
}
static String renderForm(UiFactory factory) {
    return factory.button().render() + ", " + factory.checkbox().render();
}
// renderForm(new DarkUi()) -> "dark button, dark checkbox"
```

The source also provides `LightUi`. The client uses one factory to obtain related products.

**Cost:** adding another theme is easy; adding a new product category, such as a slider, requires updating every factory. Use this when family consistency is meaningful.

## 3. Builder — make construction readable

**Problem:** constructors with many similar optional parameters are easy to misuse.

```java
HttpRequest request = HttpRequest.builder("https://example.com")
    .timeoutSeconds(5)
    .header("Accept", "text/plain")
    .build();
```

The source's builder requires the URL up front, provides a default timeout, rejects nonpositive timeouts at `build()`, and copies headers into an immutable map. Changing the builder after construction does not change an existing request.

```java
HttpRequest build() {
    if (url.isBlank() || timeoutSeconds <= 0)
        throw new IllegalArgumentException("Invalid request");
    return new HttpRequest(this);
}
// Inside HttpRequest's private constructor:
// headers = Map.copyOf(b.headers);
```

**Cost:** boilerplate and a mutable intermediate object. For two required fields, a constructor or record is usually sufficient. Fluent setters alone do not establish immutability or validation. This is a request model, not an HTTP client or full URL validator.

## 4. Singleton — one deliberately shared instance

```java
enum ApplicationInfo {
    INSTANCE;
    String applicationName() { return "Design Patterns Demo"; }
}
// ApplicationInfo.INSTANCE.applicationName() -> "Design Patterns Demo"
```

An enum provides safe instance initialization and built-in protection against ordinary reflective construction and duplicate enum instances through Java serialization.

**Cost:** global access hides dependencies and can make tests interfere when mutable state is added. Safe initialization does not make instance methods or mutable fields thread safe. Its scope is the defining class loader, not every JVM or application replica. Prefer injected instances when global identity is unnecessary.

## 5. Prototype — copy a configured object

```java
static final class ReportTemplate {
    final String title;
    final List<String> columns;
    ReportTemplate(String title, List<String> columns) {
        this.title = title;
        this.columns = new ArrayList<>(columns);
    }
    ReportTemplate copy() { return new ReportTemplate(title, columns); }
}
ReportTemplate original = new ReportTemplate("Sales", List.of("id"));
ReportTemplate copy = original.copy();
copy.columns.add("total");
// original.columns -> [id]; copy.columns -> [id, total]
```

**Cost:** copy semantics must be explicit. Here copying the list is sufficient because strings are immutable. Mutable nested elements would need further copying if isolation is required. Copy constructors or named copy methods are often clearer than `Cloneable` and `Object.clone()`.

## 6. Adapter — translate an incompatible API

```java
interface Payment { String pay(int cents); }
static final class BankAdapter implements Payment {
    private final LegacyBank bank;
    BankAdapter(LegacyBank bank) { this.bank = bank; }
    public String pay(int cents) {
        if (cents <= 0) throw new IllegalArgumentException("amount");
        return bank.makePayment("USD", cents);
    }
}
// new BankAdapter(new LegacyBank()).pay(2500) -> "USD:2500"
```

`Payment` is the target contract; `LegacyBank` is the existing API. The adapter translates method shape and explicitly selects USD for this demo.

**Cost:** real adapters must also translate error semantics, currencies, precision, and timeout behavior. Wrapping an incompatible API without reconciling meaning is insufficient.

## 7. Decorator — layer optional behavior

```java
interface Coffee { int cost(); String description(); }
record Milk(Coffee wrapped) implements Coffee {
    Milk { Objects.requireNonNull(wrapped); }
    public int cost() { return wrapped.cost() + 50; }
    public String description() { return wrapped.description() + " + milk"; }
}
Coffee coffee = new Caramel(new Milk(new Espresso()));
// description: espresso + milk + caramel; cost: 325 cents
```

Each decorator implements the same contract and delegates to another `Coffee`. Combine extras without separate `MilkCaramelEspresso` subclasses.

**Cost:** wrapper order can change behavior; deep wrapper chains complicate tracing. Java I/O streams provide familiar examples of layered wrapping.

## 8. Facade — simplify a subsystem

```java
static final class OrderFacade {
    private final Inventory inventory;
    private final Payment payment;
    private final Shipping shipping;
    OrderFacade(Inventory inventory, Payment payment, Shipping shipping) {
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
    }
    String place(String sku, int cents) {
        if (!inventory.available(sku))
            throw new IllegalStateException("Out of stock");
        payment.pay(cents);
        return shipping.ship(sku);
    }
}
// place("BOOK", 2500) -> "shipment:BOOK"
```

**Cost:** the facade can accumulate unrelated workflows and become a large service. It does not automatically supply transactions. If shipping fails after payment, real checkout needs recovery or compensation; a preliminary stock check also does not reserve inventory.

## 9. Proxy — control access to an object

```java
interface DocumentStore { String read(String id); }
static final class AuthorizedDocuments implements DocumentStore {
    private final DocumentStore target;
    private final User user;
    AuthorizedDocuments(DocumentStore target, User user) {
        this.target = target;
        this.user = user;
    }
    public String read(String id) {
        if (!user.canRead()) throw new SecurityException("Access denied");
        return target.read(id);
    }
}
```

An authorized user receives `document:1`; a guest is rejected before delegation. Other proxy intents include lazy loading and remote access.

**Cost:** clients must use the proxy or they can bypass its check. Real authorization requires trusted identity and resource-specific rules. A wrapper alone is not a security boundary.

## 10. Composite — handle trees uniformly

```java
interface FileNode { long size(); }
record PlainFile(long bytes) implements FileNode {
    PlainFile { if (bytes < 0) throw new IllegalArgumentException("bytes"); }
    public long size() { return bytes; }
}
record Directory(List<FileNode> children) implements FileNode {
    Directory { children = List.copyOf(children); }
    public long size() {
        return children.stream().mapToLong(FileNode::size).sum();
    }
}
FileNode tree = new Directory(List.of(
    new PlainFile(10), new Directory(List.of(new PlainFile(20)))));
// tree.size() -> 30
```

Leaves and groups satisfy the same operation. Suitable for menus, expression trees, and organization structures.

**Cost:** a common interface must make sense for leaves too. Recursive traversal needs depth limits for untrusted trees; general mutable graphs also need cycle handling.

## 11. Strategy — swap an algorithm

```java
interface ShippingPolicy { int fee(int subtotal); }
static final class StandardShipping implements ShippingPolicy {
    public int fee(int subtotal) { return subtotal >= 5000 ? 0 : 500; }
}
static final class ExpressShipping implements ShippingPolicy {
    public int fee(int subtotal) { return 1200; }
}
static int checkoutTotal(int subtotal, ShippingPolicy policy) {
    if (subtotal < 0) throw new IllegalArgumentException("subtotal");
    return subtotal + policy.fee(subtotal);
}
// checkoutTotal(6000, new StandardShipping()) -> 6000
// checkoutTotal(6000, new ExpressShipping())  -> 7200
```

The caller chooses the algorithm; checkout delegates. A lambda can implement a small strategy.

**Cost:** callers need enough information to select a policy. A stable two-case calculation may not need separate classes. Large monetary totals also require overflow and currency handling beyond this small cents example.

## 12. Observer — publish to subscribers

```java
static final class OrderEvents {
    private final List<Consumer<OrderPlaced>> listeners = new ArrayList<>();
    void subscribe(Consumer<OrderPlaced> listener) {
        listeners.add(Objects.requireNonNull(listener));
    }
    void unsubscribe(Consumer<OrderPlaced> listener) { listeners.remove(listener); }
    void publish(OrderPlaced event) {
        for (Consumer<OrderPlaced> listener : List.copyOf(listeners))
            listener.accept(event);
    }
}
```

The demo subscribes email and audit listeners, publishes order `1`, removes email, then publishes order `2`. Result: `[email:1, audit:1, audit:2]`.

**Cost:** subscriptions must be removed when no longer needed. This implementation is synchronous, has no thread-safety guarantee, and stops publishing if a listener throws. Copying the list permits changes during callbacks but does not make concurrent access safe. Distributed messaging additionally needs persistence, retries, ordering decisions, and duplicate handling.

## 13. State — behavior follows lifecycle

```java
static final class Order {
    private OrderState state = new Pending();
    void pay() { state.pay(this); }
    void ship() { state.ship(this); }
    String status() { return state.name(); }
}
```

The complete source implements the state contract with `Pending`, `Paid`, and `Shipped`:

| Current | `pay()` | `ship()` |
| --- | --- | --- |
| Pending | Move to Paid | Reject: pay first |
| Paid | Reject: already paid | Move to Shipped |
| Shipped | Reject: already shipped | Reject: already shipped |

```java
Order order = new Order();
order.pay();
order.ship();
// order.status() -> SHIPPED
// order.pay() now throws IllegalStateException
```

**Cost:** more classes and transitions to maintain. An enum plus a small transition table is often simpler for a small lifecycle. Persisted/concurrent transitions need atomic consistency checks. The demo checks lifecycle only; it does not charge a card.

## 14. Command — represent a request as an object

```java
interface Command { void execute(); void undo(); }
Light light = new Light();
Command command = new SwitchOn(light);
command.execute(); // light.isOn() == true
command.undo();    // light.isOn() == false
```

`SwitchOn` stores the receiver and its previous state. It rejects undo before execution and a second execution before undo. Capturing the previous value correctly restores an already-on light as well.

**Cost:** undo requires preserved state and clear rules for intervening changes. Real payments cannot be undone by reverting a field; refunds are separate business actions. Serializable queued commands need stable payload schemas, retries, and idempotency.

## 15. Template Method — fix the algorithm skeleton

```java
static abstract class DataImporter {
    final List<String> importData(String raw) {
        List<String> parsed = parse(raw);
        if (parsed.isEmpty() || parsed.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Empty data or field");
        return List.copyOf(parsed);
    }
    protected abstract List<String> parse(String raw);
}
// new CommaImporter().importData(" id, total ") -> [id, total]
```

The `final` template fixes parse → validate → snapshot. A subclass customizes parsing. `CommaImporter` demonstrates delimiter splitting; it deliberately does not support quoted CSV fields.

**Cost:** subclass coupling and a rigid skeleton. Choose Strategy when parsing should be supplied at runtime or vary independently of inheritance.

## 16. Chain of Responsibility — process ordered handlers

```java
static abstract class Handler {
    private final Handler next;
    Handler(Handler next) { this.next = next; }
    final String handle(Request request) {
        String rejection = reject(request);
        if (rejection != null) return rejection;
        return next == null ? "accepted" : next.handle(request);
    }
    protected abstract String reject(Request request);
}
Handler chain = new Authentication(new Authorization(new Validation(null)));
// Request(true, true, true)   -> accepted
// Request(false, false, false) -> unauthenticated
// Request(true, false, true)  -> forbidden
// Request(true, true, false)  -> invalid
```

The first rejection stops the chain. Another variant lets the first capable handler fulfill a request rather than using every handler as a gate.

**Cost:** order changes meaning, and an omitted handler can skip a required check. Test both success and stopping behavior. The boolean request flags are educational inputs, not a real authentication mechanism.

## Frequently confused patterns

| Pair | Distinction |
| --- | --- |
| Factory Method / Abstract Factory | One overridable creation hook versus an interface for related product families |
| Builder / Factory | Assemble a configured object step by step versus select/create a product |
| Adapter / Facade | Translate a contract versus simplify a subsystem |
| Decorator / Proxy | Add composable behavior versus control access or indirection; structures can look identical |
| Strategy / State | Caller-selected algorithm versus behavior driven by the object's lifecycle |
| Strategy / Template Method | Composition/delegation versus inheritance with a fixed skeleton |
| Observer / Command | Announce an event to subscribers versus represent an action to execute |
| Chain / Decorator | Forward or stop ordered handling versus preserve an operation while layering behavior |

## Other patterns worth recognizing

- **Iterator:** traverse a collection without exposing its representation; Java's `Iterator` is the standard example.
- **Bridge:** let two dimensions vary independently, such as shapes and rendering backends.
- **Flyweight:** share immutable intrinsic data across many small objects; keep context-specific state outside.
- **Mediator:** centralize complex interactions among peers; avoid turning the mediator into an all-purpose controller.
- **Memento:** capture state for restoration without exposing internals; snapshot cost and sensitive data matter.
- **Visitor:** add operations over a stable element hierarchy; adding new element types becomes more expensive.

Repository, MVC, dependency injection, and DAO are also common design vocabulary, but are not additional members of the classic 23 Gang of Four patterns. This guide prioritizes 16 practical patterns and briefly identifies the remaining seven.

Next: [practice and interview questions](04-PRACTICE.md).
