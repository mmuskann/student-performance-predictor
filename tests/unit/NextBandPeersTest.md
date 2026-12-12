# NextBandPeersTest results

[Java test](NextBandPeersTest.java) · JUnit 5

## Test copy

Test copy caps the list at nine peers.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| UT-C01 Identical habits | Distance 0 | Distance 0 | PASS |
| UT-C02 Stress only differs | Distance 0 | Distance 0 | PASS |
| UT-C03 Two habits differ | Distance 5 | Distance 5 | PASS |
| UT-C04 Physical activity differs | Distance 2 | Distance 2 | PASS |
| UT-C05 Low target | Medium | Medium | PASS |
| UT-C06 Medium target | High | High | PASS |
| UT-C07 High target | No target | No target | PASS |
| UT-C08 Peer order | IDs 10, 20, 30 | IDs 10, 20, 30 | PASS |
| UT-C09 Medium peer selection | ID 50 only | ID 50 only | PASS |
| UT-C10 Already High | No peers | No peers | PASS |
| UT-C11 No eligible peers | No peers | No peers | PASS |
| UT-C12 Top ten peers | IDs 1–10 | IDs 1–9 | FAIL |
| UT-C13 Ten eligible peers | 10 returned | 9 returned | FAIL |
| UT-C14 Original list | Order and contents unchanged | Order and contents unchanged | PASS |
| UT-C15 Empty dataset | No peers | No peers | PASS |
## Working code

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| UT-C01 Identical habits | Distance 0 | Distance 0 | PASS |
| UT-C02 Stress only differs | Distance 0 | Distance 0 | PASS |
| UT-C03 Two habits differ | Distance 5 | Distance 5 | PASS |
| UT-C04 Physical activity differs | Distance 2 | Distance 2 | PASS |
| UT-C05 Low target | Medium | Medium | PASS |
| UT-C06 Medium target | High | High | PASS |
| UT-C07 High target | No target | No target | PASS |
| UT-C08 Peer order | IDs 10, 20, 30 | IDs 10, 20, 30 | PASS |
| UT-C09 Medium peer selection | ID 50 only | ID 50 only | PASS |
| UT-C10 Already High | No peers | No peers | PASS |
| UT-C11 No eligible peers | No peers | No peers | PASS |
| UT-C12 Top ten peers | IDs 1–10 | IDs 1–10 | PASS |
| UT-C13 Ten eligible peers | 10 returned | 10 returned | PASS |
| UT-C14 Original list | Order and contents unchanged | Order and contents unchanged | PASS |
| UT-C15 Empty dataset | No peers | No peers | PASS |

**15 passed on the working code.**
