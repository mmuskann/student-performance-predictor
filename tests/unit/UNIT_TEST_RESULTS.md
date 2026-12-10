# Unit Testing Results

## NextBandPeers.java

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Java 22.0.2
- Test file: NextBandPeersTest.java
- Specification: Spec C - Find Next-Band Peers

### Objective

Verify the Euclidean distance calculation,
next-band selection, peer filtering, sorting,
tie-breaking and maximum peer limit.

### Test Cases

| Test ID | Method | Scenario | Expected | Actual | Status |
|---|---|---|---|---|---|
| UT-C01 | calculateDistance | Identical habits | 0.0 | 0.0 | PASS |
| UT-C02 | calculateDistance | Different stress levels | 0.0 | 0.0 | PASS |
| UT-C03 | calculateDistance | Different study and sleep hours | 5.0 | 5.0 | PASS |
| UT-C04 | calculateDistance | Different physical activity hours | 2.0 | 2.0 | PASS |
| UT-C05 | nextBand | Low band | Medium | Medium | PASS |
| UT-C06 | nextBand | Medium band | High | High | PASS |
| UT-C07 | nextBand | High band | null | null | PASS |
| UT-C08 | findNextBandPeers | Filtering, sorting and ID tie-breaking | IDs 10, 20, 30 | IDs 10, 20, 30 | PASS |
| UT-C09 | findNextBandPeers | Medium to High | ID 50 | ID 50 | PASS |
| UT-C10 | findNextBandPeers | High-band user | Empty list | Empty list | PASS |
| UT-C11 | findNextBandPeers | No eligible peers | Empty list | Empty list | PASS |
| UT-C12 | findNextBandPeers | 12 eligible students | IDs 1 through 10 | IDs 1 through 10 | PASS |
| UT-C13 | findNextBandPeers | Exactly 10 candidates | 10 students | 10 students | PASS |
| UT-C14 | findNextBandPeers | Original dataset modification | Unchanged | Unchanged | PASS |
| UT-C15 | findNextBandPeers | Empty dataset | Empty list | Empty list | PASS |

### Assertion Method

Objects.equals() compares the expected result
with the actual result. An AssertionError is
thrown when the results do not match.

### Testing Techniques

- Equivalence partitioning
- Boundary value analysis
- Edge case testing
- Regression testing

### Results

- Total tests executed: 15
- Passed: 15
- Failed: 0
- Pass rate: 100%

### Conclusion

All 15 unit tests passed successfully.

The peer selection algorithm correctly identifies
students in the next higher performance band,
sorts them by Euclidean distance, resolves ties
using Student ID, and returns a maximum of ten
students.

Stress level is excluded from the distance
calculation, and the original dataset remains
unchanged.

Full integration with the trained model and
historical dataset is pending.
---

## PerformanceGapAnalysis.java

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Java 22.0.2
- Test file: PerformanceGapAnalysisTest.java
- Specification: Spec D - Performance Gap Analysis

### Objective

Verify that the system correctly calculates the
average habit hours of selected peers and the
difference between peer averages and user hours.

### Test Data

| Habit | User | Peer 1 | Peer 2 |
|---|---|---|---|
| Study | 4 | 5 | 7 |
| Extracurricular | 2 | 1 | 3 |
| Sleep | 7 | 7 | 9 |
| Social | 5 | 2 | 4 |
| Physical activity | 2 | 1 | 3 |

### Test Cases

| Test ID | Scenario | Expected | Actual | Status |
|---|---|---|---|---|
| UT-D01 | Study average | 6.0 | 6.0 | PASS |
| UT-D02 | Extracurricular average | 2.0 | 2.0 | PASS |
| UT-D03 | Sleep average | 8.0 | 8.0 | PASS |
| UT-D04 | Social average | 3.0 | 3.0 | PASS |
| UT-D05 | Physical activity average | 2.0 | 2.0 | PASS |
| UT-D06 | Positive study gap | [4, 6, 2] | [4, 6, 2] | PASS |
| UT-D07 | Zero extracurricular gap | [2, 2, 0] | [2, 2, 0] | PASS |
| UT-D08 | Negative social gap | [5, 3, -2] | [5, 3, -2] | PASS |
| UT-D09 | Sleep gap | [7, 8, 1] | [7, 8, 1] | PASS |
| UT-D10 | Physical activity gap | [2, 2, 0] | [2, 2, 0] | PASS |
| UT-D11 | Number of habits | 5 | 5 | PASS |
| UT-D12 | Single peer average | 5.0 | 5.0 | PASS |
| UT-D13 | Empty peer list | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-D14 | Invalid habit index | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-D15 | Invalid number of habits | IllegalArgumentException | IllegalArgumentException | PASS |

### Assertion Methods

Arrays.equals() verifies arrays containing user
hours, peer averages and calculated gaps.

The equals() method compares individual expected
and actual values.

Exception testing verifies that invalid inputs
produce an IllegalArgumentException.

### Results

- Total tests executed: 15
- Passed: 15
- Failed: 0
- Pass rate: 100%

