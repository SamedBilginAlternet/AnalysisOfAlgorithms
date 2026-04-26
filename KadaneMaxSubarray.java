import java.util.Random;

public class KadaneMaxSubarray {

    public static int kadane(int[] a) {
        int maxEndHere = a[0];
        int maxSoFar = a[0];
        for (int i = 1; i < a.length; i++) {
            maxEndHere = Math.max(a[i], maxEndHere + a[i]);
            maxSoFar = Math.max(maxSoFar, maxEndHere);
        }
        return maxSoFar;
    }

    public static void main(String[] args) {
        int[] sizes = {100, 1_000, 10_000, 100_000, 1_000_000, 10_000_000};
        Random rng = new Random(42);

        System.out.println("=== Kadane's Algorithm ===\n");
        System.out.printf("%-12s | %-18s | %-10s%n", "n", "Sure", "Sonuc");
        System.out.println("-".repeat(46));

        for (int n : sizes) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = rng.nextInt(201) - 100;
            }

            long start = System.nanoTime();
            int result = kadane(arr);
            long time = System.nanoTime() - start;

            System.out.printf("%,12d | %,15d ns | %d%n", n, time, result);
        }
    }
}
