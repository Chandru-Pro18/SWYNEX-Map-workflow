# Task 1: Map Workflow (Simulated Lead Routing)

Fictional practice case. No real clients, accounts or personal data.

![Workflow map](workflow-map.png)

## 1. Files
| File | Purpose |
|---|---|
| workflow-map.png / .dot | Workflow map (deliverable) and its source |
| LeadRouter.java | Applies the routing rules |
| input/practice-data.csv | Original input, unchanged (24 records) |
| input/data-dictionary.csv | Original field descriptions, unchanged |
| input/validation-template.csv | Original blank template |
| input/synthetic-test-data.csv | SYNTHETIC test rows created for T02 and T03 |
| output/routed-output.csv | Working output for the practice data |
| output/synthetic-output.csv | Output for the synthetic rows |
| output/validation-results.csv | Filled validation template |
| evidence/run-log.txt | Console output of the run |

## 2. Input fields
| Field | Meaning | Allowed values (assumed) |
|---|---|---|
| event_id | Synthetic identifier, kept as text | not empty |
| lead_id | Synthetic identifier, kept as text | not empty |
| segment | Lead segment | Enterprise, Mid-market, Small business |
| status | Lead status | open, pending, closed |
| attempt | Attempt number (a count, no unit) | 1, 2, 3 |

## 3. Assumptions
The data dictionary does not define allowed values or what attempt means, so I assumed:
- The allowed values are the ones in the table above.
- attempt is the number of contact attempts, and 3 is the maximum.
- Team and role names are fictional.

## 4. Routing states and owner rules
Rules are checked in this order. The first match wins.

| Priority | Condition | State | Owner |
|---|---|---|---|
| 1 | Wrong field count, empty field or value not allowed | NEEDS_REVIEW | Operations Reviewer |
| 2 | status = closed | CLOSED | No owner |
| 3 | open or pending, attempt = 3 | ESCALATED | Segment Team Lead |
| 4 | open, attempt 1 or 2 | ASSIGNED | Segment Sales Team |
| 5 | pending, attempt 1 or 2 | FOLLOW_UP | Segment Sales Team |

Segment teams: Enterprise -> Enterprise, Mid-market -> Mid-market, Small business -> SMB.

Planned state changes (design only, not tested in this task):
- ASSIGNED -> FOLLOW_UP when status becomes pending
- ASSIGNED or FOLLOW_UP -> ESCALATED when attempt reaches 3
- ASSIGNED, FOLLOW_UP or ESCALATED -> CLOSED when status becomes closed
- NEEDS_REVIEW -> checked again after the row is corrected

## 5. Original-to-output workflow
input/practice-data.csv -> validate row -> apply rules -> output/routed-output.csv

Changes: three columns added (route_state, owner, reason). Original values are not changed
and missing values are not filled in.

## 6. Tools, steps and run
Tools:
- Java (run tested with JDK 21)
- Graphviz, to draw the workflow map from workflow-map.dot
- CSV files for input, output and test records
- AI assistant (Claude)

Steps:
1. Reviewed practice-data.csv and data-dictionary.csv.
2. Recorded the input assumptions (section 3).
3. Defined the routing states and owner rules (section 4).
4. Wrote LeadRouter.java to apply the rules.
5. Created two synthetic rows for the missing-value and out-of-range tests.
6. Ran the program and recorded results in output/validation-results.csv.

Setup and run:
Needs JDK 11 or later. Open this folder as the working directory.

    javac LeadRouter.java
    java LeadRouter

In VS Code: File > Open Folder > select this folder, open LeadRouter.java, click Run.

## 7. Results
| State | Records |
|---|---|
| ASSIGNED | 5 |
| FOLLOW_UP | 5 |
| ESCALATED | 5 |
| CLOSED | 9 |
| NEEDS_REVIEW | 0 |
| Total | 24 |

Validation: 5 of 5 cases passed (see output/validation-results.csv).

## 8. Limitations
- Simple comma split: values containing commas or quotes are not supported.
- Duplicate event_id or lead_id is not checked by the program.
- No APIs, webhooks or retries in this task.
- Values are case-sensitive ("Open" goes to NEEDS_REVIEW).

## 9. Assistance
Prepared with help from an AI assistant (Claude).
