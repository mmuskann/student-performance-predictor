# Additional Project Integration Checks

**Name** Muskan  
**Assignment date for both runs** 12/11/2026  
**Tests run** 12/12/2026 on Windows with Java 25

This report preserves the earlier 12-case run. The suite is now called [ProjectIntegrationChecks.java](ProjectIntegrationChecks.java). These checks cover several parts of the project, including model training and HTTP responses. The [Assignment 3 component report](COMPONENT_TESTING.md) records the five cases from our test plan.

For each run, we trained a new forest from the project CSV, reloaded the saved model, and submitted test profiles to the Java server.

## Run 1 — Test copy with introduced faults

We tested a separate copy with four controlled mistakes to check that the suite could catch them.

| Test | What we checked | Result | What happened |
|---|---|---|---|
| CT-08 | Read the CSV, skip incomplete rows, and assign GPA bands | FAIL | GPA 3.00 came back Low instead of Medium. |
| CT-09 | Keep 1,900 training records separate from 100 test records | PASS | The IDs did not overlap and covered all 2,000 records. |
| CT-10 | Turn the peer averages into increase and decrease advice | FAIL | The study gap came back as −2 hours instead of +2. |
| CT-11 | Reload the trained forest and predict all three bands | PASS | The Low, Medium, and High examples got their expected predictions. |
| CT-01 | Load the page and its recommendation scripts | FAIL | The server did not serve the refined-plan chart script at the requested address. |
| CT-02 | Match a Low student to 10 Medium peers | PASS | The 10 closest Medium peers arrived in order. |
| CT-03 | Match a Medium student to 10 High peers | PASS | The 10 closest High peers arrived in order. |
| CT-04 | Return a rounded plan within 24 hours that predicts High | FAIL | The returned hours did not predict High when submitted again. |
| CT-05 | Keep the peer comparison when no plan works | FAIL | The app returned a plan for the case that should have had none. |
| CT-06 | Handle a student who is already High | PASS | No higher target, next-band peers, or plan appeared. |
| CT-07 | Reject an entry over 24 hours | PASS | The server explained the limit and did not save the entry. |
| CT-12 | Save a valid submission | PASS | The saved row matched the submitted habits and predicted band. |
| **Total** | | **7 passed, 5 failed** | |

## Run 2 — Corrected code

We restored the 3.0 cutoff, calculated the gap as peer average minus current hours, and kept only refined plans that predict the target band. We also restored the chart script address and ran the same tests again.

| Test | What we checked | Result | What happened |
|---|---|---|---|
| CT-08 | Read the CSV, skip incomplete rows, and assign GPA bands | PASS | Blank rows were skipped. GPA 3.00 was Medium and 3.40 was High. |
| CT-09 | Keep 1,900 training records separate from 100 test records | PASS | The IDs did not overlap and covered all 2,000 records. |
| CT-10 | Turn the peer averages into increase and decrease advice | PASS | The advice called for 2 more hours of study and 2 fewer hours of sleep. |
| CT-11 | Reload the trained forest and predict all three bands | PASS | The Low, Medium, and High examples got their expected predictions. |
| CT-01 | Load the page and its recommendation scripts | PASS | The form and all scripts checked by the test loaded. |
| CT-02 | Match a Low student to 10 Medium peers | PASS | The 10 closest Medium peers arrived in order. |
| CT-03 | Match a Medium student to 10 High peers | PASS | The 10 closest High peers arrived in order. |
| CT-04 | Return a rounded plan within 24 hours that predicts High | PASS | Resubmitting the displayed hours produced High. |
| CT-05 | Keep the peer comparison when no plan works | PASS | The server returned all 10 peers and no plan. |
| CT-06 | Handle a student who is already High | PASS | No higher target, next-band peers, or plan appeared. |
| CT-07 | Reject an entry over 24 hours | PASS | The server explained the limit and did not save the entry. |
| CT-12 | Save a valid submission | PASS | The saved row matched the submitted habits and predicted band. |
| **Total** | | **12 passed, 0 failed** | |

These checks show that the components worked together in the tested cases. Model accuracy is measured separately in the [team model report](../../TEAM_MODEL_REPORT.md).
