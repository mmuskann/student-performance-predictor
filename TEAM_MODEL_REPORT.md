# What we tried with the GPA model

We predicted the right GPA band for **64 of the last 100 students**.

## How we got here

| What we tried | What happened |
|---|---|
| We checked why we kept seeing Medium. The first version called any GPA from 2.5 to below 3.5 Medium. | We got 334/400 right. Guessing Medium for everyone would have gotten 333/400 right. Our model beat that guess by one student, so the 83.5% score hid the problem. |
| We matched the paper by moving the Low cutoff to 3.0 and keeping High at 3.5. We checked the same 400 students. | We got 246/400 right (61.5%). We found just 3 of the 55 High students. |
| We tried changing the forest settings. We compared depth, the number of habits checked at a split, the minimum group size, and including or leaving out stress. We used five groups inside the 1,600 training students to make those choices. | With 100 trees, depth 5, High at 3.5 and no class weights, we reached 70.3% in training-set validation (1,125/1,600). We missed all 166 High students in validation. On the separate 400-record test, we got 266 right (66.5%) and missed all 55 High students. |
| We tried weights from 0 to 1 because the 1,600 training records had only 166 High students at the 3.5 cutoff. We gave smaller bands more say while training. Each test student still counted once. | Full weighting found 47/55 High students. It also called 67 Medium students High. Overall accuracy fell to 243/400 (60.8%). |
| We tried a gentler weight of 0.5 with High still at 3.5. | Across the five training validation groups we got 1,076/1,600 right (67.3%). We found 51/166 High students and made 104 false High predictions. This was a validation score. We did not record a separate 400-student test score for this setting. |

We also looked at a separate synthetic dataset with 100,000 rows. It had no matching extracurricular-hours field, and social media time measured something different from time spent socializing. We inspected it and stopped before training. We added none of those rows to this run.

## What we ran this time

For the final model, we set Low below 3.0, Medium from 3.0 to below 3.4, and High at 3.4 or above. We kept the weight at 0.5. We built **100 trees, each at most 5 levels deep**, as planned in Assignment 3. Each split considered two of the five habits, and we stopped splitting groups smaller than 10. We used the five daily habits as inputs and GPA to assign the correct band.

We skip a row if its GPA or any of its five habits is blank. All 2,000 rows in this file had those values. We checked the cleaning code with a missing habit, a missing GPA, and a complete row.

We kept the original 1,600. High was the smallest band, so we moved 80% of the available High students into training, about 77% of Low and about 70% of Medium. We picked the test places before checking predictions. Within each band we followed the original shuffled order (seed 42).

| Band | Original training | Available in old test | Added to training | Final training | Final test | Correct on test |
|---|---:|---:|---:|---:|---:|---:|
| Low | 566 | 146 | 113 | 679 | 33 | 26 |
| Medium | 739 | 169 | 119 | 858 | 50 | 29 |
| High | 295 | 85 | 68 | 363 | 17 | 9 |
| **Total** | **1,600** | **400** | **300** | **1,900** | **100** | **64** |

We reran training from the original CSV in a separate folder. Seed 42 reproduced the same saved model and the same training and test files. We verified that all 100 test students were separate from the 1,900 training students.

## What we can say in the paper

We fell six correct predictions short of the revised 70% target. Always guessing Medium would have gotten 50 right. We found 9 of the 17 High students and missed 8. Seven Medium students were predicted High.

We used a 5% test set and deliberately kept different shares from each band. Our assignment originally called for a 20% test set with similar band proportions. The 100 test students were excluded from this model's training, but they came from a group we had already evaluated in earlier experiments. Each student changes the reported accuracy by one percentage point. We cannot use this score to claim that moving 300 students improved accuracy or that the model will perform this well on another class. The cutoff and test split both need to be updated in our final paper.

Our assignment described the lifestyle file as self-reported. When we checked the five habit columns in their original order, seed 42 reproduced **10,000 out of 10,000 values**. In that sequence, physical activity is whatever time is left in the day after the other four habits. This is strong evidence that the published habit values were generated. We did not establish how GPA was produced. We cannot present these records as verified measurements of students' habits.

We saved the [split by student ID](code/model/student-split.csv), the [accuracy test](tests/acceptance/ModelAccuracyAcceptanceTest.java), and the [data-source check](tests/acceptance/check_data_source.py) so our team can check the results.
