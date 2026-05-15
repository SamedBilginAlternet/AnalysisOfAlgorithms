"""Rastgele girdiyle uc algoritmanin calisma suresini olcer."""
from __future__ import annotations

import random
import time

from max_subarray import brute_n2, brute_n3, kadane

SIZES_N3 = [100, 500, 1000, 2000, 5000]
SIZES_N2 = [100, 500, 1000, 5000, 10_000, 50_000]
SIZES_KADANE = [100, 1000, 10_000, 100_000, 1_000_000]


def gen(n: int, seed: int = 42) -> list[int]:
    rng = random.Random(seed)
    return [rng.randint(-100, 100) for _ in range(n)]


def median_runtime(fn, arr, repeats: int) -> float:
    times: list[float] = []
    for _ in range(repeats):
        t0 = time.perf_counter()
        fn(arr)
        times.append(time.perf_counter() - t0)
    times.sort()
    return times[len(times) // 2]


def main() -> None:
    print(f"{'n':>10} | {'O(n^3) (s)':>14} | {'O(n^2) (s)':>14} | {'Kadane (s)':>14}")
    print("-" * 64)

    # tum sizes birlesimi sirali
    all_sizes = sorted(set(SIZES_N3) | set(SIZES_N2) | set(SIZES_KADANE))
    for n in all_sizes:
        arr = gen(n)
        t3 = median_runtime(brute_n3, arr, 1) if n in SIZES_N3 else None
        t2 = median_runtime(brute_n2, arr, 3) if n in SIZES_N2 else None
        tk = median_runtime(kadane, arr, 5) if n in SIZES_KADANE else None

        def fmt(t):
            return f"{t:.5f}" if t is not None else "---"

        print(f"{n:>10,} | {fmt(t3):>14} | {fmt(t2):>14} | {fmt(tk):>14}")


if __name__ == "__main__":
    main()
