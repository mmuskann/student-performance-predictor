# System Test Plan

We tested the complete RoutineLab website with the Java server, trained model, and student records. These cases follow Assignment 3, section 3. The website now shows anonymous peers, compares High predictions with other High students, and rejects a routine with zero total hours.

| Area | Steps |
|---|---|
| Model training and startup | Run offline training in a disposable copy. Start the app, submit a profile, and verify the generated model stays unchanged during startup. |
| Input validation | Submit valid, repeated, blank, out-of-range, and over-limit inputs. Correct the error and submit again. |
| Band, peers, and recommendations | Submit Low, Medium, and High profiles. Check the selected peers, averages, gaps, and plan chart against the data and model. |
| Boundary cases and custom plans | Try all zeros and one activity at 24 hours. Run the full flow from a blank field to a checked custom plan. |
| Missing files and peer availability | Use disposable copies. Start without the dataset or the model, one at a time. Then start with three eligible peers and with zero eligible peers. |
| Recovery and layout | Interrupt a prediction request and retry. Check that both Medium labels fit at desktop and mobile widths. |
| Response time and reliability | Use the 100-profile acceptance run to check response time and reliability under the revised criteria. |

## Run the browser checks

Start RoutineLab with `run-app.ps1` in a disposable project copy. Use the same Chrome and Playwright setup as the [acceptance test plan](../acceptance/ACCEPTANCE_TEST_PLAN.md). Run this from the project root with the local server running.

```powershell
node tests/system/SystemTest.cjs build/acceptance-tools/node_modules/playwright-core 'C:\Program Files\Google\Chrome\Application\chrome.exe' http://127.0.0.1:8080 build/system-test.json
```

The script also checks the five usability profiles and their answer key. The moderated student sessions are recorded separately. See the [system test results](SYSTEM_TEST_RESULTS.md).
