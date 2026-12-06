/**
 * A member of staff who works at the theme park.
 *
 * <p>Staff members operate the park's attractions and inspect the things
 * that must be inspected for safety. Besides the shared person data
 * (id, name, age) a staff member holds a job role, which is information
 * appropriate to the staff role.</p>
 *
 * <p>The {@link #performInspection(Inspectable, boolean, String)} method
 * accepts anything that implements the {@link Inspectable} contract - a
 * ride today, a toilet now, and in the future car parks or first-aid
 * stations - without the staff class knowing or caring what the object
 * actually is.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Staff extends Person {

    /** Default job role used when the caller does not supply one. */
    public static final String DEFAULT_ROLE = "Attendant";

    /** Job role of this staff member, e.g. "Ride Operator". */
    private final String role;

    /**
     * Creates a staff member with an explicit job role.
     *
     * @param id   numeric identifier (digits only)
     * @param name full name (must not be blank)
     * @param age  age in years (must not be negative)
     * @param role job role (must not be blank)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role must not be blank.");
        }
        this.role = role;
    }

    /**
     * Convenience constructor: the job role defaults to
     * {@link #DEFAULT_ROLE} ("Attendant") when the caller does not supply
     * one.
     *
     * @param id   numeric identifier (digits only)
     * @param name full name
     * @param age  age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /** @return the job role of this staff member */
    public String getRole() {
        return role;
    }

    /**
     * Inspects any object that can be inspected. The object is closed
     * while the inspection is underway, the outcome is recorded, and the
     * object reopens when the inspection is finished.
     *
     * @param target  the thing to inspect (a ride, a toilet, ...)
     * @param passed  whether the inspection passed
     * @param notes   free-text notes recorded together with the result
     */
    public void performInspection(Inspectable target, boolean passed, String notes) {
        System.out.println("[INSPECTION] " + getName() + " (staff id " + getId()
                + ") starts inspecting " + target.getName());
        target.closeForInspection();
        System.out.println("[INSPECTION] " + target.getName() + " is currently closed: "
                + target.isClosedForInspection());
        target.recordInspectionResult(passed, notes);
        System.out.println("[INSPECTION] " + target.getName() + " inspection finished: "
                + (passed ? "PASSED" : "FAILED") + " - object is open again");
    }

    /**
     * @return all details of this staff member in a readable form
     */
    @Override
    public String toString() {
        return "Staff[id=" + getId() + ", name=" + getName()
                + ", age=" + getAge() + ", role=" + role + "]";
    }
}
