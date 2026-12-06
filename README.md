# A2-zhouchenbo - PROG2004 Assessment 2

**Theme park attraction and visitor management system** (Java)

- Student: Zhou Chenbo
- Student ID: 25259780
- Unit: PROG2004 Object Oriented Programming, T5 2026

## What it does

The program models a single day of a theme park: staff operate the park's
attractions (rides and shows), visitors queue for them and take part in
them, the park keeps track of who is waiting and who has been served,
serves visitors in cycles, backs up and restores its data, and runs
several attractions at the same time.

There is no user interface: `AssignmentTwo.main` runs a scripted
simulation whose console output is the only window into the running
system - every method that changes state prints a clear message saying
what happened. The main is segmented into eight logical parts, one per
part of the assignment.

## Project structure

| File | Purpose |
| --- | --- |
| `src/AssignmentTwo.java` | main: the eight-part scripted simulation |
| `src/Person.java` | abstract common core of staff and visitors |
| `src/Staff.java` | staff member; can inspect anything Inspectable |
| `src/Visitor.java` | visitor; Comparable by age; equals/hashCode by ID |
| `src/Inspectable.java` | shared inspection contract (rides, toilets, ...) |
| `src/Attraction.java` | abstract common core of every attraction |
| `src/Ride.java` | a ride: runs only when someone is waiting; inspectable |
| `src/Show.java` | a show: performs even to an empty house |
| `src/Toilet.java` | a facility sharing the Inspectable contract |
| `src/VisitorNameAgeComparator.java` | orders visitors by name, then age |
| `src/Park.java` | manages all attractions (HashMap, HashSet, AtomicInteger) |
| `src/ParkStorage.java` | saves/restores the park (file I/O, error tolerance) |
| `src/AttractionCycleTask.java` | runs an attraction's cycles on a worker thread |

## How to compile and run

From the project root (a JDK of version 17 or later):

```
javac -encoding UTF-8 -d bin src/*.java
java -cp bin AssignmentTwo
```

`park_backup.txt` and `corrupted_backup.txt` are generated at runtime in
the working directory; they are ignored by git.

## Design highlights

- **Encapsulation**: private fields validated in constructors; data read
  through getters; no setters for identity data.
- **Inheritance**: `Person` -> `Staff`/`Visitor`; `Attraction` ->
  `Ride`/`Show`; shared state and behaviour written once.
- **Polymorphism**: the template method `Attraction.runCycle()` uses each
  subclass's `getRefusalReason()` rule; `staff.performInspection(...)` works
  on any Inspectable object.
- **Abstraction**: abstract `Person` and `Attraction` classes stop
  "generic" objects; the `Inspectable` interface is a contract shared by
  otherwise unrelated types.
- **Collections**: `Queue`/`LinkedList` (FIFO waiting line), `ArrayList`
  (visit history, duplicates allowed), `HashMap` (one-step lookup of an
  attraction by id), `HashSet` (distinct visitors park-wide).
- **I/O**: comma-separated records, `try-with-resources`, missing and
  corrupted files handled gracefully (bad lines skipped with a warning).
- **Concurrency**: `ExecutorService` worker pool, main waits via
  `awaitTermination`, park-wide total in an `AtomicInteger`.

## Professional practice

- Coding time was tracked with **WakaTime**.
- Progress is evidenced by the commit history of this GitHub repository.
