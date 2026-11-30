package tutorial.kafka;

import java.time.Duration;
import java.util.Properties;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.kstream.*;

public class CustomerCounts {
    public static void main(String[] args) {
        StreamsBuilder b = new StreamsBuilder();
        b.<String, String>stream("approved-orders", Consumed.with(Serdes.String(), Serdes.String()))
            .selectKey((orderId, value) -> Order.parse(value).customerId())
            .groupByKey(Grouped.with(Serdes.String(), Serdes.String()))
            .count(Materialized.as("customer-order-counts"))
            .toStream().mapValues(Object::toString)
            .to("customer-counts", Produced.with(Serdes.String(), Serdes.String()));
        Properties p = new Properties();
        p.put(StreamsConfig.APPLICATION_ID_CONFIG, "customer-counts-v1");
        p.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, Config.bootstrap());
        p.put(StreamsConfig.PROCESSING_GUARANTEE_CONFIG, StreamsConfig.EXACTLY_ONCE_V2);
        p.put(StreamsConfig.REPLICATION_FACTOR_CONFIG, 1); // local broker only
        p.put(StreamsConfig.STATE_DIR_CONFIG, ".state/customer-counts");
        p.put("auto.offset.reset", "earliest");
        try (KafkaStreams streams = new KafkaStreams(b.build(), p)) {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> streams.close(Duration.ofSeconds(10))));
            streams.start();
            // Keep main alive; shutdown hook closes Streams on Ctrl-C.
            new java.util.concurrent.CountDownLatch(1).await();
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