### Conclusion

All 15 performance gap analysis unit tests passed.
The class correctly calculates averages, positive
gaps, negative gaps and zero gaps.

Invalid inputs are handled through exceptions.

The previous 15 NextBandPeers tests were also
executed again and passed successfully.

---

## Recommendation.java

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Java 22.0.2
- Test file: RecommendationTest.java
- Specification: Spec E - Habit Recommendation

### Objective

Verify that the system generates correct personalized
habit recommendations using the calculated performance
gaps and returns the original recommended plan.

### Test Cases

| Test ID | Scenario | Expected | Actual | Status |
|---|---|---|---|---|
| UT-E01 | Positive study gap | Increase by 2.00 to 6.00 hours | Increase by 2.00 to 6.00 hours | PASS |
| UT-E02 | Positive sleep gap | Increase by 1.00 to 8.00 hours | Increase by 1.00 to 8.00 hours | PASS |
| UT-E03 | Negative social gap | Decrease by 2.00 to 3.00 hours | Decrease by 2.00 to 3.00 hours | PASS |
| UT-E04 | Zero gaps | Excluded from advice | Excluded from advice | PASS |
| UT-E05 | Complete recommendation | Correct text and order | Correct text and order | PASS |
| UT-E06 | Original recommended plan | [6, 2, 8, 3, 2] | [6, 2, 8, 3, 2] | PASS |
| UT-E07 | Modify returned plan | Original data unchanged | Original data unchanged | PASS |
| UT-E08 | All gaps equal zero | No habit changes are needed. | No habit changes are needed. | PASS |
| UT-E09 | Decimal recommendations | Correct two-decimal formatting | Correct two-decimal formatting | PASS |
| UT-E10 | Null gap data | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-E11 | Missing required habit | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-E12 | Invalid gap array | IllegalArgumentException | IllegalArgumentException | PASS |

### Assertion Methods

Objects.equals() compares expected and actual results.

Arrays.equals() verifies the original recommended plan.

String.contains() verifies individual recommendation
messages.

Exception testing verifies that invalid gap data
produces an IllegalArgumentException.

### Results

- Total tests executed: 12
- Passed: 12
- Failed: 0
- Pass rate: 100%

### Conclusion

All 12 recommendation unit tests passed successfully.

The class correctly generates recommendations for
positive and negative gaps, excludes unchanged habits,
formats decimal values, and returns the original plan
without modifying the original gap data.

All 30 previous unit tests were also executed again
and passed successfully.

---

## recommendation-chart.js

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Node.js v26.14.0
- Test file: RecommendationChartTest.js
- Specification: Spec E - Habit Comparison Graph

### Objective

Verify that the comparison graph correctly displays
current habit hours, recommended hours and signed
differences for all five daily habits.

### Test Cases

| Test ID | Scenario | Expected | Actual | Status |
|---|---|---|---|---|
| UT-G01 | Generate graph | SVG opening and closing tags | Present | PASS |
| UT-G02 | Habit categories | All five habits | All five habits | PASS |
| UT-G03 | Comparison bars | 10 bars | 10 bars | PASS |
| UT-G04 | Legend and axis labels | Labels present | Labels present | PASS |
| UT-G05 | Positive gap | +2.00 h | +2.00 h | PASS |
| UT-G06 | Negative gap | -2.00 h | -2.00 h | PASS |
| UT-G07 | Zero gap | 0.00 h | 0.00 h | PASS |
| UT-G08 | Stress level | Excluded | Excluded | PASS |
| UT-G09 | Missing habit | Error | Error | PASS |
| UT-G10 | Invalid numeric value | Error | Error | PASS |
| UT-G11 | Incorrect gap | Error | Error | PASS |
| UT-G12 | Hours outside valid range | Error | Error | PASS |
| UT-G13 | All zero hours | No NaN or Infinity | No NaN or Infinity | PASS |
| UT-G14 | Original data | Unchanged | Unchanged | PASS |

### Assertion Methods

Node.js assert.ok() checks the presence of required
graph elements and labels.

assert.equal() compares expected and actual values.

assert.throws() verifies that invalid graph data
produces an error.

### Execution Command

node tests/unit/RecommendationChartTest.js

### Results

- Total tests executed: 14
- Passed: 14
- Failed: 0
- Pass rate: 100%

### Issues Encountered

The test file was initially created in an incorrect
nested directory. Its location was corrected.

The first execution attempt produced a module-not-found
error. The subsequent execution completed successfully.

### Conclusion

All 14 graph unit tests passed. The graph generator
produces the required bars, habit labels, legend,
and signed differences.

Visual browser testing and backend integration
remain pending.

---

## RecommendationService.java

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Java 22.0.2
- Test file: RecommendationServiceTest.java
- Specifications: C, D and E

### Objective

Verify that the recommendation service correctly
coordinates peer selection, performance gap analysis
and personalized recommendation generation.

Verify that invalid inputs and situations where
recommendations are unavailable are handled correctly.

### Test Cases

