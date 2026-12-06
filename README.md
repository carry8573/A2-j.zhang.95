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

## Design in one paragraph

Everything the park has in common lives in `Attraction`, including the waiting
line, the visit history and the operator, but the rule for running a cycle is
left abstract because a ride refuses to run when nobody is waiting while a show
performs to an empty house. Inspection is a separate interface because a toilet
is inspectable yet shares no ancestor with a ride; the same `Staff` method
inspects both. Collections are chosen for their behaviour rather than by habit:
a queue for the line, a list for the history, a map for look-up by id and a set
for counting visitors once. Backups are line based text so a damaged line can be
skipped without losing the rest of the park, and the shared total of served
visitors is updated inside a synchronized method because two attractions may run
at the same time.

## Demonstration

`main` prints a labelled section for each part of the brief: people and
ordering, attractions and inspections, the waiting line, the visit history and
its two orderings, running cycles (including the refusals), park management and
distinct visitor counts, backup / restore / damaged file handling, and finally
two attractions running concurrently on an `ExecutorService`.
