import java.util.Random;

public class BruteForceMaxSubarray {

    // O(n^3) - Uclu dongu
    public static int maxSubarrayN3(int[] a) {
        int n = a.length;
        int maxSum = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                int sum = 0;
                for (int k = i; k <= j; k++) {
                    sum += a[k];
                }
                if (sum > maxSum) {
                    maxSum = sum;
                }
            }
        }
        return maxSum;
    }

    // O(n^2) - Ikili dongu (kumulatif toplam)
    public static int maxSubarrayN2(int[] a) {
        int n = a.length;
        int maxSum = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            int sum = 0;
            for (int j = i; j < n; j++) {
                sum += a[j];
                if (sum > maxSum) {
                    maxSum = sum;
                }
            }
        }
        return maxSum;
    }

    public static void main(String[] args) {
        int[] sizes = {100, 500, 1_000, 5_000, 10_000};
        Random rng = new Random(42);

        System.out.println("=== Brute Force Maximum Subarray ===\n");
        System.out.printf("%-8s | %-18s | %-18s | %-10s%n",
                "n", "O(n^3) sure", "O(n^2) sure", "Sonuc");
        System.out.println("-".repeat(62));

        for (int n : sizes) {
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                arr[i] = rng.nextInt(201) - 100;
            }

            // O(n^2)
            long start2 = System.nanoTime();
            int result2 = maxSubarrayN2(arr);
            long time2 = System.nanoTime() - start2;

            // O(n^3) sadece kucuk n icin
            if (n <= 5_000) {
                long start3 = System.nanoTime();
                maxSubarrayN3(arr);
                long time3 = System.nanoTime() - start3;
                System.out.printf("%-8d | %,15d ns | %,15d ns | %d%n",
                        n, time3, time2, result2);
            } else {
                System.out.printf("%-8d | %18s | %,15d ns | %d%n",
                        n, "--- (timeout)", time2, result2);
            }
        }
    }
}
