"""Maksimum alt dizi toplam problemi - uc algoritma."""
from __future__ import annotations


def brute_n3(a: list[int]) -> tuple[int, int, int, int]:
    """O(n^3) kaba kuvvet. (maxSum, i, j, basic_ops) doner."""
    n = len(a)
    max_sum = a[0]
    best_i = best_j = 0
    ops = 0
    for i in range(n):
        for j in range(i, n):
            s = 0
            for k in range(i, j + 1):
                s += a[k]
                ops += 1
            if s > max_sum:
                max_sum = s
                best_i, best_j = i, j
    return max_sum, best_i, best_j, ops


def brute_n2(a: list[int]) -> tuple[int, int, int, int]:
    """O(n^2) kumulatif toplam ile iyilestirilmis kaba kuvvet."""
    n = len(a)
    max_sum = a[0]
    best_i = best_j = 0
    ops = 0
    for i in range(n):
        s = 0
        for j in range(i, n):
            s += a[j]
            ops += 1
            if s > max_sum:
                max_sum = s
                best_i, best_j = i, j
    return max_sum, best_i, best_j, ops


def kadane(a: list[int]) -> tuple[int, int, int, int]:
    """O(n) Kadane algoritmasi - pencerenin baslangic/bitisini de izler."""
    n = len(a)
    max_end_here = a[0]
    max_so_far = a[0]
    start_here = 0
    best_i = best_j = 0
    ops = 0
    for i in range(1, n):
        if a[i] > max_end_here + a[i]:
            max_end_here = a[i]
            start_here = i
        else:
            max_end_here = max_end_here + a[i]
        ops += 1
        if max_end_here > max_so_far:
            max_so_far = max_end_here
            best_i, best_j = start_here, i
    return max_so_far, best_i, best_j, ops
