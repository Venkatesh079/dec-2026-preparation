import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyDemo {
    public static void main(String[] args) throws Exception {
        System.out.println("Atomic count: " + atomicCount());
        System.out.println("Consumed sum: " + producerConsumer());
        System.out.println("Combined total: " + combinedTotal());
    }

    private static int atomicCount() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        AtomicInteger count = new AtomicInteger();
        try {
            List<Future<?>> tasks = new ArrayList<>();
            for (int worker = 0; worker < 4; worker++) {
                tasks.add(pool.submit(() -> {
                    for (int i = 0; i < 10_000; i++) {
                        if (Thread.currentThread().isInterrupted()) return;
                        count.incrementAndGet();
                    }
                }));
            }
            for (Future<?> task : tasks) task.get(5, TimeUnit.SECONDS);
            return count.get();
        } finally {
            stop(pool);
        }
    }

    private static int producerConsumer() throws Exception {
        // Positive values are data; -1 is reserved as a stop marker.
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> consumer = pool.submit(() -> {
                int sum = 0;
                while (true) {
                    int value = queue.take();
                    if (value == -1) return sum;
                    sum += value;
                }
            });
            Future<?> producer = pool.submit(() -> {
                for (int value = 1; value <= 10; value++) queue.put(value);
                queue.put(-1);
                return null;
            });
            producer.get(5, TimeUnit.SECONDS);
            return consumer.get(5, TimeUnit.SECONDS);
        } finally {
            stop(pool);
        }
    }

    private static int combinedTotal() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<Integer> price = CompletableFuture.supplyAsync(() -> 100, pool);
            CompletableFuture<Integer> shipping = CompletableFuture.supplyAsync(() -> 10, pool);
            return price.thenCombine(shipping, Integer::sum).get(5, TimeUnit.SECONDS);
        } finally {
            stop(pool);
        }
    }

    private static void stop(ExecutorService pool) throws InterruptedException {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(2, TimeUnit.SECONDS)) {
                pool.shutdownNow();
                if (!pool.awaitTermination(2, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Executor did not terminate");
                }
            }
        } catch (InterruptedException interrupted) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            throw interrupted;
        }
    }
}
