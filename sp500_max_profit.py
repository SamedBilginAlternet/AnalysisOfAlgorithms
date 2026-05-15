"""S&P 500 gunluk getirileri uzerinde maksimum alt dizi (en karli pencere)."""
from __future__ import annotations

import csv
import sys
import time
from pathlib import Path

from max_subarray import brute_n2, brute_n3, kadane

DATA_PATH = Path(__file__).parent / "data" / "sp500_fred.csv"


def load_series(path: Path) -> list[tuple[str, float]]:
    """FRED CSV'sini oku, tatil gunlerini (bos SP500) atla."""
    series: list[tuple[str, float]] = []
    with path.open() as f:
        reader = csv.reader(f)
        next(reader)  # basligi atla
        for row in reader:
            if len(row) < 2 or not row[1]:
                continue
            series.append((row[0], float(row[1])))
    return series


def daily_changes(series: list[tuple[str, float]]) -> list[int]:
    """Gunluk fiyat farklarini 1/100 puan cinsinden tamsayiya cevir."""
    out: list[int] = []
    for i in range(1, len(series)):
        diff = series[i][1] - series[i - 1][1]
        out.append(round(diff * 100))
    return out


def timed(fn, *args):
    t0 = time.perf_counter()
    res = fn(*args)
    return res, time.perf_counter() - t0


def main() -> None:
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else DATA_PATH
    series = load_series(path)
    diff = daily_changes(series)
    n = len(diff)

    print("=== S&P 500 Gunluk Getiri Uzerinde Maksimum Alt Dizi ===\n")
    print(f"Veri kaynagi : FRED, seri ID SP500")
    print(f"Donem        : {series[0][0]} -> {series[-1][0]}")
    print(f"Islem gunu   : {len(series)}")
    print(f"Gunluk fark  : n = {n} (tamsayi, 1/100 puan)\n")

    (s1, i1, j1, ops1), t1 = timed(brute_n3, diff)
    (s2, i2, j2, ops2), t2 = timed(brute_n2, diff)
    (s3, i3, j3, ops3), t3 = timed(kadane, diff)

    assert s1 == s2 == s3, f"sonuc tutarsiz: {s1} {s2} {s3}"
    assert (i1, j1) == (i2, j2) == (i3, j3), "pencere tutarsiz"

    print("--- Algoritma Karsilastirmasi ---")
    header = f"{'Algoritma':<22} | {'Sure (s)':>10} | {'Temel islem':>18} | {'MaxSum':>10}"
    print(header)
    print("-" * len(header))
    print(f"{'Kaba Kuvvet O(n^3)':<22} | {t1:>10.4f} | {ops1:>18,} | {s1:>10}")
    print(f"{'Iyilestirilmis O(n^2)':<22} | {t2:>10.4f} | {ops2:>18,} | {s2:>10}")
    print(f"{'Kadane O(n)':<22} | {t3:>10.6f} | {ops3:>18,} | {s3:>10}")

    # diff[k] = close[k+1] - close[k] iliskisinden: alim = series[i], satim = series[j+1]
    buy_date, buy_price = series[i3]
    sell_date, sell_price = series[j3 + 1]
    profit = sell_price - buy_price
    days = j3 - i3 + 1

    print()
    print("--- En Karli Alim-Satim Penceresi ---")
    print(f"Alim   : {buy_date} @ {buy_price:.2f}")
    print(f"Satis  : {sell_date} @ {sell_price:.2f}")
    print(f"Kazanc : {profit:.2f} puan ({100.0 * profit / buy_price:.2f}%)")
    print(f"Sure   : {days} islem gunu")


if __name__ == "__main__":
    main()
