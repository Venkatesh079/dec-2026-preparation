# SOLID principles in Java

SOLID provides five ways to reason about responsibilities, extension, behavioral contracts, client interfaces, and dependency direction. They are design heuristics, not a requirement to maximize interfaces or class counts.

Runnable examples: [SolidDemo.java](examples/SolidDemo.java).

## S — Single Responsibility Principle

**A module should have one coherent reason to change.** A class may contain many methods that serve one responsibility.

Problem:

```java
class InvoiceManager {
    // Tax policy, SQL storage, and email templates change for different reasons.
    void calculateTax() { /* ... */ }
    void saveToDatabase() { /* ... */ }
    void sendEmail() { /* ... */ }
}
```

Improvement:

```java
static final class InvoiceCalculator {
    BigDecimal total(Invoice invoice, BigDecimal taxRate) {
        if (taxRate.signum() < 0) throw new IllegalArgumentException("taxRate");
        return invoice.subtotal().multiply(BigDecimal.ONE.add(taxRate));
    }
}
interface InvoiceRepository { void save(Invoice invoice); }
interface InvoiceSender { void send(Invoice invoice); }

static final class InvoiceService {
    private final InvoiceRepository repository;
    private final InvoiceSender sender;
    InvoiceService(InvoiceRepository repository, InvoiceSender sender) {
        this.repository = Objects.requireNonNull(repository);
        this.sender = Objects.requireNonNull(sender);
    }
    void issue(Invoice invoice) {
        repository.save(invoice);
        sender.send(invoice);
    }
}
```

`Invoice` holds an ID and nonnegative subtotal. For subtotal `100.00` and rate `0.18`, the calculator returns a value numerically equal to `118.00`. Its exact scale depends on arithmetic; real billing must define currency and rounding rules.

**Why better:** storage changes do not require editing tax calculations. `InvoiceService` has the coherent responsibility of orchestrating issuance.

**Tradeoff:** excessive splitting makes simple logic harder to follow. Keep closely related rules together. Saving and emailing are not atomic; reliable delivery needs a separate failure-handling design such as an outbox.

## O — Open/Closed Principle

**Modules should support anticipated extension without repeatedly modifying stable policy code.** This does not mean existing source can never change.

Problem:

```java
// Adding every customer category requires editing this central branch.
if (customerType.equals("LOYALTY")) { /* 10% discount */ }
else if (customerType.equals("EMPLOYEE")) { /* another rule */ }
```

Improvement:

```java
interface DiscountPolicy { BigDecimal discount(BigDecimal subtotal); }
static final class NoDiscount implements DiscountPolicy {
    public BigDecimal discount(BigDecimal subtotal) { return BigDecimal.ZERO; }
}
static final class LoyaltyDiscount implements DiscountPolicy {
    public BigDecimal discount(BigDecimal subtotal) {
        return subtotal.multiply(new BigDecimal("0.10"));
    }
}
static BigDecimal amountDue(BigDecimal subtotal, DiscountPolicy policy) {
    if (subtotal.signum() < 0) throw new IllegalArgumentException("subtotal");
    BigDecimal discount = policy.discount(subtotal);
    if (discount == null || discount.signum() < 0 || discount.compareTo(subtotal) > 0)
        throw new IllegalArgumentException("Invalid discount policy result");
    return subtotal.subtract(discount);
}
```

`amountDue(100, new LoyaltyDiscount())` returns `90` numerically. A new seasonal policy implements the same contract; the amount calculation stays unchanged. Object construction or registration may still change.

**When useful:** pricing, validation, routing, or export algorithms vary independently.

**Tradeoff:** a small, stable set of cases can be clearer as a switch. Abstract around an actual axis of change.

## L — Liskov Substitution Principle

**A subtype must be usable wherever its base contract is expected without breaking client expectations.** Compilation alone does not establish substitutability.

Problem:

```java
interface BadBird { void fly(); }
class Penguin implements BadBird {
    public void fly() { throw new UnsupportedOperationException(); }
}
```

If `BadBird.fly()` promises flight for every bird, Penguin violates that promise. Similarly, a mutable Square subtype of mutable Rectangle can break clients that assume width and height can change independently.

