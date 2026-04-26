import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;

public class LeakyBucketRateLimiter {

    private final LinkedBlockingQueue<Runnable> bucket;
    private final ScheduledExecutorService scheduler;
    private final LongAdder processedCount = new LongAdder();

    public LeakyBucketRateLimiter(int capacity, long leakIntervalMs) {
        this.bucket = new LinkedBlockingQueue<>(capacity);
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "leaky-bucket-drain");
            t.setDaemon(true);
            return t;
        });
        this.scheduler.scheduleAtFixedRate(
                this::leak, 0, leakIntervalMs, TimeUnit.MILLISECONDS);
    }

    public boolean allowRequest(Runnable task) {
        return bucket.offer(task);
    }

    public boolean allowRequest() {
        return bucket.offer(() -> {});
    }

    private void leak() {
        Runnable task = bucket.poll();
        if (task != null) {
            task.run();
            processedCount.increment();
        }
    }

    public int getQueueSize() {
        return bucket.size();
    }

    public long getProcessedCount() {
        return processedCount.sum();
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // ===================== DEMO & BENCHMARK =====================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Leaky Bucket Rate Limiter - Demo ===\n");

        // --- Test 1: Basit kullanim (kapasite=50, her 10ms bir sizdir) ---
        System.out.println("[Test 1] Ardisik 80 istek (kapasite=50):");
        LeakyBucketRateLimiter limiter = new LeakyBucketRateLimiter(50, 10);

        int accepted = 0;
        int rejected = 0;
        for (int i = 0; i < 80; i++) {
            if (limiter.allowRequest()) {
                accepted++;
            } else {
                rejected++;
            }
        }
        System.out.printf("  Kabul: %d, Red: %d%n", accepted, rejected);

        // Kuyrugun bosalmasini bekle
        Thread.sleep(1000);
        System.out.printf("  Islenen (1s sonra): %d%n%n", limiter.getProcessedCount());
        limiter.shutdown();

        // --- Test 2: Throughput olcumu (tek is parcacigi) ---
        System.out.println("[Test 2] Tek is parcacigi throughput testi (5 saniye):");
        // Buyuk kapasite, cok hizli sizdir
        LeakyBucketRateLimiter benchLimiter =
                new LeakyBucketRateLimiter(Integer.MAX_VALUE, 1);

        long ops = 0;
        long start = System.nanoTime();
        long deadline = start + 5_000_000_000L;
        while (System.nanoTime() < deadline) {
            benchLimiter.allowRequest();
            ops++;
        }
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("  Toplam islem: %,d | Sure: %d ms | Throughput: %,.0f ops/s%n%n",
                ops, durationMs, ops * 1000.0 / durationMs);
        benchLimiter.shutdown();

        // --- Test 3: Cok is parcacikli test ---
        int threadCount = 4;
        int requestsPerThread = 250_000;
        System.out.printf("[Test 3] %d is parcacigi x %,d istek:%n", threadCount, requestsPerThread);

        LeakyBucketRateLimiter multiLimiter =
                new LeakyBucketRateLimiter(100_000, 1);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        LongAdder totalAccepted = new LongAdder();
        LongAdder totalRejected = new LongAdder();

        long multiStart = System.nanoTime();
        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                for (int i = 0; i < requestsPerThread; i++) {
                    if (multiLimiter.allowRequest()) {
                        totalAccepted.increment();
                    } else {
                        totalRejected.increment();
                    }
                }
                latch.countDown();
            });
        }
        latch.await();
        long multiDuration = (System.nanoTime() - multiStart) / 1_000_000;

        System.out.printf("  Kabul: %,d | Red: %,d | Sure: %d ms%n",
                totalAccepted.sum(), totalRejected.sum(), multiDuration);

        executor.shutdown();
        multiLimiter.shutdown();
        System.out.println("\nTum testler tamamlandi.");
    }
}
