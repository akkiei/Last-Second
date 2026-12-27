import csv
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from playtest_report import summarize, summarize_runs, summarize_offers


class ReportTest(unittest.TestCase):
    def test_repeated_exports_distinct_testers_and_learning(self):
        with TemporaryDirectory() as root:
            paths = []
            for alias in ("alpha", "beta"):
                path = Path(root) / alias / "sample.csv"
                path.parent.mkdir()
                with path.open("w", newline="") as f:
                    writer = csv.writer(f)
                    writer.writerow("build player run_id round_no challenge tier outcome remaining_us restarts".split())
                    for i, outcome in enumerate(["EXIT", "TIMEOUT", "LATE", "EARLY", "GOOD"]):
                        error = ["", "", -20000, 2000000, 150000][i]
                        writer.writerow(["0.9", 1, alias, i + 1, "PLAIN", "STANDARD", outcome, error, 0])
                paths.append(path)
            groups = {tuple(row[3:5]): row[5:] for row in summarize(paths + paths)}
            self.assertEqual(groups["pooled", "all"][:5], [2, 8, 2, 50.0, 25.0])
            self.assertEqual(groups["alpha/P1", "first3"][1], 3)
            self.assertEqual(groups["pooled", "later"][:5], [2, 2, 0, 0.0, 100.0])
            self.assertEqual(len(list(summarize(paths, True))), 27)

    def test_run_counts_with_overlapping_exports_and_a_continue(self):
        with TemporaryDirectory() as root:
            path = Path(root) / "history.csv"
            path.write_text(
                "build,player,run_id,round_no,day,challenge,outcome,lives_after\n"
                "0.14,1,a,1,2026-12-24,PLAIN,LATE,0\n"
                "0.14,1,a,2,2026-12-24,CONTINUED_PLAIN,TIMEOUT,0\n"
                "0.14,1,b,1,2026-12-24,PLAIN,EXIT,3\n"
                "0.14,1,c,1,2026-12-25,PLAIN,GOOD,3\n"
                "0.14,2,d,9,2026-12-25,BLACKOUT,TIMEOUT,0\n"
            )
            pooled = next(row for row in summarize_runs([path, path]) if row[1] == "pooled")
            self.assertEqual(pooled[2:], [1, 1, 3, 1, 1, 1, 2, 1, 2])


    def test_offer_updates_do_not_duplicate_rounds_or_mix_devices(self):
        with TemporaryDirectory() as root:
            first, later = [Path(root) / name for name in ("first.csv", "later.csv")]
            header = "build,player,run_id,round_no,events\n"
            first.write_text(header + "0.15,1,a,6,ELIGIBLE|OFFER\n")
            later.write_text(header +
                "0.15,1,a,6,ELIGIBLE|OFFER|OPT_IN|IMPRESSION|EARNED|DISMISSED|RESUMED\n"
                "0.15,1,a,7,PLAY_AGAIN\n"
                "0.15,1,b,8,ELIGIBLE\n"
                "0.15,2,c,9,ELIGIBLE|OFFER|OPT_IN|SHOW_FAILED\n")
            other = Path(root) / "device2" / "export.csv"
            other.parent.mkdir()
            other.write_text(header + "0.15,1,a,6,ADS_OFF\n")
            reports = list(summarize_offers([later, first, other, later]))
            pooled = next(row for row in reports if row[1] == "pooled")
            self.assertEqual(pooled[2:], [3, 1, 2, 2, 1, 1, 1, 1, 1, 1, 1])
            self.assertEqual(len(reports), 4)
