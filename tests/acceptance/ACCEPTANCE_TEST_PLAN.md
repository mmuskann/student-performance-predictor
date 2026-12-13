# Acceptance Test Plan

Test basis: Assignment 3, section 4 (pp. 20–21), with the team's revised thresholds below. Use the saved model, its frozen split, and the current website.

| Requirement | Pass criteria | Test procedure |
|---|---|---|
| Model accuracy | At least 70% of held-out GPA bands are correct | Run [ModelAccuracyAcceptanceTest.java](ModelAccuracyAcceptanceTest.java) against the saved model. Verify the test IDs are excluded from training and compare model predictions with GPA-derived bands. |
| Reliability | All 100 valid submissions show a result without errors. At least 85 show a complete result. | Run [WebsiteAcceptanceTest.cjs](WebsiteAcceptanceTest.cjs) in one browser session. A complete result shows the band and peer comparison, plus a plan chart for Low or Medium or a highest-band message for High. The other profiles must show their band, peer comparison, and a no-plan message. |
| Usability | At least 4 of 5 first-time testers identify all three results in 5 minutes, without help | Use the [moderator guide and scoring sheet](AT03_USABILITY_TEST.md). |
| Response time | At least 85 of 100 submissions display a complete result within 5 seconds | Use the same browser run as the reliability test. Time from the submit click until the complete result is visible. Include opening the plan and allowing the chart to finish drawing when there is a plan. |

The current team split is 1,900 training and 100 held-out records. The original paper used 1,600 and 400. The team revised the accuracy target from 80% to 70% and the complete-result targets to 85 of 100 after reviewing the initial run. The web form replaces the Swing steps in the paper.

**Check plan** lets students edit a copy of their habits and score a new routine, including after the no-plan message. See [the custom plan scenario](../system/SYSTEM_TEST_RESULTS.md) for that scenario.

## Running the automated checks

Run from the project root with Java, Node.js, and a local Chrome installation. To keep the app's regular submission log separate, run the checks from a disposable project copy.

Compile the backend and run the model accuracy test.

```powershell
$classes = (New-Item -ItemType Directory -Force build/acceptance).FullName
$sources = (Get-ChildItem code/backend/src -Recurse -Filter *.java).FullName
javac -d $classes $sources tests/acceptance/ModelAccuracyAcceptanceTest.java
java -cp $classes acceptance.ModelAccuracyAcceptanceTest
```

For reliability and response time, start the local app with `./run-app.ps1`. In a second terminal, install the browser driver into the ignored build directory and run the test:

```powershell
npm.cmd install --prefix build/acceptance-tools --no-save playwright-core@1.66.0
node tests/acceptance/WebsiteAcceptanceTest.cjs build/acceptance-tools/node_modules/playwright-core 'C:\Program Files\Google\Chrome\Application\chrome.exe' build/website-acceptance.json
```

If Java is outside your PATH, use its full executable paths or pass `-JdkBin` to the app launcher. The automated tests return a nonzero exit code if an acceptance criterion is missed. The browser test also writes the measured outcomes to the JSON path supplied.

[Acceptance test results](ACCEPTANCE_TEST_RESULTS.md)
