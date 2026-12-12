# Assignment 3 Component Test Results

**Name** Muskan  
**Assignment date** 12/11/2026  
**Run date** 12/12/2026  
**Test file** [Assignment3ComponentTest.java](Assignment3ComponentTest.java) (JUnit 5)

We followed the five component cases in Section 2 of our Assignment 3 test plan. We used the current 1,900/100 split for the model save and reload check. It uses the paper's small 10-tree test forest. The website still uses the 100-tree forest. For the three controller cases, we sent requests to the Java server and supplied fixed Medium or High predictions so we could check how the other parts respond.

## Run 1 — Test copy with controlled faults

| Test | Expected | Observed | Result |
|---|---|---|---|
| CT-01 Save and reload the forest | Same predictions before and after saving | All 100 predictions matched | PASS |
| CT-02 Generate advice from the closest peers | Increase study by 2 hours and decrease extracurricular activity and sleep by 1 hour each | The study gap returned −2 instead of +2 | FAIL |
| CT-03 Reject invalid hours | Return an input error for −1 study hour | The error response used HTTP 200 instead of 400 | FAIL |
| CT-04 Handle a Medium prediction | Return High peers, their habit gaps, and advice | High peers were returned with a reversed study gap | FAIL |
| CT-05 Handle a High prediction | Return the highest-band message with no higher target | The response treated High as a target | FAIL |
| **Total** | | | **1 passed, 4 failed** |

## Run 2 — Working code

| Test | Expected | Observed | Result |
|---|---|---|---|
| CT-01 Save and reload the forest | Same predictions before and after saving | All 100 predictions matched | PASS |
| CT-02 Generate advice from the closest peers | Increase study by 2 hours and decrease extracurricular activity and sleep by 1 hour each | All three changes matched the paper's example | PASS |
| CT-03 Reject invalid hours | Return an input error for −1 study hour | The server returned HTTP 400 without asking for a prediction or saving the entry | PASS |
| CT-04 Handle a Medium prediction | Return High peers, their habit gaps, and advice | The response included all three fixture peers, the correct gap, and advice | PASS |
| CT-05 Handle a High prediction | Return the highest-band message with no higher target | The message appeared in the response and it included no next-band peers, gaps, or plan | PASS |
| **Total** | | | **5 passed, 0 failed** |

The separate [refinement component test](PlanRefinerComponentTest.java) passed. We also reran the [12 additional integration checks](PROJECT_INTEGRATION_RESULTS.md) with the working code, and all passed. A browser walkthrough belongs to the [system test plan](../system/SYSTEM_TEST_PLAN.md).
