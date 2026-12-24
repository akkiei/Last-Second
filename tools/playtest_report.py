"""Summarize local exports in playtest-data/<device-alias>/*.csv, oldest first."""
import argparse
import csv
from collections import Counter, defaultdict
from pathlib import Path
from statistics import median
import sys


def load(paths):
    seen = {}
    for path in paths:
        with path.open(encoding="utf-8-sig", newline="") as stream:
            for row in csv.DictReader(stream):
                key = row["run_id"], row["round_no"]
                if key in seen:
                    if seen[key] != row:
                        raise ValueError(f"Conflicting duplicate in {path.name}")
                    continue
                seen[key] = row
                yield f'{path.parent.name}/P{row["player"]}', row


def stats(rows):
    counts = Counter(row["outcome"] for _, row in rows)
    attempts = len(rows) - counts["EXIT"]
    errors = [abs(int(r["remaining_us"])) / 1000 for _, r in rows if r["remaining_us"]]
    def pct(n):
        return round(100 * n / attempts, 1) if attempts else ""
    return [
        len({player for player, _ in rows}), attempts, counts["EXIT"],
        pct(counts["LATE"] + counts["TIMEOUT"]),
        pct(counts["PERFECT"] + counts["AMAZING"] + counts["GOOD"]),
        counts["EARLY"], counts["LATE"], counts["TIMEOUT"], counts["PERFECT"],
        round(median(errors), 2) if errors else "",
        sum(int(r["restarts"]) for _, r in rows)
    ]


def summarize(paths, by_round=False):
    groups = defaultdict(list)
    encounters = Counter()
    for player, row in load(paths):
        key = row["build"], row["challenge"], row["tier"]
        if by_round:
            key += (int(row["round_no"]),)
        encounters[player, key] += int(row["outcome"] != "EXIT")
        stages = ["all"]
        if row["outcome"] != "EXIT":
            stages.append("first3" if encounters[player, key] <= 3 else "later")
        for scope in ("pooled", player):
            for stage in stages:
                groups[(*key, scope, stage)].append((player, row))
    for key, rows in sorted(groups.items()):
        yield [*key, *stats(rows)]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("exports", nargs="+", type=Path)
    parser.add_argument("--by-round", action="store_true")
    args = parser.parse_args()
    writer = csv.writer(sys.stdout)
    writer.writerow(["build", "challenge", "tier"] + (["round"] if args.by_round else []) +
                    ["scope", "stage", "players", "attempts", "exits", "loss_pct", "good_plus_pct",
                     "too_early", "late", "timeouts", "perfect", "median_abs_error_ms", "restarts"])
    writer.writerows(summarize(args.exports, args.by_round))
