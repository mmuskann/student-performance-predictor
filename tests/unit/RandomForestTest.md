# RandomForestTest results

[Java test](RandomForestTest.java) · JUnit 5

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| 100 trees | 100 draws, predicts Medium | 100 draws, predicts Medium | PASS |
| Empty data or zero trees | IllegalArgumentException for both | IllegalArgumentException for both | PASS |
| Repeated bootstrap draw | High after 3 draws of the High student | High after 3 draws of the High student | PASS |
| Majority vote | 2–1 → High | 2–1 → High | PASS |
| Tied vote | Medium wins 2-way tie, Low wins 3-way tie | Medium wins 2-way tie, Low wins 3-way tie | PASS |

**5 passed on the working code.**
