# System Test Results

**Product** RoutineLab

## Before the startup fix

We ran the full website in Chrome on Windows with the Java backend, saved model, and student records. We used separate copies for training and missing-file checks. **23 tests ran. 21 passed and 2 failed.**

| Test | Expected | Actual | Result |
|---|---|---|---|
| Train and load the model | Offline training writes a model the app can load without retraining. | Training reproduced the saved model. The app showed Medium and left the model file unchanged. | Pass |
| Valid routine | The app displays one band without an error. | A 24-hour routine returned Medium. | Pass |
| Same routine twice | Both submissions give the same band. | Both showed Medium. Only one result stayed on screen. | Pass |
| Blank study hours | The field is marked and prediction is blocked. | Study was marked as required. No result appeared. | Pass |
| Out-of-range or text input | Invalid sleep hours are rejected. | 25, −1, and nonnumeric text were blocked. | Pass |
| Over 24 total hours | The app shows a daily-limit error. | 24.1 hours showed the error and produced no result. | Pass |
| Correct an error | Fixing the hours clears the error and allows prediction. | The error cleared and Medium appeared. | Pass |
| Low-band result | The app shows the 10 closest Medium peers and a Medium plan for the test profile. | Both appeared. The peer list matched the training data. | Pass |
| Medium-band result | The app shows the 10 closest High peers and a High plan for the test profile. | Both appeared. The peer list matched the training data. | Pass |
| High-band result | The app shows the highest-band message and closest High peers. | The message and all 10 High peers appeared. No higher plan was offered. | Pass |
| Switch peers | Selecting a peer changes the comparison and selecting My habits resets it. | Peer 10 showed its own hours. My habits restored the original bars. | Pass |
| Peer averages and gaps | All five differences match an independent calculation. | All five matched. The average chart showed both sets of hours. | Pass |
| Suggested plan | The chart shows the new hours, and the model scores the plan in the next band. | Study rose from 5.80 to 6.48 h. The plan stayed within 24 h and scored Medium. | Pass |
| All zero hours | Prediction is blocked with a clear message. | The app asked for time in at least one activity and showed no band. | Pass |
| One activity at 24 hours | The 24-hour routine with four zero entries is accepted. | The app returned a band. The study gap was negative. | Pass |
| Build and check a plan | A student can correct input, use the fallback, and check a custom routine. | After correcting a blank field, the student could build a plan. The chart showed Medium → High. | Pass |
| Peer dataset missing | Startup stops with a short message naming the missing file. | The app stopped and named `training-students.csv`, but printed a Java stack trace. | **Fail** |
| Model file missing | Startup stops with a short message naming the missing file. | The app stopped and named `random-forest.ser`, but printed a Java stack trace. | **Fail** |
| Limited or no peers | Show available peers, or explain when there are none. | Three records gave a three-peer average. Zero gave a message and left the plan builder available. | Pass |
| Lost connection and retry | Show an error when the server is unreachable and allow a retry. | Blocking the request showed an error. The retry succeeded after the connection was restored. | Pass |
| Medium result layout | Both Medium labels fit inside their cards. | Both fit at 320, 390, 1170 and 1280 px. | Pass |
| Response time | At least 85 of 100 complete results appear within five seconds. | 85 completed within five seconds. The slowest took 2.23 seconds. | Pass |
| Reliability | All 100 valid submissions finish without errors. | 100 finished, with 85 complete results and 15 no-plan results. | Pass |

## After the startup fix

We reran all 23 tests. **23 passed and 0 failed.**

| Test | Expected | Actual | Result |
|---|---|---|---|
| Train and load the model | Offline training writes a model the app can load without retraining. | The app loaded the newly trained model, returned Medium, and did not rewrite the file. | Pass |
| Valid routine | The app displays one band without an error. | The 24-hour routine showed Medium without an error. | Pass |
| Same routine twice | Both submissions give the same band. | Both attempts showed Medium with one result on screen. | Pass |
| Blank study hours | The field is marked and prediction is blocked. | The blank study field was marked and no result appeared. | Pass |
| Out-of-range or text input | Invalid sleep hours are rejected. | 25, −1 and nonnumeric sleep entries were blocked. | Pass |
| Over 24 total hours | The app shows a daily-limit error. | 24.1 hours showed the daily-limit message. | Pass |
| Correct an error | Fixing the hours clears the error and allows prediction. | Correcting the hours cleared the error and showed Medium. | Pass |
| Low-band result | The app shows the 10 closest Medium peers and a Medium plan for the test profile. | Low showed 10 closest Medium peers and a Medium plan. | Pass |
| Medium-band result | The app shows the 10 closest High peers and a High plan for the test profile. | Medium showed 10 closest High peers and a High plan. | Pass |
| High-band result | The app shows the highest-band message and closest High peers. | High showed its top-band message and 10 High peers without a higher plan. | Pass |
| Switch peers | Selecting a peer changes the comparison and selecting My habits resets it. | Peer 10 could be selected and the original habits could be restored. | Pass |
| Peer averages and gaps | All five differences match an independent calculation. | All five averages and gaps matched the independent calculation. | Pass |
| Suggested plan | The chart shows the new hours, and the model scores the plan in the next band. | The chart showed study 5.80 to 6.48 h. The plan stayed within 24 h and scored Medium. | Pass |
| All zero hours | Prediction is blocked with a clear message. | The all-zero routine showed an error and no band. | Pass |
| One activity at 24 hours | The 24-hour routine with four zero entries is accepted. | 24 study hours and zeros in all other hours were accepted. The study gap was negative. | Pass |
| Build and check a plan | A student can correct input, use the fallback, and check a custom routine. | A student fixed a blank field, built a plan after the fallback, and saw Medium → High. | Pass |
| Peer dataset missing | Startup stops with a short message naming the missing file. | Startup stopped with a one-line message naming `training-students.csv`. | Pass |
| Model file missing | Startup stops with a short message naming the missing file. | Startup stopped with a one-line message naming `random-forest.ser`. | Pass |
| Limited or no peers | Show available peers, or explain when there are none. | Three peers produced a three-peer average. Zero peers showed a message. | Pass |
| Lost connection and retry | Show an error when the server is unreachable and allow a retry. | A blocked connection showed an error. Retrying after reconnection worked. | Pass |
| Medium result layout | Both Medium labels fit inside their cards. | Both Medium labels fit inside their cards at 320, 390, 1170 and 1280 px. | Pass |
| Response time | At least 85 of 100 complete results appear within five seconds. | 85 complete results within five seconds. The slowest took 2.23 seconds. | Pass |
| Reliability | All 100 valid submissions finish without errors. | 100 submissions without errors. 85 were complete and 15 had the no-plan message. | Pass |

See the [system test plan](SYSTEM_TEST_PLAN.md) and [acceptance results](../acceptance/ACCEPTANCE_TEST_RESULTS.md).
