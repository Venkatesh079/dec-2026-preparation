package tutorial.kafka;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;

public class TransactionalRouter {
    public static void main(String[] args) {
        Properties p = Config.producer();
        p.put("transactional.id", System.getenv().getOrDefault("TRANSACTIONAL_ID", "orders-router-local-1"));
        KafkaConsumer<String, String> c = new KafkaConsumer<>(Config.consumer("orders-router"));
        Runtime.getRuntime().addShutdownHook(new Thread(c::wakeup));
        try (c; KafkaProducer<String, String> producer = new KafkaProducer<>(p)) {
            producer.initTransactions();
            c.subscribe(List.of("orders"));
            while (true) {
                ConsumerRecords<String, String> batch = c.poll(Duration.ofSeconds(1));
                if (batch.isEmpty()) continue;
                producer.beginTransaction();
                // On any exception exit and close; never continue polling with an aborted batch position.
                Map<TopicPartition, OffsetAndMetadata> offsets = new HashMap<>();
                for (ConsumerRecord<String, String> r : batch) {
                    String target = "approved-orders";
                    String error = null;
                    try {
                        Order.parse(r.value());
                        if (r.key() == null || r.key().isBlank()) throw new IllegalArgumentException("Missing order key");
                    } catch (IllegalArgumentException invalid) {
                        target = "orders-dlq";
                        error = invalid.getMessage();
                    }
                    ProducerRecord<String, String> out = new ProducerRecord<>(target, r.key(), r.value());
                    out.headers().add("source", (r.topic() + ":" + r.partition() + ":" + r.offset()).getBytes(StandardCharsets.UTF_8));
                    if (error != null) out.headers().add("error", error.getBytes(StandardCharsets.UTF_8));
                    producer.send(out);
                    offsets.put(new TopicPartition(r.topic(), r.partition()), new OffsetAndMetadata(r.offset() + 1));
                }
                producer.sendOffsetsToTransaction(offsets, c.groupMetadata());
                // commitTransaction waits for pending sends and surfaces send failures.
                producer.commitTransaction();
                System.out.println("Committed routed batch: " + batch.count());
            }
        } catch (WakeupException expectedOnShutdown) {
            // A transaction interrupted by shutdown is resolved by recovery/transaction timeout.
        }
        // Other failures propagate. Restart with the same logical transactional ID.
    }
}
