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
