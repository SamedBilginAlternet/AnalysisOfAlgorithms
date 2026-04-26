import java.util.concurrent.AtomicLong;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.LongAdder;

public class TokenBucketRateLimiter {

    private final long maxTokens;
    private final long refillPerSecond;
    private final AtomicLong availableTokens;
    private final AtomicLong lastRefillNanos;

    public TokenBucketRateLimiter(long maxTokens, long refillPerSecond) {
        this.maxTokens = maxTokens;
        this.refillPerSecond = refillPerSecond;
        this.availableTokens = new AtomicLong(maxTokens);
        this.lastRefillNanos = new AtomicLong(System.nanoTime());
    }

    public boolean allowRequest() {
        refill();
        long current;
        do {
            current = availableTokens.get();
            if (current <= 0) {
                return false;
            }
        } while (!availableTokens.compareAndSet(current, current - 1));
        return true;
    }

    private void refill() {
        long now = System.nanoTime();
        long last = lastRefillNanos.get();
        long elapsed = now - last;
        long tokensToAdd = elapsed * refillPerSecond / 1_000_000_000L;
        if (tokensToAdd > 0) {
            long newCount = Math.min(maxTokens, availableTokens.get() + tokensToAdd);
            availableTokens.set(newCount);
            lastRefillNanos.set(now);
        }
    }

    public long getAvailableTokens() {
        return availableTokens.get();
    }

    // ===================== DEMO & BENCHMARK =====================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Token Bucket Rate Limiter - Demo ===\n");

        // Saniyede 1000 jeton, maksimum 100 jeton kapasitesi
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(100, 1000);

        // --- Test 1: Basit kullanim ---
        System.out.println("[Test 1] Ardisik 120 istek (kapasite=100):");
        int accepted = 0;
        int rejected = 0;
        for (int i = 0; i < 120; i++) {
            if (limiter.allowRequest()) {
                accepted++;
            } else {
                rejected++;
            }
        }
        System.out.printf("  Kabul: %d, Red: %d%n%n", accepted, rejected);

        // --- Test 2: Throughput olcumu (tek is parcacigi) ---
        System.out.println("[Test 2] Tek is parcacigi throughput testi (5 saniye):");
        TokenBucketRateLimiter benchLimiter = new TokenBucketRateLimiter(Long.MAX_VALUE, Long.MAX_VALUE);
        long ops = 0;
        long start = System.nanoTime();
        long deadline = start + 5_000_000_000L; // 5 saniye
        while (System.nanoTime() < deadline) {
            benchLimiter.allowRequest();
            ops++;
        }
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("  Toplam islem: %,d | Sure: %d ms | Throughput: %,.0f ops/s%n%n",
                ops, durationMs, ops * 1000.0 / durationMs);

        // --- Test 3: Cok is parcacikli test ---
        int threadCount = 4;
        int requestsPerThread = 250_000;
        System.out.printf("[Test 3] %d is parcacigi x %,d istek:%n", threadCount, requestsPerThread);

        TokenBucketRateLimiter multiLimiter = new TokenBucketRateLimiter(10_000, 100_000);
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
        System.out.println("\nTum testler tamamlandi.");
    }
}
