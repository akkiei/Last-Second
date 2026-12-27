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
                player = f'{path.parent.name}/P{row["player"]}'
                key = player, row["run_id"], row["round_no"]
                flags = set(filter(None, row.pop("events", "").split("|")))
                previous, events = seen.setdefault(key, (row, set()))
                if previous != row:
                    raise ValueError(f"Conflicting duplicate in {path.name}")
                events.update(flags)
    for (player, _, _), (row, events) in seen.items():
        yield player, dict(row, events=events)


EVENTS = "ELIGIBLE ADS_OFF OFFER OPT_IN IMPRESSION DISMISSED SHOW_FAILED EARNED RESUMED PLAY_AGAIN".split()


def summarize_offers(paths):
    groups = defaultdict(Counter)
    for player, row in load(paths):
        if not row["events"]:
            continue
        for scope in ("pooled", player):
            counts = groups[row["build"], scope]
            counts.update(row["events"])
            if "ELIGIBLE" in row["events"] and "OFFER" not in row["events"]:
                counts["NO_OFFER_OBSERVED"] += 1
    for key, counts in sorted(groups.items()):
        yield [*key, *(counts[event] for event in EVENTS), counts["NO_OFFER_OBSERVED"]]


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


def summarize_runs(paths):
    """Count observed runs and return play, without assuming missing rows mean a loss."""
    groups = defaultdict(lambda: defaultdict(list))
    for player, row in load(paths):
        for scope in ("pooled", player):
            groups[row["build"], scope][player, row["run_id"]].append(row)
    for (build, scope), runs in sorted(groups.items()):
        days = defaultdict(set)
        per_day = Counter()
        losses = exits = continued = partial = 0
        lengths = []
        for (player, _), rows in runs.items():
            rows.sort(key=lambda r: int(r["round_no"]))
            if any(int(row["round_no"]) != i for i, row in enumerate(rows, 1)):
                partial += 1
                continue
            day = rows[0]["day"]
            days[player].add(day)
            per_day[player, day] += 1
            continued += any(row["challenge"].startswith("CONTINUED_") for row in rows)
            if rows[-1]["outcome"] == "EXIT":
                exits += 1
            elif int(rows[-1]["lives_after"]) == 0:
                losses += 1
                lengths.append(len(rows))
            else:
                partial += 1
        yield [build, scope, len(days), sum(len(d) > 1 for d in days.values()),
               sum(per_day.values()), sum(n > 1 for n in per_day.values()),
               losses, exits, partial, continued, median(lengths) if lengths else ""]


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
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--by-round", action="store_true")
    mode.add_argument("--offers", action="store_true", help="Count recorded Classic ad and replay events")
    mode.add_argument("--runs", action="store_true", help="Report repeat play and observed continues")
    args = parser.parse_args()
    writer = csv.writer(sys.stdout)
    if args.offers:
        writer.writerow(["build", "scope", *(event.lower() for event in EVENTS), "no_offer_observed"])
        writer.writerows(summarize_offers(args.exports))
        sys.exit(0)
    if args.runs:
        writer.writerow(["build", "scope", "players", "multi_day_players", "runs_started",
                         "days_with_replays", "game_overs", "exits", "incomplete_runs",
                         "continued_runs", "median_rounds_to_game_over"])
        writer.writerows(summarize_runs(args.exports))
        sys.exit(0)
    writer.writerow(["build", "challenge", "tier"] + (["round"] if args.by_round else []) +
                    ["scope", "stage", "players", "attempts", "exits", "loss_pct", "good_plus_pct",
                     "too_early", "late", "timeouts", "perfect", "median_abs_error_ms", "restarts"])
    writer.writerows(summarize(args.exports, args.by_round))
