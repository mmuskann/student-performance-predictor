# RecommendationTest results

[Java test](RecommendationTest.java) · JUnit 5

Habit order: study, extracurricular, sleep, social, physical activity.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Study advice | +2 h to 6 h | +2 h to 6 h | PASS |
| Sleep advice | +1 h to 8 h | +1 h to 8 h | PASS |
| Social advice | −2 h to 3 h | −2 h to 3 h | PASS |
| Zero gaps | No extracurricular or activity advice | No extracurricular or activity advice | PASS |
| Full advice | Study up, sleep up, social down | Study up, sleep up, social down | PASS |
| Original plan | [6, 2, 8, 3, 2] | [6, 2, 8, 3, 2] | PASS |
| Edit returned plan | Original study target stays 6 h | Original study target stays 6 h | PASS |
| All gaps are zero | No changes needed | No changes needed | PASS |
| Fractional hours | Extra +0.25 h to 2.25, activity −0.50 h to 1.50 | Extra +0.25 h to 2.25, activity −0.50 h to 1.50 | PASS |
| Null gaps | IllegalArgumentException | IllegalArgumentException | PASS |
| Missing study gap | IllegalArgumentException | IllegalArgumentException | PASS |
| Two-value gap | IllegalArgumentException | IllegalArgumentException | PASS |

**12 passed on the working code.**
