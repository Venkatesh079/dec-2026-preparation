import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/** Small, independent examples. All money-like integers below mean cents. */
public class PatternsDemo {
    // 1. Factory Method: subclasses choose the product used by an inherited workflow.
    interface Transport { String deliver(); }
    static abstract class Logistics {
        protected abstract Transport createTransport();
        String planDelivery() { return "Planned: " + createTransport().deliver(); }
    }
    static final class RoadLogistics extends Logistics {
        protected Transport createTransport() { return () -> "truck delivery"; }
    }
    static final class SeaLogistics extends Logistics {
        protected Transport createTransport() { return () -> "ship delivery"; }
    }

    // 2. Abstract Factory: produce a compatible family of related products.
    interface Button { String render(); }
    interface Checkbox { String render(); }
    interface UiFactory { Button button(); Checkbox checkbox(); }
    static final class LightUi implements UiFactory {
        public Button button() { return () -> "light button"; }
        public Checkbox checkbox() { return () -> "light checkbox"; }
    }
    static final class DarkUi implements UiFactory {
        public Button button() { return () -> "dark button"; }
        public Checkbox checkbox() { return () -> "dark checkbox"; }
    }
    static String renderForm(UiFactory factory) {
        return factory.button().render() + ", " + factory.checkbox().render();
    }

    // 3. Builder: named construction steps, then validation and immutable result.
    static final class HttpRequest {
        private final String url;
        private final int timeoutSeconds;
        private final Map<String, String> headers;
        private HttpRequest(Builder b) {
            url = b.url; timeoutSeconds = b.timeoutSeconds; headers = Map.copyOf(b.headers);
        }
        static Builder builder(String url) { return new Builder(url); }
        static final class Builder {
            private final String url;
            private int timeoutSeconds = 30;
            private final Map<String, String> headers = new HashMap<>();
            Builder(String url) { this.url = Objects.requireNonNull(url); }
            Builder timeoutSeconds(int seconds) { timeoutSeconds = seconds; return this; }
            Builder header(String key, String value) { headers.put(key, value); return this; }
            HttpRequest build() {
                if (url.isBlank() || timeoutSeconds <= 0) throw new IllegalArgumentException("Invalid request");
                return new HttpRequest(this);
            }
        }
    }

    // 4. Singleton: safe initialization; mutable state would still need synchronization.
    enum ApplicationInfo {
        INSTANCE;
        String applicationName() { return "Design Patterns Demo"; }
    }

    // 5. Prototype: explicitly copy configurable state; do not share mutable lists.
    static final class ReportTemplate {
        final String title;
        final List<String> columns;
        ReportTemplate(String title, List<String> columns) {
            this.title = title; this.columns = new ArrayList<>(columns);
        }
        ReportTemplate copy() { return new ReportTemplate(title, columns); }
    }

    // 6. Adapter: translate an existing API into the contract the client expects.
    interface Payment { String pay(int cents); }
    static final class LegacyBank {
        String makePayment(String currency, int minorUnits) { return currency + ":" + minorUnits; }
    }
    static final class BankAdapter implements Payment {
        private final LegacyBank bank;
        BankAdapter(LegacyBank bank) { this.bank = bank; }
        public String pay(int cents) {
            if (cents <= 0) throw new IllegalArgumentException("amount");
            return bank.makePayment("USD", cents);
        }
    }

    // 7. Decorator: preserve a contract while adding stackable behavior.
    interface Coffee { int cost(); String description(); }
    static final class Espresso implements Coffee {
        public int cost() { return 200; }
        public String description() { return "espresso"; }
    }
    record Milk(Coffee wrapped) implements Coffee {
        Milk { Objects.requireNonNull(wrapped); }
        public int cost() { return wrapped.cost() + 50; }
        public String description() { return wrapped.description() + " + milk"; }
    }
    record Caramel(Coffee wrapped) implements Coffee {
        Caramel { Objects.requireNonNull(wrapped); }
        public int cost() { return wrapped.cost() + 75; }
        public String description() { return wrapped.description() + " + caramel"; }
    }

    // 8. Facade: simplify an operation spanning multiple subsystem APIs.
    static final class Inventory { boolean available(String sku) { return "BOOK".equals(sku); } }
    static final class Shipping { String ship(String sku) { return "shipment:" + sku; } }
    static final class OrderFacade {
        private final Inventory inventory;
        private final Payment payment;
        private final Shipping shipping;
        OrderFacade(Inventory inventory, Payment payment, Shipping shipping) {
            this.inventory = inventory; this.payment = payment; this.shipping = shipping;
        }
        String place(String sku, int cents) {
            if (!inventory.available(sku)) throw new IllegalStateException("Out of stock");
            payment.pay(cents);
            return shipping.ship(sku);
        }
    }

