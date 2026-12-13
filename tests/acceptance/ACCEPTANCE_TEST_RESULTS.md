# Acceptance Test Results

**Product** RoutineLab

## Results against the revised criteria

| Test | Expected | Actual | Status |
|---|---|---|---|
| Model accuracy | At least 70 of 100 held-out bands correct | 64 of 100 correct. No overlap with the 1,900 training records. | **Fail** (passed initial validation, see note below) |
| Reliability | 100 valid submissions without errors and at least 85 complete results | 100 without errors. 85 complete results and 15 with the peer comparison and no-plan message. | **Pass** |
| Usability | At least 4 of 5 first-time testers identify their band, a suggested change, and a gap in 5 minutes | The team completed the student sessions and reported that the test met the pass criteria. | **Pass** |
| Response time | At least 85 of 100 complete results within 5 seconds | 85 within 5 seconds. The slowest complete result took 2.23 seconds, including opening and drawing the plan chart when available. | **Pass** |

**Model accuracy note.** The earlier unweighted model passed the 70% benchmark in training-set validation, but it missed all 166 High-band records. We lowered the High cutoff from 3.5 to 3.4 and added class weighting at 0.5 to help identify High students. The final model found **9 of 17 High students** and scored **64/100** on the held-out test, below the 70% acceptance target. We kept the revised model because identifying High students mattered to the project.

Students who get the no-plan message can now adjust their habits and use **Check plan** to see a new prediction. We checked that path in [system testing](../system/SYSTEM_TEST_RESULTS.md).

## New Result Breakdown

### Original model (83.5% on 400 held-out records)

| Actual GPA band | Correct | Tested |
|---|---:|---:|
| Low (below 2.5) | Not recorded | 12 |
| Medium (2.5 to below 3.5) | Not recorded | 333 |
| High (3.5 or above) | Not recorded | 55 |
| **Total** | **334** | **400** |

### Unweighted model (70.3% in training-set validation)

| Actual GPA band | Correct | Validated |
|---|---:|---:|
| Low (below 3.0) | 415 | 566 |
| Medium (3.0 to below 3.5) | 710 | 868 |
| High (3.5 or above) | 0 | 166 |
| **Total** | **1,125** | **1,600** |

### Current model (64% on 100 held-out records)

| Actual GPA band | Correct | Tested |
|---|---:|---:|
| Low | 26 | 33 |
| Medium | 29 | 50 |
| High | 9 | 17 |
| **Total** | **64** | **100** |
