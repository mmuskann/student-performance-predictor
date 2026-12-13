# NextBandPeersTest results

[Java test](NextBandPeersTest.java) · JUnit 5

## Initial Test

Test copy caps the list at nine peers.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Identical habits | Distance 0 | Distance 0 | PASS |
| Stress only differs | Distance 0 | Distance 0 | PASS |
| Two habits differ | Distance 5 | Distance 5 | PASS |
| Physical activity differs | Distance 2 | Distance 2 | PASS |
| Low target | Medium | Medium | PASS |
| Medium target | High | High | PASS |
| High target | No target | No target | PASS |
| Peer order | IDs 10, 20, 30 | IDs 10, 20, 30 | PASS |
| Medium peer selection | ID 50 only | ID 50 only | PASS |
| Already High | No peers | No peers | PASS |
| No eligible peers | No peers | No peers | PASS |
| Top ten peers | IDs 1–10 | IDs 1–9 | FAIL |
| Ten eligible peers | 10 returned | 9 returned | FAIL |
| Original list | Order and contents unchanged | Order and contents unchanged | PASS |
| Empty dataset | No peers | No peers | PASS |
## Test After Fix

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Identical habits | Distance 0 | Distance 0 | PASS |
| Stress only differs | Distance 0 | Distance 0 | PASS |
| Two habits differ | Distance 5 | Distance 5 | PASS |
| Physical activity differs | Distance 2 | Distance 2 | PASS |
| Low target | Medium | Medium | PASS |
| Medium target | High | High | PASS |
| High target | No target | No target | PASS |
| Peer order | IDs 10, 20, 30 | IDs 10, 20, 30 | PASS |
| Medium peer selection | ID 50 only | ID 50 only | PASS |
| Already High | No peers | No peers | PASS |
| No eligible peers | No peers | No peers | PASS |
| Top ten peers | IDs 1–10 | IDs 1–10 | PASS |
| Ten eligible peers | 10 returned | 10 returned | PASS |
| Original list | Order and contents unchanged | Order and contents unchanged | PASS |
| Empty dataset | No peers | No peers | PASS |

**15 passed after the fix.**