    // 9. Proxy: same contract, controlled access to a real service.
    interface DocumentStore { String read(String id); }
    static final class InMemoryDocuments implements DocumentStore {
        public String read(String id) { return "document:" + id; }
    }
    record User(String name, boolean canRead) {}
    static final class AuthorizedDocuments implements DocumentStore {
        private final DocumentStore target;
        private final User user;
        AuthorizedDocuments(DocumentStore target, User user) { this.target = target; this.user = user; }
        public String read(String id) {
            if (!user.canRead()) throw new SecurityException("Access denied");
            return target.read(id);
        }
    }

    // 10. Composite: leaves and groups share the same recursive operation.
    interface FileNode { long size(); }
    record PlainFile(long bytes) implements FileNode {
        PlainFile { if (bytes < 0) throw new IllegalArgumentException("bytes"); }
        public long size() { return bytes; }
    }
    record Directory(List<FileNode> children) implements FileNode {
        Directory { children = List.copyOf(children); }
        public long size() { return children.stream().mapToLong(FileNode::size).sum(); }
    }

    // 11. Strategy: select an interchangeable algorithm from outside the context.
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

    // 12. Observer: notify a changing set of subscribers about an event.
    record OrderPlaced(String id) {}
    static final class OrderEvents {
        private final List<Consumer<OrderPlaced>> listeners = new ArrayList<>();
        void subscribe(Consumer<OrderPlaced> listener) { listeners.add(Objects.requireNonNull(listener)); }
        void unsubscribe(Consumer<OrderPlaced> listener) { listeners.remove(listener); }
        void publish(OrderPlaced event) {
            for (Consumer<OrderPlaced> listener : List.copyOf(listeners)) listener.accept(event);
        }
    }

    // 13. State: the current state controls behavior and allowed transitions.
    interface OrderState { String name(); void pay(Order order); void ship(Order order); }
    static final class Pending implements OrderState {
        public String name() { return "PENDING"; }
        public void pay(Order order) { order.state = new Paid(); }
        public void ship(Order order) { throw new IllegalStateException("Pay first"); }
    }
    static final class Paid implements OrderState {
        public String name() { return "PAID"; }
        public void pay(Order order) { throw new IllegalStateException("Already paid"); }
        public void ship(Order order) { order.state = new Shipped(); }
    }
    static final class Shipped implements OrderState {
        public String name() { return "SHIPPED"; }
        public void pay(Order order) { throw new IllegalStateException("Already shipped"); }
        public void ship(Order order) { throw new IllegalStateException("Already shipped"); }
    }
    static final class Order {
        private OrderState state = new Pending();
        void pay() { state.pay(this); }
        void ship() { state.ship(this); }
        String status() { return state.name(); }
    }

    // 14. Command: turn a request into an object, optionally with undo.
    interface Command { void execute(); void undo(); }
    static final class Light {
        private boolean on;
        void setOn(boolean value) { on = value; }
        boolean isOn() { return on; }
    }
    static final class SwitchOn implements Command {
        private final Light light;
        private boolean previous;
        private boolean executed;
        SwitchOn(Light light) { this.light = light; }
        public void execute() {
            if (executed) throw new IllegalStateException("Undo before re-execution");
            previous = light.isOn(); light.setOn(true); executed = true;
        }
        public void undo() {
            if (!executed) throw new IllegalStateException("Execute first");
            light.setOn(previous); executed = false;
        }
    }

    // 15. Template Method: fixed algorithm skeleton, subclass-defined steps.
    static abstract class DataImporter {
        final List<String> importData(String raw) {
            List<String> parsed = parse(raw);
            if (parsed.isEmpty() || parsed.stream().anyMatch(String::isBlank))
                throw new IllegalArgumentException("Empty data or field");
            return List.copyOf(parsed);
        }
        protected abstract List<String> parse(String raw);
    }
    static final class CommaImporter extends DataImporter {
        protected List<String> parse(String raw) {
            // Delimiter demo, not a full CSV parser (quoted commas are unsupported).
            return raw.lines().flatMap(line -> List.of(line.split(",", -1)).stream()).map(String::strip).toList();
        }
    }

    // 16. Chain of Responsibility: ordered handlers may stop or forward processing.
    record Request(boolean authenticated, boolean permitted, boolean valid) {}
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
    static final class Authentication extends Handler {
        Authentication(Handler next) { super(next); }
        protected String reject(Request r) { return r.authenticated() ? null : "unauthenticated"; }
    }
    static final class Authorization extends Handler {
        Authorization(Handler next) { super(next); }
        protected String reject(Request r) { return r.permitted() ? null : "forbidden"; }
    }
    static final class Validation extends Handler {
        Validation(Handler next) { super(next); }
        protected String reject(Request r) { return r.valid() ? null : "invalid"; }
    }

