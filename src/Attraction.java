import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Abstract common core of every attraction in the park: rides and shows.
 *
 * <p>Every attraction - whatever kind it is - shares the same core: an
 * identifier, a name, a waiting line, a record of who it has served, an
 * operator, and the ability to serve a batch of visitors. All of that
 * shared state and behaviour lives here, written once, so every kind of
 * attraction can access it. The class is abstract because the park only
 * runs specific kinds of attractions (rides and shows); making it abstract
 * also stops anyone from creating a "generic attraction" that is none of
 * the specific kinds.</p>
 *
 * <p>Rides and shows share the waiting-line and served-history machinery
 * but decide whether a cycle may run in completely different ways. The
 * template method {@link #runCycle()} holds the shared machinery, while
 * each subclass supplies its own rule through
 * {@link #getRefusalReason()}.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public abstract class Attraction {

    /** Unique identifier of the attraction, e.g. "RD-01". The park looks attractions up by it. */
    private final String id;

    /** Display name of the attraction, e.g. "Thunder Coaster". */
    private final String name;

    /** Maximum number of visitors served in one cycle. Different attractions serve different numbers. */
    private final int batchCapacity;

    /** Number of cycles this attraction has run during the day. */
    private int cyclesRun;

    /** Staff member operating this attraction; null means none is assigned. */
    private Staff operator;

    /**
     * Waiting line (Part 3): visitors are served strictly in the order
     * they joined, with no fixed limit. A Queue (FIFO) models this
     * behaviour most naturally.
     */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /**
     * Visit history (Part 4): grows as visitors are served and has no
     * fixed size. A List is appropriate because the same visitor may
     * legitimately appear more than once, having been served on several
     * cycles, and the serve order is worth keeping.
     */
    private final List<Visitor> servedHistory = new ArrayList<>();

    /**
     * Shared park-wide tally of visitors served (Part 8). The park wires
     * this counter into every attraction; each attraction updates it as
     * it runs. AtomicInteger because several attractions update it at the
     * same time.
     */
    private AtomicInteger parkTotalServed;

    /**
     * Creates an attraction after validating every value.
     *
     * @param id            unique identifier (must not be blank)
     * @param name          display name (must not be blank)
     * @param batchCapacity visitors served per cycle (must be positive)
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Attraction(String id, String name, int batchCapacity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Attraction id must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (batchCapacity <= 0) {
            throw new IllegalArgumentException("Batch capacity must be positive: " + batchCapacity);
        }
        this.id = id;
        this.name = name;
        this.batchCapacity = batchCapacity;
    }

    // ------------------------------------------------------------------
    // Operator management (Part 2)
    // ------------------------------------------------------------------

    /**
     * Assigns a staff member as the operator of this attraction. An
     * attraction cannot serve a cycle without an operator.
     *
     * @param staff the staff member to operate this attraction
     * @throws IllegalArgumentException if the staff member is null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Operator must not be null.");
        }
        this.operator = staff;
        log("Operator assigned: " + staff.getName() + " (staff id " + staff.getId() + ")");
    }

    /** Removes the current operator, if one is assigned. */
    public void removeOperator() {
        if (operator == null) {
            log("No operator to remove.");
            return;
        }
        log("Operator " + operator.getName() + " removed.");
        this.operator = null;
    }

    /** @return the operator of this attraction, or null if none is assigned */
    public Staff getOperator() {
        return operator;
    }

    // ------------------------------------------------------------------
    // The waiting line (Part 3)
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line. Visitors decide for
     * themselves whether to join, so the line has no fixed limit.
     *
     * @param visitor the visitor joining the line
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            log("Cannot join the line: no visitor given.");
            return;
        }
        waitingLine.offer(visitor);
        log("Visitor joined the waiting line: " + visitor.getName()
                + " (position " + waitingLine.size() + ")");
    }

    /**
     * Removes and returns the visitor who should be served next: the one
     * who joined first (FIFO).
     *
     * @return the next visitor, or null if the line is empty
     */
    public Visitor serveNextFromLine() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            log("Cannot serve next visitor - the waiting line is empty.");
        } else {
            log("Next visitor to be served: " + next.getName()
                    + " (" + waitingLine.size() + " still waiting)");
        }
        return next;
    }

    /** Displays all waiting visitors in the order they joined. */
    public void displayWaitingLine() {
        if (waitingLine.isEmpty()) {
            log("Waiting line is empty.");
            return;
        }
        log("Waiting line (" + waitingLine.size() + " waiting, in join order):");
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    /** @return the number of visitors currently waiting in the line */
    public int getWaitingLineCount() {
        return waitingLine.size();
    }

    /**
     * @return a defensive copy of the waiting line, in join order (used
     *         by the park reports and by the backup in Part 7)
     */
    public List<Visitor> getWaitingLineSnapshot() {
        return new ArrayList<>(waitingLine);
    }

    // ------------------------------------------------------------------
    // The visit history (Part 4)
    // ------------------------------------------------------------------

    /**
     * Records that this attraction has served the given visitor. The same
     * visitor may appear more than once in the history, having been
     * served on several cycles.
     *
     * @param visitor the visitor to record
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            log("Cannot record visit: no visitor given.");
            return;
        }
        servedHistory.add(visitor);
        log("Visit recorded: " + visitor.getName()
                + " (history size: " + servedHistory.size() + ")");
    }

    /**
     * Checks whether a particular visitor already appears in the history.
     * The check uses {@code Visitor.equals} (ID-based), so a different
     * object representing the same person is recognised.
     *
     * @param visitor the visitor to look for
     * @return true if the visitor appears in the history
     */
    public boolean hasServed(Visitor visitor) {
        if (visitor == null) {
            log("History check: no visitor given.");
            return false;
        }
        boolean served = servedHistory.contains(visitor);
        log("History check: " + visitor.getName()
                + (served ? " HAS been served" : " has NOT been served"));
        return served;
    }

    /** @return how many visitors are in the history (duplicates included) */
    public int getVisitorsServedCount() {
        return servedHistory.size();
    }

    /**
     * @return a defensive copy of the visit history, in serve order
     */
    public List<Visitor> getServedHistorySnapshot() {
        return new ArrayList<>(servedHistory);
    }

    /** Displays the whole history in the order visitors were served. */
    public void displayHistory() {
        if (servedHistory.isEmpty()) {
            log("Visit history is empty.");
            return;
        }
        log("Visit history (" + servedHistory.size() + " entries, in serve order):");
        printVisitorList(servedHistory);
    }

    /**
     * Displays the history ordered by visitor age (youngest first). The
     * natural ordering from Part 1 (Visitor implements Comparable) is the
     * key ingredient; sorting works on a copy so the serve order of the
     * history itself is kept.
     */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted);        // natural ordering: by age
        log("Visit history sorted by age (youngest first):");
        printVisitorList(sorted);
    }

    /**
     * Displays the history ordered by a second, independent means: name
     * first, and for visitors with the same name, age decides the order.
     * A Comparator supplies this ordering, fully independent of age.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted, new VisitorNameAgeComparator());
        log("Visit history sorted by name, then age:");
        printVisitorList(sorted);
    }

    /** Prints a list of visitors, one per line, indented. */
    private void printVisitorList(List<Visitor> visitors) {
        for (Visitor visitor : visitors) {
            System.out.println("    - " + visitor);
        }
    }

    // ------------------------------------------------------------------
    // Running a cycle (Part 5)
    // ------------------------------------------------------------------

    /**
     * Runs a single cycle: the shared machinery for every attraction,
     * written once. First the attraction checks whether a cycle may run
     * at all; if not, it refuses and reports why. When a cycle runs, it
     * takes the appropriate number of visitors from the front of the
     * waiting line, moves them into the history, and records that another
     * cycle has run. Finally the shared park-wide total is updated.
     *
     * <p>Each kind of attraction supplies its own rule for running a
     * cycle through {@link #getRefusalReason()}: a ride refuses unless
     * someone is waiting, a show goes ahead even to an empty house.</p>
     */
    public final void runCycle() {
        String reason = getRefusalReason();
        if (reason != null) {
            log("Cycle REFUSED: " + reason);
            return;
        }
        log("Cycle #" + (cyclesRun + 1) + " starting, operated by "
                + operator.getName() + " (batch size " + batchCapacity + ")");
        int taken = 0;
        while (taken < batchCapacity && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            servedHistory.add(visitor);
            taken++;
            System.out.println("    " + visitor.getName()
                    + " leaves the line, is served, and is recorded in the history");
        }
        cyclesRun++;
        log("Cycle #" + cyclesRun + " completed - served " + taken
                + " visitor(s); seats served so far: " + servedHistory.size());
        if (parkTotalServed != null) {
            parkTotalServed.addAndGet(taken);   // thread-safe update of the park-wide total
        }
    }

    /**
     * The subclass rule for whether a cycle may run right now.
     *
     * @return null if the cycle may run; otherwise the reason why the
     *         attraction refuses to run
     */
    protected abstract String getRefusalReason();

    /** @return the number of cycles this attraction has run today */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Restores the cycle counter (used when loading a park from a backup
     * file in Part 7).
     *
     * @param cyclesRun the number of cycles already run
     */
    public void setCyclesRun(int cyclesRun) {
        this.cyclesRun = cyclesRun;
    }

    // ------------------------------------------------------------------
    // Shared park-wide counter (Part 8)
    // ------------------------------------------------------------------

    /**
     * Wires the shared park-wide tally of visitors served into this
     * attraction. The park (Part 8) connects every attraction to one
     * AtomicInteger; from then on every attraction updates the total as
     * it runs.
     *
     * @param counter the shared, thread-safe park-wide counter
     */
    public void setParkTotalCounter(AtomicInteger counter) {
        this.parkTotalServed = counter;
    }

    // ------------------------------------------------------------------
    // Getters and logging
    // ------------------------------------------------------------------

    /** @return the unique identifier of this attraction */
    public String getId() {
        return id;
    }

    /** @return the display name of this attraction */
    public String getName() {
        return name;
    }

    /** @return the maximum number of visitors served in one cycle */
    public int getBatchCapacity() {
        return batchCapacity;
    }

    /**
     * Prefixes every message with this attraction's id, so the console
     * output shows at a glance which attraction did what.
     *
     * @param message the message to print
     */
    protected void log(String message) {
        System.out.println("[" + id + "] " + message);
    }
}
