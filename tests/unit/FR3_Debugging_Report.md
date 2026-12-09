# FR-3 Plan Refiner: Test Report

**Code tested:** `FR3_PlanRefiner` (backend) and `FR3_Website` (frontend), first as submitted for testing, then again after fixing the bugs found.
**Common test data** (Assignment 3, section 2.8):
- User U = (7, 2, 8, 3, 4), stress Moderate
- Closest peer P1 = (8, 2, 7, 3, 4), High
- Original plan R = (9, 1, 7, 3, 4)
- Habit order: study, extracurricular, sleep, social, physical activity

**Status:** "Before fix" is the code as first tested. "After fix" is the final code. A status marked **Fail\*** means the test file stopped at an earlier failure, so this test was never reached in the unchanged run. The actual output shown is what the code gives for that test's input.

---

## 1. Class being tested: `PlanRefiner.java` (unit tests, `PlanRefinerTest.java`)

| Test ID | Test description | Input | Expected output | Actual output (before fix) | Status | Actual output (after fix) | Status |
|---|---|---|---|---|---|---|---|
| TC01 | Original distance A0 | `calculateAdjustment(R)` | 2.4495 | 5.1962 | **Fail** | 2.4495 | Pass |
| TC02 | Candidate plans | `generateCandidates()` | 25 plans, including (7.5, 2, 7.5, 3, 4) | 256 plans, (7.5, 2, 7.5, 3, 4) not included | **Fail** | 25 plans, included | Pass |
| TC03 | Valid plan check | (8, 2, 7, 3, 4), total 24<br>(8, 2, 8, 3, 4), total 25 | true<br>false | false<br>false | **Fail** | true<br>false | Pass |
| TC04 | Refine: a better plan exists | forest votes High when study ≥ 7.5 | found = true, plan (7.5, 2, 7.5, 3, 4), A(V) 0.7071, A0 2.4495 | found = false, plan null | **Fail** | true, (7.5, 2, 7.5, 3, 4), 0.7071, 2.4495 | Pass |
| TC05 | Refine: no plan reaches the next band | forest always votes Medium | found = false, plan null | false, null | Pass | false, null | Pass |

## 2. Component test: `PlanRefinerComponentTest.java`

| Test ID | Test description | Input | Expected output | Actual output (before fix) | Status | Actual output (after fix) | Status |
|---|---|---|---|---|---|---|---|
| TC06 | FR-2 recommendation → FR-3 refined plan | U and toy dataset T4 | closest peer 101, R = (9, 1, 7, 3, 4), refined (7.5, 2, 7.5, 3, 4) | Compile error: `package recommendation does not exist` | Not run | Same compile error | Not run |

TC06 needs Aman's FR-2 `recommendation` classes, which aren't in the zip. It can't be run until those classes are included.

## 3. File being tested: `refined-plan-chart.js` (`RefinedPlanChartTest.js`)

Input for every test: original = (9, 1, 7, 3, 4), refined = (7.5, 2, 7.5, 3, 4).

| Test ID | Test description | Expected output | Actual output (before fix) | Status | Actual output (after fix) | Status |
|---|---|---|---|---|---|---|
| TC07 | SVG generated | contains `<svg` and `</svg>` | yes | Pass | yes | Pass |
| TC08 | All five habits displayed | 5 of 5 labels | 5 of 5 | Pass | 5 of 5 | Pass |
| TC09 | Ten bars, one pair per habit | 10 bars | 10 | Pass | 10 | Pass |
| TC10 | Legend and axis label | "Original plan", "Refined plan", "Hours per day" | all present | Pass | all present | Pass |
| TC11 | Values of both plans shown | "9.00" and "7.50" | "9.0" (not "9.00"), "7.50" | **Fail** | "9.00", "7.50" | Pass |
| TC12 | Difference (refined − original) shown | −1.50 h, +1.00 h, 0.00 h | +1.50 h, −1.00 h, −0.50 h, +0.00 h, +0.00 h | **Fail\*** | −1.50 h, +1.00 h, +0.50 h, 0.00 h, 0.00 h | Pass |

## 4. File being tested: `refined-plan-view.js` (`RefinedPlanViewTest.js`)

