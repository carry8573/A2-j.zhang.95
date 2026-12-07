# A2-j.zhang.95 - Theme Park Attraction and Visitor Management System

PROG2004 Object Oriented Programming, Assessment 2.

A console program that models a theme park: the people in it (staff and
visitors), the attractions they use, the lines they wait in, the visits they
make, the cycles the attractions run, the park-wide figures management asks
for, a backup file, and two attractions running at the same time on separate
threads.

## How to compile and run

```
javac -d out src/*.java
java -cp out AssignmentTwo
```

A written explanation of the design and of the eight parts is included as
`A2-代码讲解（给老师）.docx`.

The program writes `park-data.txt` (the backup file) and `damaged-park.txt`
(used to demonstrate recovery from a damaged line) into the working directory.

## Files

| File | Purpose |
| --- | --- |
| `src/AssignmentTwo.java` | `main`, split into the eight parts of the brief |
| `src/Visitor.java` | a visitor; natural ordering by age, equality by id |
| `src/Staff.java` | a staff member; can inspect anything `Inspectable` |
| `src/Attraction.java` | abstract superclass: waiting line, history, operator, cycle rules |
| `src/Ride.java` | a ride; an attraction that is also inspectable |
| `src/Show.java` | a show; an attraction that is not inspected |
| `src/Toilet.java` | a facility; not an attraction, but inspectable |
| `src/Inspectable.java` | the inspection contract |
| `src/Park.java` | attractions by id (`HashMap`) and distinct visitors (`HashSet`) |
| `src/ParkStorage.java` | save and restore the park as a text file |
| `src/VisitorNameComparator.java` | orders visitors by name, then ticket type |
| `src/BusiestFirstComparator.java` | orders attractions by seats served, then name |
| `src/Report.java` | small formatting helpers shared by the printed reports |
| `src/InspectionRecord.java` | one inspection: who ran it, why, and the result |
| `src/InspectionLog.java` | the inspections of one ride or toilet, oldest first |
| `src/ParkException.java` | checked exception for park rules the caller must handle |
| `src/RestoreReport.java` | what the last restore actually recovered and skipped |
| `src/TicketOffice.java` | a ticket window whose counter is only changed under `synchronized` |
| `src/SelfCheck.java` | 22 checks that assert the rules instead of relying on the printout |
| `src/LineFormat.java` | splits a saved line on `|` with a plain loop, no regular expressions |

## Design in one paragraph

Everything the park has in common lives in `Attraction`, including the waiting
line, the visit history and the operator, but the rule for running a cycle is
left abstract because a ride refuses to run when nobody is waiting while a show
performs to an empty house. Inspection is a separate interface because a toilet
is inspectable yet shares no ancestor with a ride; the same `Staff` method
inspects both. Each ride and toilet keeps an `InspectionLog` of `InspectionRecord`
objects rather than a single result string, so the history of inspections is
available. Collections are chosen for their behaviour rather than by habit: a
queue for the line, a list for the history, a map for look-up by id and a set for
counting visitors once. Registering a duplicate id throws a checked
`ParkException`, which forces `main` to decide what to do instead of letting a
message scroll past. Backups are line based text starting with a version header;
a damaged line is recorded in a `RestoreReport` and skipped without losing the
rest of the park, and the file is written to a temporary name and then renamed so
an interrupted save cannot leave a half-written backup. The shared total of
served visitors is updated inside a synchronized method, and the ticket window
sells under the same protection because two sellers may run at the same time.

## Demonstration

`main` prints a labelled section for each part of the brief: people and
ordering, attractions and inspections, the waiting line, the visit history and
its two orderings, running cycles (including the refusals), park management with a
statistics table and the busiest attraction, backup / restore with the restore
report and a damaged file, and finally two attractions and two ticket sellers
running concurrently on an `ExecutorService`. The last section, `SELF CHECK`, runs
22 assertions over the model and prints `All 22 checks passed.` when every rule
still holds.

The five minute walkthrough video is here: https://scuonline-my.sharepoint.com/:v:/g/personal/j_zhang_95_student_scu_edu_au/IQDehEGH0eOeQJ_uR3j4bIqQAWF1a7u9jDZPUDVdRS-R_g4?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&e=f5v9pJ
