# Acceptance Testing Plan

## Objective

Verify that the Student Performance Predictor meets
the functional requirements and provides a usable
experience for its intended users.

## Preconditions

- All application components are integrated.
- The trained Random Forest model is available.
- System testing has been completed.
- The application is accessible to test participants.

## Acceptance Test Cases

| ID | Requirement | Acceptance Criteria | Status |
|---|---|---|---|
| AT-01 | Student input | User can enter all five daily habits and stress level | Pending |
| AT-02 | GPA prediction | User receives a predicted GPA performance band | Pending |
| AT-03 | Next-band peers | System selects up to ten closest students in the next higher band | Pending |
| AT-04 | Performance gap | System calculates differences for all five habits | Pending |
| AT-05 | Personalized recommendations | User receives understandable habit adjustments | Pending |
| AT-06 | Comparison graph | User can compare current and recommended habits | Pending |
| AT-07 | Highest performance band | User receives an appropriate message when no higher band exists | Pending |
| AT-08 | Input validation | Invalid or missing inputs are rejected with understandable messages | Pending |
| AT-09 | Edit answers | User can change inputs and obtain updated results | Pending |
| AT-10 | Usability | At least four of five first-time users complete the workflow within five minutes without assistance | Pending |
| AT-11 | Response time | At least 95 of 100 valid requests complete within five seconds | Pending |
| AT-12 | Reliability | System successfully processes 100 consecutive valid submissions | Pending |

## User Testing Procedure

1. Recruit five first-time users.
2. Ask each participant to open the application.
3. Ask participants to enter their daily habits
   and stress level.
4. Ask participants to submit their information.
5. Observe whether they understand their prediction
   and recommendations.
6. Ask participants to interpret the comparison
   graph when available.
7. Record completion time, difficulties, and feedback.

Do not provide assistance during the measured
usability task.

## Participant Results

| Participant | Completion Time | Completed Without Assistance | Feedback | Status |
|---|---|---|---|---|
| P01 | Pending | Pending | Pending | Pending |
| P02 | Pending | Pending | Pending | Pending |
| P03 | Pending | Pending | Pending | Pending |
| P04 | Pending | Pending | Pending | Pending |
| P05 | Pending | Pending | Pending | Pending |

## Testing Status

Total planned acceptance tests: 12

Executed: 0

Passed: 0

Failed: 0

Pending: 12

## Limitations

Acceptance testing cannot be completed until the
actual Random Forest model and production application
are integrated.

The acceptance criteria must be confirmed against
the final approved project requirements.

Actual results will be recorded in
ACCEPTANCE_TEST_RESULTS.md after execution.