| Test ID | Test description | Input | Expected output | Actual output (before fix) | Status | Actual output (after fix) | Status |
|---|---|---|---|---|---|---|---|
| TC13 | Heading, target hours, distances, graph | found = true, A0 2.4495, A(V) 0.7071 | 5 items; "Study: 7.50 hours per day"; "original plan 2.45 hours, refined plan 0.71 hours" | 4 items; "Extracurricular: 9.00 hours per day"; "original plan 0.71, refined plan 2.45" | **Fail** | as expected | Pass |
| TC14 | No better plan found | found = false | 2 children, "No improved recommendation found…" | crash: `TypeError: Cannot read properties of undefined (reading 'toFixed')` | **Fail\*** | 2 children, message shown | Pass |
| TC15 | A new result replaces the old one | found result, then not-found result | 2 children | 9 children, then crash | **Fail\*** | 2 children | Pass |
| TC16 | Refine button: label and click | click handler | label "Refine plan"; handler runs on click | handler ran on creation; click listener `undefined` | **Fail\*** | runs on click only | Pass |
| TC17 | Clear removes everything | found result, then clear | 0 children | 5 children | **Fail\*** | 0 children | Pass |

## 5. Extra test cases (bugs the suite above didn't catch)

All 16 runnable tests passed, but a code review found 15 more bugs that no test covered. These cases were added to catch them. The "before fix" outputs were measured after the first round of fixes, when only these 15 bugs remained.

