# RecommendationServiceTest results

[Java test](RecommendationServiceTest.java) · JUnit 5

Habit order: study, extracurricular, sleep, social, physical activity.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Prediction and target | Low → Medium | Low → Medium | PASS |
| Peer count | 2 | 2 | PASS |
| Habit gaps | [+2, 0, +1, −2, −1] h | [+2, 0, +1, −2, −1] h | PASS |
| Advice | Study +2, sleep +1, social −2, activity −1 h | Study +2, sleep +1, social −2, activity −1 h | PASS |
| Original plan | [6, 2, 8, 3, 1] | [6, 2, 8, 3, 1] | PASS |
| Medium case | High target, 1 peer, plan [6, 2, 8, 3, 2] | High target, 1 peer, plan [6, 2, 8, 3, 2] | PASS |
| Already High | Highest-band message, no next-band data | Highest-band message, no next-band data | PASS |
| No peers | Medium target, no plan, no-peers message | Medium target, no plan, no-peers message | PASS |
| Null habits | IllegalArgumentException | IllegalArgumentException | PASS |
| Two habits | IllegalArgumentException | IllegalArgumentException | PASS |
| −1 h | IllegalArgumentException | IllegalArgumentException | PASS |
| 25 h | IllegalArgumentException | IllegalArgumentException | PASS |
| NaN | IllegalArgumentException | IllegalArgumentException | PASS |
| Missing band | IllegalArgumentException | IllegalArgumentException | PASS |
| Missing dataset | IllegalArgumentException | IllegalArgumentException | PASS |
| Unknown band | IllegalArgumentException | IllegalArgumentException | PASS |

**16 passed on the working code.**