Improvement:

```java
interface Bird { String move(); }
interface FlyingBird extends Bird { String fly(); }
static final class Sparrow implements FlyingBird {
    public String move() { return fly(); }
    public String fly() { return "Sparrow flies"; }
}
static final class Penguin implements Bird {
    public String move() { return "Penguin swims"; }
}
```

Every `Bird` can fulfill `move`; only `FlyingBird` promises `fly`. A client can iterate over both birds without special checks.

Check behavioral contracts:

- Do not strengthen preconditions: a subtype cannot unexpectedly reject inputs accepted by the base contract.
- Do not weaken postconditions: it must deliver the guarantees clients rely on.
- Preserve invariants and permitted state transitions.
- Keep exception and side-effect behavior consistent with the contract.

**Nuance:** throwing `UnsupportedOperationException` is not automatically a violation if the base contract explicitly permits an optional operation. The problem is breaking the actual promise.

## I — Interface Segregation Principle

**Clients should not depend on capabilities they do not need.** Shape interfaces around cohesive client roles.

Problem:

```java
interface Machine {
    void print(String document);
    void scan();
    void fax();
}
// A basic printer would need meaningless scan/fax implementations.
```

Improvement:

```java
interface Printer { String print(String document); }
interface Scanner { String scan(); }
static final class BasicPrinter implements Printer {
    public String print(String document) { return "Printed: " + document; }
}
static final class OfficeDevice implements Printer, Scanner {
    public String print(String document) { return "Printed: " + document; }
    public String scan() { return "Scanned page"; }
}
```

A print-only client accepts `Printer`; it need not know whether scanning exists. An office device can implement both roles.

**Tradeoff:** dozens of arbitrary single-method interfaces can obscure a cohesive API. Split based on different client needs, not method count.

## D — Dependency Inversion Principle

**High-level policy and low-level infrastructure should depend on abstractions. Infrastructure details implement the contracts required by policy.**

Problem:

```java
class Checkout {
    // Checkout is coupled to a concrete provider and its construction details.
    private final VendorPaymentClient client = new VendorPaymentClient();
}
```

Improvement:

```java
interface PaymentGateway { String charge(BigDecimal amount); }
static final class CheckoutService {
    private final PaymentGateway gateway;
    CheckoutService(PaymentGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }
    String checkout(BigDecimal amount) {
        if (Objects.requireNonNull(amount).signum() <= 0)
            throw new IllegalArgumentException("amount");
        return gateway.charge(amount);
    }
}

List<BigDecimal> charges = new ArrayList<>();
CheckoutService checkout = new CheckoutService(amount -> {
    charges.add(amount);
    return "PAY-1";
});
checkout.checkout(new BigDecimal("90"));
// charges contains 90, without contacting a payment provider.
```

A provider adapter implements `PaymentGateway`; a startup composition root supplies it to checkout. Keep the policy contract in a domain/application module rather than making policy import an infrastructure-owned API.

**DIP versus dependency injection:** DIP describes dependency direction. Injection describes how a collaborator is supplied. Injecting a concrete vendor client is dependency injection but does not necessarily achieve dependency inversion. A framework is optional.

## One design can express several principles

`CheckoutService` can use a narrow gateway interface (ISP), depend on it (DIP), accept alternative implementations (OCP), and require each implementation to honor payment semantics (LSP). Keeping gateway integration separate from checkout rules supports SRP.

An interface alone guarantees none of these. A gateway contract still needs clear meaning for success, failure, retries, timeouts, duplicate requests, and currency.

## Quick diagnosis

| Symptom | First question |
| --- | --- |
| One class changes for pricing, database, and email updates | Are there separate reasons to change? SRP |
| Every new rule edits the same central algorithm | Is there a stable extension point? OCP |
| Callers check subtype before using an inherited method | Is the base contract honest? LSP |
| Implementations throw for unrelated capabilities | Are client roles mixed together? ISP |
| Business rules construct vendor SDK clients | Does policy depend on details? DIP |

Next: [design patterns](03-DESIGN-PATTERNS.md).
