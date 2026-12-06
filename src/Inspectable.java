/**
 * Contract shared by everything in the park that staff must inspect for
 * safety: rides today, toilets now, and in the future car parks and
 * first-aid stations.
 *
 * <p>Java interfaces provide a reusable contract for otherwise unrelated
 * types: a ride is an attraction, a toilet is a facility, and the two
 * share no common ancestor - yet both honour this contract, so a staff
 * member can inspect either of them through one and the same method
 * ({@code staff.performInspection(somethingThatCanBeInspected)}).</p>
 *
 * <p>The contract deliberately contains only inspection behaviour:
 * recording the outcome, reporting the status, and being closed while an
 * inspection is underway. Anything specific to running an attraction has
 * no place here - a toilet must honour the same contract as a ride.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Closes this object while an inspection is underway, so it cannot be
     * used until the inspection is finished (a ride will refuse to run a
     * cycle, a toilet cannot be used).
     */
    void closeForInspection();

    /**
     * Records the outcome of an inspection and reopens the object.
     *
     * @param passed whether the inspection passed
     * @param notes  free-text notes recorded together with the result
     */
    void recordInspectionResult(boolean passed, String notes);

    /** @return true while an inspection is underway and the object is closed */
    boolean isClosedForInspection();

    /** @return a human-readable status report including the last inspection result */
    String getInspectionStatus();

    /** @return the display name used in reports and log messages */
    String getName();
}
