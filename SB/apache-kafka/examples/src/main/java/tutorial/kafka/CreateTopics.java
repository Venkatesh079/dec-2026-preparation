package tutorial.kafka;

import java.util.List;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.errors.TopicExistsException;
import java.util.concurrent.ExecutionException;

public class CreateTopics {
    public static void main(String[] args) throws Exception {
        try (Admin admin = Admin.create(java.util.Map.of("bootstrap.servers", Config.bootstrap()))) {
            for (String name : List.of("orders", "approved-orders", "orders-dlq", "customer-counts")) {
                try { admin.createTopics(List.of(new NewTopic(name, 3, (short) 1))).all().get(); }
                catch (ExecutionException e) {
                    if (!(e.getCause() instanceof TopicExistsException)) throw e;
                }
                System.out.println("Ready: " + name);
            }
        }
    }
}
