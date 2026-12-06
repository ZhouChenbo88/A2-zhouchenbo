/**
 * A toilet block in the park - a facility, not an attraction.
 *
 * <p>Toilets have nothing else in common with a ride: they form no
 * waiting line, serve no batches of visitors, and are not run by an
 * operator. They do, however, share one idea with rides: they must be
 * inspected by staff for safety. By implementing the same
 * {@link Inspectable} contract as a ride - without sharing any common
 * ancestor with it - a member of staff can inspect either of them
 * through one and the same method, and future inspectable things (car
 * parks, first-aid stations) can join the contract the same way.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** Display name / location label, e.g. "North Gate Toilets". */
    private final String name;

    /** True while an inspection is underway and the toilet is closed. */
    private boolean closedForInspection = false;

    /** Result of the last inspection, for status reports. */
    private String lastInspectionResult = "not inspected yet";

    /**
     * Creates a toilet block.
     *
     * @param name display name or location label (must not be blank)
     * @throws IllegalArgumentException if the name is invalid
     */
    public Toilet(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Toilet name must not be blank.");
        }
        this.name = name;
    }

    /** Closes the toilet while an inspection is underway. */
    @Override
    public void closeForInspection() {
        closedForInspection = true;
        System.out.println("[TOILET] " + name
                + " CLOSED for inspection - visitors cannot use it until the inspection is finished");
    }

    /** Records the inspection outcome and reopens the toilet. */
    @Override
    public void recordInspectionResult(boolean passed, String notes) {
        lastInspectionResult = (passed ? "PASSED" : "FAILED")
                + (notes == null || notes.isBlank() ? "" : " (" + notes + ")");
        closedForInspection = false;
        System.out.println("[TOILET] " + name + " inspection result recorded: "
                + lastInspectionResult + " - OPEN again");
    }

    /** @return true while an inspection is underway and the toilet is closed */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /** @return a human-readable status report including the last inspection result */
    @Override
    public String getInspectionStatus() {
        return name + ": " + (closedForInspection ? "CLOSED for inspection" : "open")
                + ", last inspection: " + lastInspectionResult;
    }

    /** @return the display name of this toilet block */
    @Override
    public String getName() {
        return name;
    }

    /**
     * @return all details of this toilet block in a readable form
     */
    @Override
    public String toString() {
        return "Toilet[name=" + name + ", "
                + (closedForInspection ? "CLOSED for inspection" : "open")
                + ", last inspection: " + lastInspectionResult + "]";
    }
}
