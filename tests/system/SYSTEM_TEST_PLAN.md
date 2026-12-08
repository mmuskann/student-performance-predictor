# System Testing Plan

## Objective

Verify that the complete Student Performance
Predictor application works correctly when all
components are integrated.

## Testing Scope

- Student input validation
- Random Forest GPA band prediction
- Next-band peer selection
- Performance gap analysis
- Personalized recommendations
- Comparison bar graph
- Error handling
- System reliability
- Response time

## Preconditions

- The trained Random Forest model is available.
- The frontend is connected to the Java backend.
- The cleaned historical dataset is available.
- The team's existing GPA classification rules
  are preserved.

## System Test Cases

| ID | Test Case | Expected Result | Status |
|---|---|---|---|
| ST-01 | Valid student inputs | Predicted GPA band displayed | Pending |
| ST-02 | Low-band prediction | Medium-band peers selected | Pending |
| ST-03 | Medium-band prediction | High-band peers selected | Pending |
| ST-04 | High-band prediction | Highest-band message displayed | Pending |
| ST-05 | More than ten eligible peers | Ten closest peers selected | Pending |
| ST-06 | Fewer than ten eligible peers | All available eligible peers selected | Pending |
| ST-07 | No eligible peers | Appropriate message displayed | Pending |
| ST-08 | Performance gap calculation | Correct differences calculated | Pending |
| ST-09 | Personalized recommendations | Correct habit adjustments displayed | Pending |
| ST-10 | Comparison graph | Current and recommended habits displayed | Pending |
| ST-11 | Negative activity hours | Input rejected | Pending |
| ST-12 | Individual activity exceeds 24 hours | Input rejected | Pending |
| ST-13 | Combined hours exceed 24 | Input rejected | Pending |
| ST-14 | Missing required input | Input rejected | Pending |
| ST-15 | Exactly 24 combined hours | Valid submission accepted | Pending |
| ST-16 | Decimal activity hours | Valid submission accepted | Pending |
| ST-17 | Stress level input | Stress supplied to prediction model | Pending |
| ST-18 | Repeated submissions | Results replaced without duplication | Pending |
| ST-19 | Backend unavailable | Appropriate error displayed | Pending |
| ST-20 | Backend recovery | Valid submission succeeds after recovery | Pending |
| ST-21 | Model accuracy | At least 80% accuracy on required held-out test data | Pending |
| ST-22 | Response time | At least 95 of 100 valid requests complete within 5 seconds | Pending |
| ST-23 | System reliability | 100 consecutive valid submissions complete successfully | Pending |

## Testing Status

Total planned system tests: 23

Executed: 0

Passed: 0

Failed: 0

Pending: 23

## Current Dependencies

Full system testing requires the actual trained
Random Forest model and production integration
between the frontend and backend.

Previous unit, component, and browser preview
tests do not replace full system testing.

Actual results will be recorded in
SYSTEM_TEST_RESULTS.md after execution.
