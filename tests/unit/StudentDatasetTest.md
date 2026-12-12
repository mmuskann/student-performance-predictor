# StudentDatasetTest results

[Java test](StudentDatasetTest.java) · JUnit 5

Habit order: study, extracurricular, sleep, social, physical activity.

## Test copy

Test copy starts High at 3.5.

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Header only | 0 records | 0 records | PASS |
| Low cutoff | 2.99 → Low, 3.00 → Medium | 2.99 → Low, 3.00 → Medium | PASS |
| High cutoff | 3.39 → Medium, 3.40 → High | 3.39 → Medium, 3.40 → Medium | FAIL |
| Read fixture | 3 students, first habits [3.5, 1.5, 8, 2.5, 4], stress 0/1/2, bands Low/Low/High | 3 students, first habits [3.5, 1.5, 8, 2.5, 4], stress 0/1/2, bands Low/Low/High | PASS |
| Missing habit or GPA | Only ID 3 kept | Only ID 3 kept | PASS |
## Working code

| Test case | Expected | Actual | Pass/Fail |
|---|---|---|---|
| Header only | 0 records | 0 records | PASS |
| Low cutoff | 2.99 → Low, 3.00 → Medium | 2.99 → Low, 3.00 → Medium | PASS |
| High cutoff | 3.39 → Medium, 3.40 → High | 3.39 → Medium, 3.40 → High | PASS |
| Read fixture | 3 students, first habits [3.5, 1.5, 8, 2.5, 4], stress 0/1/2, bands Low/Low/High | 3 students, first habits [3.5, 1.5, 8, 2.5, 4], stress 0/1/2, bands Low/Low/High | PASS |
| Missing habit or GPA | Only ID 3 kept | Only ID 3 kept | PASS |

**5 passed on the working code.**
