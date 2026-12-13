# Student Performance Predictor

## Run the website on Windows

Extract the whole project and open PowerShell in the folder containing `run-app.ps1`. You need a Java JDK (tested with JDK 25) and a browser. The project includes the trained model, student records, and all website assets.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run-app.ps1
```

Once the terminal prints the local address, open [RoutineLab](http://127.0.0.1:8080). Keep PowerShell open while using the site. Press **Ctrl+C** to stop it. If the JDK is in a custom location, add `-JdkBin "C:\path\to\jdk\bin"` to the command.

Run the Java unit tests with `./tests/run-unit-tests.ps1 -JUnitJar 'C:\path\to\junit-platform-console-standalone.jar'`. The script also accepts `-JdkBin`.

- [Unit test results](tests/unit/UNIT_TEST_RESULTS.md)
- [Component test results](tests/component/COMPONENT_TESTING.md)
- [Acceptance test results](tests/acceptance/ACCEPTANCE_TEST_RESULTS.md)
- [System test results](tests/system/SYSTEM_TEST_RESULTS.md)
- [Model results and limitations](TEAM_MODEL_REPORT.md)
