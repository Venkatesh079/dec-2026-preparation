import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SolidDemo {
    record Invoice(String id, BigDecimal subtotal) {
        Invoice {
            Objects.requireNonNull(id);
            if (Objects.requireNonNull(subtotal).signum() < 0) throw new IllegalArgumentException("subtotal");
        }
    }
    // SRP: calculation, persistence, and delivery have different reasons to change.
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
        void issue(Invoice invoice) { repository.save(invoice); sender.send(invoice); }
    }

    // OCP: a new policy implements the existing contract; checkout stays unchanged.
    interface DiscountPolicy { BigDecimal discount(BigDecimal subtotal); }
    static final class NoDiscount implements DiscountPolicy {
        public BigDecimal discount(BigDecimal subtotal) { return BigDecimal.ZERO; }
    }
    static final class LoyaltyDiscount implements DiscountPolicy {
        public BigDecimal discount(BigDecimal subtotal) { return subtotal.multiply(new BigDecimal("0.10")); }
    }
    static BigDecimal amountDue(BigDecimal subtotal, DiscountPolicy policy) {
        if (subtotal.signum() < 0) throw new IllegalArgumentException("subtotal");
        BigDecimal discount = policy.discount(subtotal);
        if (discount == null || discount.signum() < 0 || discount.compareTo(subtotal) > 0)
            throw new IllegalArgumentException("Invalid discount policy result");
        return subtotal.subtract(discount);
    }

    // LSP: every Bird can move; only FlyingBird promises flight.
    interface Bird { String move(); }
    interface FlyingBird extends Bird { String fly(); }
    static final class Sparrow implements FlyingBird {
        public String move() { return fly(); }
        public String fly() { return "Sparrow flies"; }
    }
    static final class Penguin implements Bird {
        public String move() { return "Penguin swims"; }
    }

    // ISP: clients require only the capability they actually use.
    interface Printer { String print(String document); }
    interface Scanner { String scan(); }
    static final class BasicPrinter implements Printer {
        public String print(String document) { return "Printed: " + document; }
    }
    static final class OfficeDevice implements Printer, Scanner {
        public String print(String document) { return "Printed: " + document; }
        public String scan() { return "Scanned page"; }
    }

    // DIP: business logic owns a payment contract, infrastructure implements it.
    interface PaymentGateway { String charge(BigDecimal amount); }
    static final class CheckoutService {
        private final PaymentGateway gateway;
        CheckoutService(PaymentGateway gateway) { this.gateway = Objects.requireNonNull(gateway); }
        String checkout(BigDecimal amount) {
            if (Objects.requireNonNull(amount).signum() <= 0) throw new IllegalArgumentException("amount");
            return gateway.charge(amount);
        }
    }
    public static void main(String[] args) {
        Invoice invoice = new Invoice("INV-1", new BigDecimal("100.00"));
        BigDecimal total = new InvoiceCalculator().total(invoice, new BigDecimal("0.18"));
        check(total.compareTo(new BigDecimal("118")) == 0, "tax total");
        List<String> events = new ArrayList<>();
        new InvoiceService(i -> events.add("saved " + i.id()), i -> events.add("sent " + i.id())).issue(invoice);
        check(events.equals(List.of("saved INV-1", "sent INV-1")), "invoice orchestration");
        System.out.println("SRP: total = " + total + ", " + events);
        check(amountDue(invoice.subtotal(), new NoDiscount()).compareTo(new BigDecimal("100")) == 0, "no discount");
        check(amountDue(invoice.subtotal(), new LoyaltyDiscount()).compareTo(new BigDecimal("90")) == 0, "loyalty discount");
        System.out.println("OCP: loyalty amount = " + amountDue(invoice.subtotal(), new LoyaltyDiscount()));
        for (Bird bird : List.of(new Sparrow(), new Penguin())) System.out.println("LSP: " + bird.move());
        Printer printer = new BasicPrinter();
        check(printer.print("Invoice").equals("Printed: Invoice"), "printer contract");
        System.out.println("ISP: " + printer.print("Invoice"));
        List<BigDecimal> charges = new ArrayList<>();
        CheckoutService checkout = new CheckoutService(amount -> { charges.add(amount); return "PAY-1"; });
        check(checkout.checkout(new BigDecimal("90")).equals("PAY-1"), "payment result");
        check(charges.equals(List.of(new BigDecimal("90"))), "payment amount");
        System.out.println("DIP: injected gateway charged " + charges);
        System.out.println("SOLID checks passed");
    }
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
