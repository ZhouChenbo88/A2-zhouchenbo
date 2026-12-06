/**
 * A ride attraction, such as a roller coaster or a merry-go-round.
 *
 * <p>A ride only runs a cycle when there is someone to serve: it refuses
 * to run - and reports why - if it has no operator or nobody is
 * waiting.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Ride extends Attraction {

    /** Minimum age a visitor must have to take this ride. */
    private final int minAge;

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
     * The ride's rule for running a cycle: it needs an operator, and -
     * unlike a show - somebody must actually be waiting, because a ride
     * does nothing when its line is empty.
     *
     * @return null if the cycle may run; otherwise the reason to refuse
     */
    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        if (getWaitingLineCount() == 0) {
            return "no visitors waiting";
        }
        return null;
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
