# DecisionTreeTest results

[Java test](DecisionTreeTest.java) · JUnit 5

## Test copy

The test copy sends values on the threshold to the right branch.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Threshold = 5 h | 5 h → Low, 5.01 h → High | 5 h → High | FAIL |
| Best split | 4 and 5 h → Low, 5.5 and 8 h → High | 5 h → High | FAIL |
| Depth or group limit | No split, predicts Low | No split, predicts Low | PASS |
| Majority and tie | 2–1 → High, tie → Low | 2–1 → High, tie → Low | PASS |
| Low-only training | Low | Low | PASS |
## Working code

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Threshold = 5 h | 5 h → Low, 5.01 h → High | 5 h → Low, 5.01 h → High | PASS |
| Best split | 4 and 5 h → Low, 5.5 and 8 h → High | 4 and 5 h → Low, 5.5 and 8 h → High | PASS |
| Depth or group limit | No split, predicts Low | No split, predicts Low | PASS |
| Majority and tie | 2–1 → High, tie → Low | 2–1 → High, tie → Low | PASS |
| Low-only training | Low | Low | PASS |

**5 passed on the working code.**
