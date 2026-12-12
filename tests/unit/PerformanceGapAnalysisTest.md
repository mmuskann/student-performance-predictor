# PerformanceGapAnalysisTest results

[Java test](PerformanceGapAnalysisTest.java) · JUnit 5

## Test copy

Test copy subtracts peer hours from current hours.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| UT-D01 Study average | 6 h | 6 h | PASS |
| UT-D02 Extracurricular average | 2 h | 2 h | PASS |
| UT-D03 Sleep average | 8 h | 8 h | PASS |
| UT-D04 Social average | 3 h | 3 h | PASS |
| UT-D05 Physical activity average | 2 h | 2 h | PASS |
| UT-D06 Study gap | 4 h → 6 h (+2 h) | 4 h → 6 h (−2 h) | FAIL |
| UT-D07 Extracurricular gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| UT-D08 Social gap | 5 h → 3 h (−2 h) | 5 h → 3 h (+2 h) | FAIL |
| UT-D09 Sleep gap | 7 h → 8 h (+1 h) | 7 h → 8 h (−1 h) | FAIL |
| UT-D10 Physical activity gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| UT-D11 Gap count | 5 | 5 | PASS |
| UT-D12 One peer | Study average 5 h | Study average 5 h | PASS |
| UT-D13 Empty peers | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-D14 Habit index 5 | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-D15 Two habit inputs | IllegalArgumentException | IllegalArgumentException | PASS |
## Working code

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| UT-D01 Study average | 6 h | 6 h | PASS |
| UT-D02 Extracurricular average | 2 h | 2 h | PASS |
| UT-D03 Sleep average | 8 h | 8 h | PASS |
| UT-D04 Social average | 3 h | 3 h | PASS |
| UT-D05 Physical activity average | 2 h | 2 h | PASS |
| UT-D06 Study gap | 4 h → 6 h (+2 h) | 4 h → 6 h (+2 h) | PASS |
| UT-D07 Extracurricular gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| UT-D08 Social gap | 5 h → 3 h (−2 h) | 5 h → 3 h (−2 h) | PASS |
| UT-D09 Sleep gap | 7 h → 8 h (+1 h) | 7 h → 8 h (+1 h) | PASS |
| UT-D10 Physical activity gap | 2 h → 2 h (0 h) | 2 h → 2 h (0 h) | PASS |
| UT-D11 Gap count | 5 | 5 | PASS |
| UT-D12 One peer | Study average 5 h | Study average 5 h | PASS |
| UT-D13 Empty peers | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-D14 Habit index 5 | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-D15 Two habit inputs | IllegalArgumentException | IllegalArgumentException | PASS |

**15 passed on the working code.**
