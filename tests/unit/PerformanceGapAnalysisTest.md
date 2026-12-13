# PerformanceGapAnalysisTest results

[Java test](PerformanceGapAnalysisTest.java) · JUnit 5

## Initial Test

Test copy subtracts peer hours from current hours.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Study average | 6 h | 6 h | PASS |
| Extracurricular average | 2 h | 2 h | PASS |
| Sleep average | 8 h | 8 h | PASS |
| Social average | 3 h | 3 h | PASS |
| Physical activity average | 2 h | 2 h | PASS |
| Study gap | 4 h → 6 h (+2 h) | 4 h → 6 h (−2 h) | FAIL |
| Extracurricular gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| Social gap | 5 h → 3 h (−2 h) | 5 h → 3 h (+2 h) | FAIL |
| Sleep gap | 7 h → 8 h (+1 h) | 7 h → 8 h (−1 h) | FAIL |
| Physical activity gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| Gap count | 5 | 5 | PASS |
| One peer | Study average 5 h | Study average 5 h | PASS |
| Empty peers | IllegalArgumentException | IllegalArgumentException | PASS |
| Habit index 5 | IllegalArgumentException | IllegalArgumentException | PASS |
| Two habit inputs | IllegalArgumentException | IllegalArgumentException | PASS |
## Test After Fix

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Study average | 6 h | 6 h | PASS |
| Extracurricular average | 2 h | 2 h | PASS |
| Sleep average | 8 h | 8 h | PASS |
| Social average | 3 h | 3 h | PASS |
| Physical activity average | 2 h | 2 h | PASS |
| Study gap | 4 h → 6 h (+2 h) | 4 h → 6 h (+2 h) | PASS |
| Extracurricular gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| Social gap | 5 h → 3 h (−2 h) | 5 h → 3 h (−2 h) | PASS |
| Sleep gap | 7 h → 8 h (+1 h) | 7 h → 8 h (+1 h) | PASS |
| Physical activity gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| Gap count | 5 | 5 | PASS |
| One peer | Study average 5 h | Study average 5 h | PASS |
| Empty peers | IllegalArgumentException | IllegalArgumentException | PASS |
| Habit index 5 | IllegalArgumentException | IllegalArgumentException | PASS |
| Two habit inputs | IllegalArgumentException | IllegalArgumentException | PASS |

**15 passed after the fix.**