| Test ID | Scenario | Expected | Actual | Status |
|---|---|---|---|---|
| UT-S01 | Correct performance bands | Low to Medium | Low to Medium | PASS |
| UT-S02 | Correct peer count | 2 | 2 | PASS |
| UT-S03 | Performance gap data | All five gaps correct | All five gaps correct | PASS |
| UT-S04 | Recommendation output | Correct personalized advice | Correct personalized advice | PASS |
| UT-S05 | Original plan | [6, 2, 8, 3, 1] | [6, 2, 8, 3, 1] | PASS |
| UT-S06 | Medium-band user | High-band recommendation | High-band recommendation | PASS |
| UT-S07 | High-band user | Highest-band message and empty plan | Highest-band message and empty plan | PASS |
| UT-S08 | No eligible peers | No-peers message and empty plan | No-peers message and empty plan | PASS |
| UT-S09 | Null habit data | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S10 | Incorrect number of habits | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S11 | Negative hours | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S12 | Hours above 24 | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S13 | Invalid numeric value | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S14 | Null performance band | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S15 | Null dataset | IllegalArgumentException | IllegalArgumentException | PASS |
| UT-S16 | Unknown performance band | IllegalArgumentException | IllegalArgumentException | PASS |

### Testing Techniques

- Functional testing
- Boundary value testing
- Invalid input testing
- Exception testing
- Regression testing

### Results

- Total tests executed: 16
- Passed: 16
- Failed: 0
- Pass rate: 100%

### Conclusion

All 16 recommendation service tests passed.

The service successfully coordinates the three
recommendation components and returns the expected
performance bands, peer count, gap data,
recommendations and original plan.

High-band users and users without eligible peers
receive appropriate messages instead of invalid
recommendation calculations.

The previous 42 Java unit tests were also executed
again and passed successfully.

Combined daily-hour validation and integration
with the trained Random Forest remain pending.

---

## recommendation-view.js

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Node.js v26.14.0
- Test file: RecommendationViewTest.js
- Specification: Spec E - Recommendation Display

### Objective

Verify that the frontend correctly displays
personalized recommendations, target performance
bands, matched students and comparison graphs.

Verify that unavailable recommendations and
invalid data are handled correctly.

### Test Cases

| Test ID | Scenario | Expected | Actual | Status |
|---|---|---|---|---|
| UT-V01 | Recommendation heading | Correct heading | Correct heading | PASS |
| UT-V02 | Target band | Medium | Medium | PASS |
| UT-V03 | Peer count | 2 students | 2 students | PASS |
| UT-V04 | Recommendation text | Correct advice | Correct advice | PASS |
| UT-V05 | Comparison graph | SVG generated | SVG generated | PASS |
| UT-V06 | High-band user | Message without graph | Message without graph | PASS |
| UT-V07 | No eligible peers | Message without graph | Message without graph | PASS |
| UT-V08 | Repeated display | No duplicate results | No duplicate results | PASS |
| UT-V09 | Clear recommendation | Empty container | Empty container | PASS |
| UT-V10 | Null recommendation data | Error | Error | PASS |
| UT-V11 | Invalid peer count | Error | Error | PASS |
| UT-V12 | Missing recommendation text | Error | Error | PASS |

### Testing Techniques

- Functional testing
- Simulated DOM testing
- Invalid input testing
- Exception testing
- Frontend component testing

### Execution Command

node tests/unit/RecommendationViewTest.js

### Issues Encountered

The initial execution failed because the latest
files had not been downloaded successfully.

After successfully executing git pull --ff-only,
the tests were executed again and all passed.

No source code changes were required.

### Results

- Total tests executed: 12
- Passed: 12
- Failed: 0
- Pass rate: 100%

### Conclusion

All 12 recommendation view tests passed.

The frontend display functions correctly present
recommendation text, target bands, matched students
and comparison graphs using simulated DOM elements.

High-band users and users without eligible peers
receive appropriate messages without a graph.

Actual webpage integration and live prediction
testing remain pending.

---

## Overall Unit Testing Summary

| Class or Module | Executed | Passed | Failed |
|---|---|---|---|
| NextBandPeers | 15 | 15 | 0 |
| PerformanceGapAnalysis | 15 | 15 | 0 |
| Recommendation | 12 | 12 | 0 |
| RecommendationChart | 14 | 14 | 0 |
| RecommendationService | 16 | 16 | 0 |
| RecommendationView | 12 | 12 | 0 |
| Total | 84 | 84 | 0 |

Overall unit test pass rate: 100%.

All 84 implemented unit test cases passed across
the Java and JavaScript test runs.

## Overall Testing Progress

| Testing Category | Executed | Passed | Failed |
|---|---|---|---|
| Java unit testing | 58 | 58 | 0 |
| JavaScript unit testing | 26 | 26 | 0 |
| Component integration testing | 7 | 7 | 0 |
| Manual graph testing | 7 | 7 | 0 |
| Total | 98 | 98 | 0 |

Full system testing and acceptance testing
remain pending.

Full system testing and acceptance testing
remain pending.
