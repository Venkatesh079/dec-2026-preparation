import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Run: java -cp out OopDemo */
public class OopDemo {
    // Encapsulation: callers cannot bypass the positive-amount/balance invariants.
    static final class BankAccount {
        private BigDecimal balance = BigDecimal.ZERO;
        public BigDecimal balance() { return balance; }
        public void deposit(BigDecimal amount) {
            requirePositive(amount);
            balance = balance.add(amount);
        }
        public void withdraw(BigDecimal amount) {
            requirePositive(amount);
            if (balance.compareTo(amount) < 0) throw new IllegalArgumentException("Insufficient balance");
            balance = balance.subtract(amount);
        }
        private static void requirePositive(BigDecimal amount) {
            if (Objects.requireNonNull(amount).signum() <= 0)
                throw new IllegalArgumentException("Amount must be positive");
        }
    }

    // Abstraction + runtime polymorphism: callers depend on a contract.
    interface Shape { double area(); }
    record Circle(double radius) implements Shape {
        Circle { if (!Double.isFinite(radius) || radius <= 0) throw new IllegalArgumentException("radius"); }
        @Override public double area() { return Math.PI * radius * radius; }
    }
    record Rectangle(double width, double height) implements Shape {
        Rectangle {
            if (!Double.isFinite(width) || !Double.isFinite(height) || width <= 0 || height <= 0)
                throw new IllegalArgumentException("dimensions");
        }
        @Override public double area() { return width * height; }
    }

    // Class inheritance: specialize a real is-a relationship with shared behavior.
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
            if (Objects.requireNonNull(salary).signum() < 0) throw new IllegalArgumentException("salary");
            this.salary = salary;
        }
        @Override public BigDecimal monthlyPay() { return salary; }
    }

    interface Sender { void send(String message); }
    // Composition: NotificationService has a Sender, supplied from outside.
    static final class NotificationService {
        private final Sender sender;
        NotificationService(Sender sender) { this.sender = Objects.requireNonNull(sender); }
        void orderPlaced(String id) { sender.send("Order placed: " + id); }
    }

    // List.copyOf protects against later mutation through the input or accessor.
    record OrderSummary(String id, List<String> items) {
        OrderSummary {
            Objects.requireNonNull(id);
            items = List.copyOf(items);
        }
    }

    // Overloading is resolved from the declared argument types at compile time.
    static String describe(Object value) { return "Object"; }
    static String describe(String value) { return "String"; }

    public static void main(String[] args) {
        BankAccount account = new BankAccount();
        account.deposit(new BigDecimal("100.00"));
        account.withdraw(new BigDecimal("30.00"));
        check(account.balance().compareTo(new BigDecimal("70.00")) == 0, "balance");
        try {
            account.withdraw(new BigDecimal("80.00"));
            throw new AssertionError("Overdraft accepted");
        } catch (IllegalArgumentException expected) {
            check(account.balance().compareTo(new BigDecimal("70.00")) == 0, "failed withdrawal changed balance");
        }
        System.out.println("Encapsulation: balance = " + account.balance());
        List<Shape> shapes = List.of(new Circle(2), new Rectangle(3, 4));
        for (Shape shape : shapes) System.out.printf("%s area = %.2f%n", shape.getClass().getSimpleName(), shape.area());
        check(shapes.get(1).area() == 12.0, "polymorphic rectangle");
        Employee employee = new SalariedEmployee("Asha", new BigDecimal("5000"));
        System.out.println("Inheritance: " + employee.name() + " earns " + employee.monthlyPay());
        List<String> sent = new ArrayList<>();
        new NotificationService(sent::add).orderPlaced("ORD-1");
        check(sent.equals(List.of("Order placed: ORD-1")), "composed sender");
        System.out.println("Composition: " + sent);
        List<String> items = new ArrayList<>(List.of("Book"));
        OrderSummary summary = new OrderSummary("ORD-1", items);
        items.add("Pen");
        check(summary.items().equals(List.of("Book")), "defensive copy");
        Object text = "hello";
        check(describe(text).equals("Object"), "overload selection");
        System.out.println("Overloading: " + describe(text) + ", " + describe("hello"));
        System.out.println("OOP checks passed");
    }
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
