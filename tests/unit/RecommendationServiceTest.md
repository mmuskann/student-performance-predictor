# RecommendationServiceTest results

[Java test](RecommendationServiceTest.java) · JUnit 5

Habit order: study, extracurricular, sleep, social, physical activity.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| UT-S01 Prediction and target | Low → Medium | Low → Medium | PASS |
| UT-S02 Peer count | 2 | 2 | PASS |
| UT-S03 Habit gaps | [+2, 0, +1, −2, −1] h | [+2, 0, +1, −2, −1] h | PASS |
| UT-S04 Advice | Study +2, sleep +1, social −2, activity −1 h | Study +2, sleep +1, social −2, activity −1 h | PASS |
| UT-S05 Original plan | [6, 2, 8, 3, 1] | [6, 2, 8, 3, 1] | PASS |
| UT-S06 Medium case | High target, 1 peer, plan [6, 2, 8, 3, 2] | High target, 1 peer, plan [6, 2, 8, 3, 2] | PASS |
| UT-S07 Already High | Highest-band message, no next-band data | Highest-band message, no next-band data | PASS |
| UT-S08 No peers | Medium target, no plan, no-peers message | Medium target, no plan, no-peers message | PASS |
| UT-S09 Null habits | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S10 Two habits | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S11 −1 h | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S12 25 h | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S13 NaN | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S14 Missing band | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S15 Missing dataset | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S16 Unknown band | IllegalArgumentException | IllegalArgumentException | PASS |

**16 passed on the working code.**
