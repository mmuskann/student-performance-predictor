"""Run from the project root with Python and NumPy."""
import csv
import numpy as np

random = np.random.RandomState(42)
matched = 0
total = 0
with open("code/model/data/student_lifestyle_dataset.csv", newline="") as source:
    rows = csv.reader(source)
    next(rows)
    for row in rows:
        study = round(random.uniform(5, 10), 1)
        extra = round(random.uniform(0, 4), 1)
        sleep = round(random.uniform(5, 10), 1)
        remaining = 24 - study - extra - sleep
        social = round(random.uniform(0, min(6, remaining)), 1)
        physical = round(remaining - social, 1)
        random.normal()  # One extra draw between students in this sequence.
        expected = [study, extra, sleep, social, physical]
        recorded = [float(value) for value in row[1:6]]
        if recorded == expected:
            matched += 1
        total += 1
print(f"All five habits match the generated sequence in {matched} of {total} rows.")