    public static void main(String[] args) {
        show("Factory Method", new RoadLogistics().planDelivery(), "Planned: truck delivery");
        show("Factory Method (sea)", new SeaLogistics().planDelivery(), "Planned: ship delivery");
        show("Abstract Factory", renderForm(new DarkUi()), "dark button, dark checkbox");
        show("Abstract Factory (light)", renderForm(new LightUi()), "light button, light checkbox");
        HttpRequest.Builder builder = HttpRequest.builder("https://example.com").timeoutSeconds(5).header("Accept", "text/plain");
        HttpRequest request = builder.build();
        builder.header("Accept", "application/json");
        show("Builder", request.url + " timeout=" + request.timeoutSeconds + " " + request.headers.get("Accept"),
                "https://example.com timeout=5 text/plain");
        expect(IllegalArgumentException.class, () -> HttpRequest.builder("x").timeoutSeconds(0).build());
        show("Singleton", ApplicationInfo.INSTANCE.applicationName(), "Design Patterns Demo");
        check(ApplicationInfo.INSTANCE == ApplicationInfo.INSTANCE, "singleton identity");
        ReportTemplate original = new ReportTemplate("Sales", List.of("id"));
        ReportTemplate copy = original.copy(); copy.columns.add("total");
        check(original.columns.equals(List.of("id")), "prototype shared state");
        show("Prototype", copy.columns.toString(), "[id, total]");
        Payment payment = new BankAdapter(new LegacyBank());
        show("Adapter", payment.pay(2500), "USD:2500");
        Coffee coffee = new Caramel(new Milk(new Espresso()));
        show("Decorator", coffee.description() + " = " + coffee.cost(), "espresso + milk + caramel = 325");
        OrderFacade facade = new OrderFacade(new Inventory(), payment, new Shipping());
        show("Facade", facade.place("BOOK", 2500), "shipment:BOOK");
        expect(IllegalStateException.class, () -> facade.place("MISSING", 2500));
        DocumentStore target = new InMemoryDocuments();
        show("Proxy", new AuthorizedDocuments(target, new User("Asha", true)).read("1"), "document:1");
        expect(SecurityException.class, () -> new AuthorizedDocuments(target, new User("Guest", false)).read("1"));
        FileNode tree = new Directory(List.of(new PlainFile(10), new Directory(List.of(new PlainFile(20)))));
        show("Composite", Long.toString(tree.size()), "30");
        show("Strategy", Integer.toString(checkoutTotal(6000, new StandardShipping())), "6000");
        check(checkoutTotal(6000, new ExpressShipping()) == 7200, "express shipping");
        OrderEvents events = new OrderEvents();
        List<String> observed = new ArrayList<>();
        Consumer<OrderPlaced> email = e -> observed.add("email:" + e.id());
        events.subscribe(email); events.subscribe(e -> observed.add("audit:" + e.id()));
        events.publish(new OrderPlaced("1")); events.unsubscribe(email); events.publish(new OrderPlaced("2"));
        show("Observer", observed.toString(), "[email:1, audit:1, audit:2]");
        Order order = new Order();
        expect(IllegalStateException.class, order::ship); order.pay(); order.ship();
        show("State", order.status(), "SHIPPED");
        expect(IllegalStateException.class, order::pay);
        Light light = new Light(); Command command = new SwitchOn(light);
        expect(IllegalStateException.class, command::undo);
        command.execute(); check(light.isOn(), "command execute"); command.undo();
        show("Command", Boolean.toString(light.isOn()), "false");
        show("Template Method", new CommaImporter().importData(" id, total ").toString(), "[id, total]");
        expect(IllegalArgumentException.class, () -> new CommaImporter().importData("id,"));
        Handler chain = new Authentication(new Authorization(new Validation(null)));
        show("Chain of Responsibility", chain.handle(new Request(true, true, true)), "accepted");
        check(chain.handle(new Request(false, false, false)).equals("unauthenticated"), "authentication first");
        check(chain.handle(new Request(true, false, true)).equals("forbidden"), "authorization");
        check(chain.handle(new Request(true, true, false)).equals("invalid"), "validation");
        System.out.println("All 16 pattern checks passed");
    }
    static void show(String pattern, String actual, String expected) {
        check(actual.equals(expected), pattern + ": " + actual);
        System.out.println(pattern + ": " + actual);
    }
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try { action.run(); } catch (RuntimeException ex) {
            if (type.isInstance(ex)) return;
            throw ex;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