| Test ID | Test description | Input | Expected output | Actual output (before fix) | Status | Actual output (after fix) | Status |
|---|---|---|---|---|---|---|---|
| TC18 | Caller changing R later doesn't affect the refiner | set R[0] = 100 after the constructor | A0 = 2.4495 | 93.0108 | **Fail** | 2.4495 | Pass |
| TC19 | Changing the returned plan doesn't affect the refiner | set `getRefinedPlan()[0] = -1` | plan[0] is still 7.5 | −1.0 | **Fail** | 7.5 | Pass |
| TC20 | Zero hours is valid | (8, 0, 8, 4, 4) | true | false | **Fail** | true | Pass |
| TC21 | A change of equal size is not "smaller" | R = P1; only P1 reaches High | found = false | true, (8, 2, 7, 3, 4) | **Fail** | false | Pass |
| TC22 | Forest receives the right sleep hours | forest: High if 7 ≤ sleep ≤ 7.5 | found = true | false | **Fail** | true, (7, 2, 7.5, 3, 4) | Pass |
| TC23 | Tie-break picks the smaller values | forest: High if study ≥ 7.5 or sleep ≤ 7.5 | (7, 2, 7.5, 3, 4) | (7, 2, 8, 3, 4) [also affected by TC22's bug] | **Fail** | (7, 2, 7.5, 3, 4) | Pass |
| TC24 | Wrong-length plan rejected | original = (1, 2, 3) | Error "Five values are needed for each plan" | TypeError (reading 'toFixed') | **Fail** | the expected error | Pass |
| TC25 | No bar taller than the chart | original = (9, 1, 7, 3, 4.5) | top bar y ≥ 70 | y = 46.3 | **Fail** | y = 117.5 | Pass |
| TC26 | Five grid lines including the top | standard plans | 5 | 4 | **Fail** | 5 | Pass |
| TC27 | Grid labels match the lines | standard plans | 0, 3, 6, 9, 12 | 0, 1.6, 3.2, 4.8 | **Fail** | 0, 3, 6, 9, 12 | Pass |
| TC28 | Unchanged habit has no "+" sign | social 3 → 3 | "0.00 h" | "+0.00 h" | **Fail** | "0.00 h" | Pass |
| TC29 | Refined bar sits on the baseline | study bar | bottom = 260 | 224.4 | **Fail** | 260.0 | Pass |
| TC30 | All bars inside the 720-px SVG | standard plans | right edge ≤ 720 | 882 | **Fail** | 666 | Pass |
| TC31 | Blue (original) bar shows the original plan | study | 9.00 h | 7.50 h (refined value) | **Fail** | 9.00 h | Pass |
| TC32 | Refine button doesn't submit forms | `createRefineButton` | type "button" | "submit" | **Fail** | "button" | Pass |

---

## 6. Bugs found and fixes

| Test ID(s) | Bug # | File | What was wrong (simply) | Fix |
|---|---|---|---|---|
| TC01 | 10 | PlanRefiner | The distance loop started at `i = 1`, so study was skipped | `i = 0` |
| TC01, TC02 | 14 | User | Social hours were set to sleep hours | `this.socialHours = socialHours` |
| TC02 | 1 | PlanRefiner | f = 1 was missing from `factors` | `{0, 0.25, 0.5, 0.75, 1}` |
| TC02 | 6 | PlanRefiner | Formula started from u, not s | `s + f(u − s)` |
| TC02 | 7 | PlanRefiner | 5th loop read the social values | `values.get(4)` |
| TC02 | 12 | PlanRefiner | `habitsOf(Student)` swapped sleep and social | correct order |
| TC03 | 9 | PlanRefiner | `total < 24` rejected exactly 24 | `total <= 24 + 1e-9` |
| TC04 | 5 | PlanRefiner | `refinedAdjustment` never updated, so the first plan always stuck | restored the update |
| TC11 | 22 | chart | `toFixed(1)` showed "9.0" | `toFixed(2)` |
| TC12 | 19 | chart | Subtraction backwards | `refined − original` |
| TC13 | 26 | view | `.slice(1)` dropped "Study" | removed `.slice(1)` |
| TC13 | 27 | view | Listed the original plan, not the refined plan | `data.refinedPlan[i]` |
| TC13 | 28 | view | The two distances were swapped in the sentence | swapped back |
| TC14 | 25 | view | Missing `return` after the "not found" message | added `return` |
| TC15 | 24 | view | Old results weren't cleared | `container.replaceChildren()` |
| TC16 | 31 | view | `onRefine()` ran right away; the listener was `undefined` | pass `onRefine` |
| TC17 | 32 | view | `replaceChildren` without `()` did nothing | added `()` |
| TC18 | 2 | PlanRefiner | Constructor kept the caller's array | `originalPlan.clone()` |
| TC19 | 11 | PlanRefiner | Getter returned the internal array | return a clone |
| TC20 | 8 | PlanRefiner | `hours <= 0` rejected 0 | `hours < 0` |
| TC21 | 3 | PlanRefiner | `>` accepted a change of equal size | `>=` |
| TC22 | 4 | PlanRefiner | Sleep and extracurricular swapped when calling the forest | `c0, c1, c2` |
| TC23 | 13 | PlanRefiner | Tie-break comparison inverted | `<` |
| TC24 | 15 | chart | `&&` let bad input through | `\|\|` |
| TC25 | 16 | chart | `floor` made the axis too short | `ceil` |
| TC26 | 17 | chart | `i < 4` skipped the top grid line | `i <= 4` |
| TC27 | 18 | chart | Grid values divided by 5 | divide by 4 |
| TC28 | 20 | chart | `>= 0` added "+" to 0.00 | `> 0` |
| TC29 | 21 | chart | Refined bar used `originalHeight` for y | `refinedHeight` |
| TC30 | 23 | chart | Bar spacing 182 px | 128 px |
| TC31 | 29 | view | Chart arguments swapped | `(originalPlan, refinedPlan)` |
| TC32 | 30 | view | Button type "submit" | "button" |

## 7. Final results

| Suite | Before fix | After fix |
|---|---|---|
| PlanRefinerTest (TC01–TC05) | 1 pass, 4 fail | 5 pass |
| PlanRefinerComponentTest (TC06) | not run (FR-2 missing) | not run (FR-2 missing) |
| RefinedPlanChartTest (TC07–TC12) | 4 pass, 1 fail, then stopped | 6 pass |
| RefinedPlanViewTest (TC13–TC17) | 0 pass, 1 fail, then stopped | 5 pass |
| Extra cases (TC18–TC32) | 15 fail | 15 pass |

In total, 32 bugs were found and fixed. The existing suite caught 17 of them; TC18–TC32 cover the other 15.

**How it was run:** Maven Central is blocked in this environment, so the Java tests ran on a minimal JUnit 5 stand-in (`@Test` plus the assert methods used). They also used small stand-ins for `Student`, `RandomForest` and `StudentDataset`, which aren't in the zip. The test files were not changed.
