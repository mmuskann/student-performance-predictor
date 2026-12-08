# Unit Testing Results

## NextBandPeers.java

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS, Java 22.0.2
- Test file: NextBandPeersTest.java
- Specification: Spec C - Find Next-Band Peers

### Objective

Verify that the Euclidean distance calculation and
next-band selection methods produce correct results.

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

### Assertion Method

The expected result is compared with the actual
result using Objects.equals(). An AssertionError
is thrown if the values do not match.

### Results

- Total tests executed: 7
- Passed: 7
- Failed: 0
- Pass rate: 100%

### Conclusion

All seven unit tests passed. The distance calculation
and next-band selection methods worked as expected.
Stress level was correctly excluded from the distance
calculation.

Testing of the complete top-ten peer selection
algorithm is pending.
