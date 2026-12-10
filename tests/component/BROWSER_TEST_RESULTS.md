# Browser Integration Testing Results

## Test Information

- Tested by: Aman
- Date: December 8, 2026
- Environment: macOS
- Java version: 22.0.2
- Server: Local Java HTTP Server
- URL: http://127.0.0.1:8080
- Test page: recommendation-preview.html

## Objective

Verify that the browser communicates with the Java
recommendation service and correctly displays personalized
recommendations, performance gaps, and comparison graphs.

## Testing Method

Manual browser integration testing was performed using
synthetic student records and supplied GPA bands.

The tests included normal inputs, invalid inputs,
boundary conditions, repeated submissions, and server
failure handling.

## Test Cases

| ID | Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| BI-01 | Low to Medium | Medium target with two peers | Correct recommendations and graph displayed | Pass |
| BI-02 | Medium to High | High target with one peer | Correct recommendations and graph displayed | Pass |
| BI-03 | High performance band | Highest-band message without graph | Correct message displayed | Pass |
| BI-04 | Total hours exceed 24 | Reject submission | Correct validation message displayed | Pass |
| BI-05 | Negative study hours | Reject negative value | Browser rejected input; stale error initially remained | Pass with defect |
| BI-06 | Change stress level | Same recommendations for fixed habits and band | Matching recommendation output observed | Pass with evidence limitation |
| BI-07 | Repeated submissions | No duplicate results | One recommendation section and graph displayed | Pass |
| BI-08 | Server unavailable | Display connection error | Failed to fetch message displayed | Pass |

## Defect Identified

- Defect ID: DEF-01
- Severity: Minor
- Description: The previous total-hours validation
  message remained visible when negative hours
  were entered.
- Cause: Browser validation prevented the submit
  event from clearing the previous message.

## Defect Resolution

An input event listener was added to
recommendation-preview.html to clear previous error
messages and recommendation results when inputs change.

## Regression Testing

| ID | Test | Actual Result | Status |
|---|---|---|---|
| RT-01 | Total hours exceed 24 | Correct error displayed | Pass |
| RT-02 | Negative hours after validation fix | Negative-hour warning displayed without stale error | Pass |
| RT-03 | Valid submission after server restart and page reload | Correct recommendations and graph displayed | Pass |

## Results

- Browser scenarios exercised: 8
- Minor defects identified: 1
- Defects addressed: 1
- Follow-up regression checks: 3

The browser successfully communicated with the Java
recommendation service and displayed the calculated
recommendations and comparison graph.

## Limitations

Testing used synthetic student records and manually
supplied performance bands.

Stress input and matching recommendation output were
captured in separate screenshots.

Recovery was verified after restarting the server
and reloading the webpage.

Live Random Forest prediction, production application
integration, full system testing, and acceptance
testing remain pending.
