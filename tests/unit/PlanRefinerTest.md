# PlanRefinerTest results

[Java test](PlanRefinerTest.java) · JUnit 5

Habit order: study, extracurricular, sleep, social, physical activity.

## Test copy

Test copy allows plans totaling 24.01 h.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Daily limit | 24 h valid, 25 h invalid | 24 h valid, 25 h invalid | PASS |
| Zero-hour habit | Valid | Valid | PASS |
| Tied adjustments | [7, 2, 7.75, 3, 3], adjustment 0.25 | [7, 2, 7.75, 3, 3], adjustment 0.25 | PASS |
| Edit input after copying | Original adjustment stays 2.4495 | Original adjustment stays 2.4495 | PASS |
| Edit returned plan | Stored study time stays 7.5 h | Stored study time stays 7.5 h | PASS |
| Smaller plan reaches target | [7.5, 2, 7.5, 3, 4], adjustment 0.7071 | [7.5, 2, 7.5, 3, 4], adjustment 0.7071 | PASS |
| Later peer | [9, 2, 7, 3, 3], user stress kept | [9, 2, 7, 3, 3], user stress kept | PASS |
| Generate combinations | 25 plans, including [7.5, 2, 7.5, 3, 4] | 25 plans, including [7.5, 2, 7.5, 3, 4] | PASS |
| Original adjustment | Approximately 2.4495 | Approximately 2.4495 | PASS |
| Pass sleep hours to model | [7, 2, 7.5, 3, 4], adjustment 0.5 | [7, 2, 7.5, 3, 4], adjustment 0.5 | PASS |
| Rounded plan misses hour limit or band | No plan in either case | Returned a 24.01 h plan | FAIL |
| Same-sized adjustment | No refined plan | No refined plan | PASS |
| Target never reached | No plan | No plan | PASS |
## Working code

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Daily limit | 24 h valid, 25 h invalid | 24 h valid, 25 h invalid | PASS |
| Zero-hour habit | Valid | Valid | PASS |
| Tied adjustments | [7, 2, 7.75, 3, 3], adjustment 0.25 | [7, 2, 7.75, 3, 3], adjustment 0.25 | PASS |
| Edit input after copying | Original adjustment stays 2.4495 | Original adjustment stays 2.4495 | PASS |
| Edit returned plan | Stored study time stays 7.5 h | Stored study time stays 7.5 h | PASS |
| Smaller plan reaches target | [7.5, 2, 7.5, 3, 4], adjustment 0.7071 | [7.5, 2, 7.5, 3, 4], adjustment 0.7071 | PASS |
| Later peer | [9, 2, 7, 3, 3], user stress kept | [9, 2, 7, 3, 3], user stress kept | PASS |
| Generate combinations | 25 plans, including [7.5, 2, 7.5, 3, 4] | 25 plans, including [7.5, 2, 7.5, 3, 4] | PASS |
| Original adjustment | Approximately 2.4495 | Approximately 2.4495 | PASS |
| Pass sleep hours to model | [7, 2, 7.5, 3, 4], adjustment 0.5 | [7, 2, 7.5, 3, 4], adjustment 0.5 | PASS |
| Rounded plan misses hour limit or band | No plan in either case | No plan in either case | PASS |
| Same-sized adjustment | No refined plan | No refined plan | PASS |
| Target never reached | No plan | No plan | PASS |

**13 passed on the working code.**
