import csv
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from playtest_report import summarize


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
