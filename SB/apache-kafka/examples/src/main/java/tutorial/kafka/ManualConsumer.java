package tutorial.kafka;

import java.time.Duration;
import java.util.List;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.errors.WakeupException;

public class ManualConsumer {
    public static void main(String[] args) {
        String group = args.length == 0 ? "audit-demo" : args[0];
        KafkaConsumer<String, String> c = new KafkaConsumer<>(Config.consumer(group));
        Runtime.getRuntime().addShutdownHook(new Thread(c::wakeup));
        try (c) {
            c.subscribe(List.of("orders"));
            while (true) {
                ConsumerRecords<String, String> batch = c.poll(Duration.ofSeconds(1));
                for (ConsumerRecord<String, String> r : batch) {
                    System.out.printf("%s-%d@%d key=%s value=%s%n", r.topic(), r.partition(), r.offset(), r.key(), r.value());
                    // A console print is an illustrative side effect, not a durable business transaction.
                }
                if (!batch.isEmpty()) c.commitSync(); // Only after the whole poll batch succeeds.
            }
        } catch (WakeupException expectedOnShutdown) {
            // Uncommitted work can replay after restart.
        }
    }
}
