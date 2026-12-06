/**
 * A member of staff who works at the theme park.
 *
 * <p>Staff members operate the park's attractions. Besides the shared
 * person data (id, name, age) a staff member holds a job role, which is
 * information appropriate to the staff role.</p>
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
     * @return all details of this staff member in a readable form
     */
    @Override
    public String toString() {
        return "Staff[id=" + getId() + ", name=" + getName()
                + ", age=" + getAge() + ", role=" + role + "]";
    }
}
