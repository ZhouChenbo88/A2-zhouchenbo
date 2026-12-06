/**
 * A ride attraction, such as a roller coaster or a merry-go-round.
 *
 * <p>A ride only runs a cycle when there is someone to serve: it refuses
 * to run - and reports why - if it has no operator, nobody is waiting,
 * or it is currently closed for inspection.</p>
 *
 * <p>Rides must be inspected by staff for technical/safety reasons, so
 * the class implements the {@link Inspectable} contract: while an
 * inspection is underway the ride is closed and cannot run a cycle.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** Minimum age a visitor must have to take this ride. */
    private final int minAge;

    /** True while an inspection is underway and the ride is closed. */
    private boolean closedForInspection = false;

    /** Result of the last inspection, for status reports. */
    private String lastInspectionResult = "not inspected yet";

    /**
     * Creates a ride.
     *
     * @param id            unique identifier, e.g. "RD-01"
     * @param name          display name
     * @param batchCapacity visitors served per cycle (must be positive)
     * @param minAge        minimum age to ride (must not be negative)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Ride(String id, String name, int batchCapacity, int minAge) {
        super(id, name, batchCapacity);
        if (minAge < 0) {
            throw new IllegalArgumentException("Minimum age must not be negative: " + minAge);
        }
        this.minAge = minAge;
    }

    /** @return the minimum age a visitor must have to take this ride */
    public int getMinAge() {
        return minAge;
    }

    /**
     * The ride's rule for running a cycle: it needs an operator, it must
     * not be closed for inspection, and - unlike a show - somebody must
     * actually be waiting, because a ride does nothing when its line is
     * empty.
     *
     * @return null if the cycle may run; otherwise the reason to refuse
     */
    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        if (isClosedForInspection()) {
            return "closed for inspection";
        }
        if (getWaitingLineCount() == 0) {
            return "no visitors waiting";
        }
        return null;
    }

    // ------------------------------------------------------------------
    // The Inspectable contract
    // ------------------------------------------------------------------

    /** Closes the ride while an inspection is underway; it cannot run cycles until the inspection is finished. */
    @Override
    public void closeForInspection() {
        closedForInspection = true;
        log("CLOSED for inspection - cannot run cycles until the inspection is finished");
    }

    /** Records the inspection outcome and reopens the ride. */
    @Override
    public void recordInspectionResult(boolean passed, String notes) {
        lastInspectionResult = (passed ? "PASSED" : "FAILED")
                + (notes == null || notes.isBlank() ? "" : " (" + notes + ")");
        closedForInspection = false;
        log("Inspection result recorded: " + lastInspectionResult + " - OPEN again");
    }

    /** @return true while an inspection is underway and the ride is closed */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /** @return a human-readable status report including the last inspection result */
    @Override
    public String getInspectionStatus() {
        return getName() + " [" + getId() + "]: "
                + (closedForInspection ? "CLOSED for inspection" : "open")
                + ", last inspection: " + lastInspectionResult;
    }

    /**
     * @return all details of this ride in a readable form
     */
    @Override
    public String toString() {
        return "Ride[id=" + getId() + ", name=" + getName()
                + ", capacity/cycle=" + getBatchCapacity() + ", minAge=" + minAge
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName()) + "]";
    }
}
