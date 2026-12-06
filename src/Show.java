/**
 * A show attraction, such as a live performance.
 *
 * <p>A show runs a cycle whenever it has an operator, whether or not
 * anyone is waiting: a performance goes ahead even to an empty house,
 * and an empty performance still counts as a cycle. This is the
 * essential difference from a ride, and it is expressed in exactly one
 * place: this class's {@link #getRefusalReason()} rule.</p>
 *
 * <p>A show - just performers on a stage - need not be inspected, so the
 * class deliberately does not implement the Inspectable contract.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Show extends Attraction {

    /** Duration of one performance, in minutes. */
    private final int durationMinutes;

    /**
     * Creates a show.
     *
     * @param id              unique identifier, e.g. "SH-01"
     * @param name            display name
     * @param batchCapacity   visitors admitted per performance (must be positive)
     * @param durationMinutes duration of one performance (must be positive)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Show(String id, String name, int batchCapacity, int durationMinutes) {
        super(id, name, batchCapacity);
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /** @return the duration of one performance, in minutes */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * The show's rule for running a cycle: it needs an operator, and that
     * is all - the queue being empty does not stop a performance.
     *
     * @return null if the cycle may run (even to an empty house);
     *         otherwise the reason to refuse
     */
    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        return null;
    }

    /**
     * @return all details of this show in a readable form
     */
    @Override
    public String toString() {
        return "Show[id=" + getId() + ", name=" + getName()
                + ", capacity/performance=" + getBatchCapacity()
                + ", duration=" + durationMinutes + "min"
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName()) + "]";
    }
}
