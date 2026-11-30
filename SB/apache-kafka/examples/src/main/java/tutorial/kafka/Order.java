package tutorial.kafka;

// Deliberately small wire format: eventId|customerId|amountCents. Kafka key is orderId.
public record Order(String eventId, String customerId, long amountCents) {
    public static Order parse(String value) {
        if (value == null) throw new IllegalArgumentException("Tombstone not accepted");
        String[] fields = value.split("\\|", -1);
        if (fields.length != 3 || fields[0].isBlank() || fields[1].isBlank())
            throw new IllegalArgumentException("Expected eventId|customerId|amountCents");
        long cents = Long.parseLong(fields[2]);
        if (cents <= 0) throw new IllegalArgumentException("Amount must be positive");
        return new Order(fields[0], fields[1], cents);
    }
}
