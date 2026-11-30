package tutorial.kafka;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Future;
import org.apache.kafka.clients.producer.*;

public class OrderProducer {
    public static void main(String[] args) throws Exception {
        int count = args.length == 0 ? 12 : Integer.parseInt(args[0]);
        if (count < 1) throw new IllegalArgumentException("count must be positive");
        String run = UUID.randomUUID().toString();
        try (KafkaProducer<String, String> p = new KafkaProducer<>(Config.producer())) {
            List<Future<RecordMetadata>> pending = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                String value = run + "-" + i + "|customer-" + (i % 3) + "|" + (1000 + i);
                pending.add(p.send(new ProducerRecord<>("orders", "order-" + run + "-" + i, value)));
            }
            for (Future<RecordMetadata> f : pending) {
                RecordMetadata m = f.get(); // Surface every delivery failure after submitting the batch.
                System.out.printf("Acknowledged %s-%d@%d%n", m.topic(), m.partition(), m.offset());
            }
        }
    }
}
