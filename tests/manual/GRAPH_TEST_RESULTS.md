# Manual Graph Testing Results

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS
- Browser: Comet
- Module: recommendation-chart.js
- Specification: Spec E - Habit Comparison Graph

## Objective

Verify that the recommendation graph renders
correctly in a browser using sample habit data.

## Test Data

| Habit | Current | Recommended | Gap |
|---|---|---|---|
| Study | 4 | 6 | +2 |
| Extracurricular | 2 | 2 | 0 |
| Sleep | 7 | 8 | +1 |
| Social | 5 | 3 | -2 |
| Physical activity | 2 | 2 | 0 |

## Manual Test Cases

| Test ID | Expected Result | Actual Result | Status |
|---|---|---|---|
| MT-G01 | All five habits displayed | All five displayed | PASS |
| MT-G02 | Two bars per habit | Ten bars displayed | PASS |
| MT-G03 | Correct numerical values | All values correct | PASS |
| MT-G04 | Positive gaps in green | Green | PASS |
| MT-G05 | Negative gaps in red | Red | PASS |
| MT-G06 | Zero gaps displayed | 0.00 h | PASS |
| MT-G07 | Readable labels | No visible overlapping at tested window size | PASS |

## Results

- Manual checks executed: 7
- Passed: 7
- Failed: 0
- Pass rate: 100%

## Conclusion

The comparison graph rendered successfully in
the browser. All seven visual checks passed.

The graph correctly displays current hours,
recommended hours and the differences between
them.

This test used sample data rather than a live
Random Forest prediction. Full backend integration
and system testing remain pending.
