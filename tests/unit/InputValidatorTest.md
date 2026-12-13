# InputValidatorTest results

[Java test](InputValidatorTest.java) · JUnit 5

## Initial Test

Test copy uses a 25-hour limit.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Valid profile | Study 6.5 h, sleep 8 h, stress 1, no band | Study 6.5 h, sleep 8 h, stress 1, no band | PASS |
| 0 h and 24 h boundaries | Individual zero hours and a 24 h total are allowed | Both accepted | PASS |
| 24.1 h total | Daily-limit error | Accepted | FAIL |
| Stress option 3 | Invalid stress error | Invalid stress error | PASS |
| Blank, missing, text, NaN, Infinity | All rejected | All rejected | PASS |
| −0.1 h or 24.1 h in one habit | Both rejected | Both rejected | PASS |
## Test After Fix

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Valid profile | Study 6.5 h, sleep 8 h, stress 1, no band | Study 6.5 h, sleep 8 h, stress 1, no band | PASS |
| 0 h and 24 h boundaries | Individual zero hours and a 24 h total are allowed | Both accepted | PASS |
| All activities at 0 h | Request at least one activity with time entered | Zero-hour routine rejected | PASS |
| 24.1 h total | Daily-limit error | Daily-limit error | PASS |
| Stress option 3 | Invalid stress error | Invalid stress error | PASS |
| Blank, missing, text, NaN, Infinity | All rejected | All rejected | PASS |
| −0.1 h or 24.1 h in one habit | Both rejected | Both rejected | PASS |

**7 passed after the fix.**
