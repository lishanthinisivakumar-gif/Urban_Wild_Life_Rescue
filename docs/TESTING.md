# Manual testing
Start from a copy so the sample data stays clean: `cp -r data /tmp/demo`, then `java -cp out wildliferescue.Main /tmp/demo`.
Run the cases in order. Fill in Actual and Pass/Fail yourself.

## User acceptance tests
| ID | Steps (menu choice, input) | Expected | Actual | Pass/Fail |
|----|----------------------------|----------|--------|-----------|
| U1 | 2 | INC-001 CRITICAL first | | |
| U2 | 1: BIRD, INJURED, Main Road, 2, Yes, Ladder, climbing, Sam, 0719876543, blank | Reported INC-004 | | |
| U3 | 1: FISH | Unknown animal type error | | |
| U4 | 1: BIRD, INJURED, blank location | Location is required | | |
| U5 | 4: T-04, Sara, BIRD, climbing, Ladder, 1 | Team registered | | |
| U6 | 5: INC-001 | T-01 and T-04 listed | | |
| U7 | 6: INC-001, T-01 | Assigned | | |
| U8 | 6: INC-002, T-03 | Team not available | | |
| U9 | 6: INC-004, T-02 | Cannot handle BIRD | | |
| U10 | 5: INC-003 | Pending Assignment | | |
| U11 | 7: INC-001, COMPLETED | Rejected (not yet in progress) | | |
| U12 | 7: INC-001, IN_PROGRESS; then 7: INC-001, COMPLETED | Updated twice | | |
| U13 | 8 | report.txt lists INC-001 completed, INC-003 pending | | |

## Concurrency
| C1 | Menu 9 | Every unassigned incident gets a priority and a team list, no exceptions | | |
|----|--------|------|--|--|
| C2 | Run JUnit `concurrentReportsHaveUniqueIds` several times | 200 unique IDs every time | | |

## File integrity
| ID | Steps | Expected | Actual | Pass/Fail |
|----|-------|----------|--------|-----------|
| F1 | Exit (0), restart, choose 2 | Same incidents, teams and statuses | | |
| F2 | `java -cp out wildliferescue.Main data/invalid` | Five "Skipped" lines, one incident loaded (do not save) | | |
| F3 | Make incidents.csv a folder in a copy of data, start | "Could not read" message, no crash | | |
