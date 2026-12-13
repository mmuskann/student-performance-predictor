# RoutineLab

## About

RoutineLab predicts a GPA band from daily habits. You can compare your routine with similar students and check how changes affect the prediction.

## Requirements to Run

- Java JDK 25
- A web browser

## How to Set Up

1. Download and extract the project. Open a terminal in the folder containing this README.
2. Run `java code/backend/src/server/StudentBandPredictionServer.java`.
3. When the terminal prints `Open http://127.0.0.1:8080`, open [RoutineLab](http://localhost:8080) in your browser. You can also copy the printed address into the address bar. Keep the terminal open while using the site.

On Windows, you can also open PowerShell in the project folder and use the launcher.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run-app.ps1
```

## Tests

### Java unit tests

1. Download [JUnit Console Standalone 1.11.4](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar) and save it as `junit.jar` next to this README.
2. Open PowerShell in the project folder and run the test script.

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\tests\run-unit-tests.ps1 -JUnitJar .\junit.jar
   ```

### Test reports

- [Unit test results](tests/unit/UNIT_TEST_RESULTS.md)
- [Component test results](tests/component/COMPONENT_TESTING.md)
- [Acceptance test results](tests/acceptance/ACCEPTANCE_TEST_RESULTS.md)
- [System test results](tests/system/SYSTEM_TEST_RESULTS.md)
- [Model training and results](TEAM_MODEL_REPORT.md)
