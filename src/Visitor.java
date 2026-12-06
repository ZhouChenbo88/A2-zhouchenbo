/**
 * A visitor of the theme park.
 *
 * <p>Visitors are the people who queue for and take part in attractions.
 * Besides the shared person data (id, name, age) a visitor holds a ticket
 * type, which is information appropriate to the visitor's role.</p>
 *
 * <p>The class implements {@link Comparable} so visitors can be ordered by
 * age directly through the visitor class (natural ordering). It also
 * overrides {@code equals} and {@code hashCode} based on the ID, so two
 * visitor objects with the same ID are recognised as the same person - the
 * collections used later in the system (HashSet, contains) rely on this.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Default ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "General";

    /** Type of admission ticket held by this visitor, e.g. "Annual Pass". */
    private final String ticketType;

    /**
     * Creates a visitor with an explicit ticket type.
     *
     * @param id         numeric identifier (digits only)
     * @param name       full name (must not be blank)
     * @param age        age in years (must not be negative)
     * @param ticketType ticket type (must not be blank)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.ticketType = ticketType;
    }

    /**
     * Convenience constructor: the ticket type defaults to
     * {@link #DEFAULT_TICKET_TYPE} ("General") when the caller does not
     * supply one.
     *
     * @param id   numeric identifier (digits only)
     * @param name full name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /** @return the ticket type of this visitor */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Natural ordering of visitors: by age, younger visitors first.
     *
     * @param other the visitor to compare this one with
     * @return a negative number, zero or a positive number as this visitor
     *         is younger, the same age, or older than the other visitor
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.getAge(), other.getAge());
    }

    /**
     * Two visitor objects refer to the same person when their IDs match.
     * This lets the system count the same visitor only once even if the
     * visitor is represented by different objects.
     *
     * @param obj the object to compare with
     * @return true if the other object is a visitor with the same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) obj;
        return this.getId().equals(other.getId());
    }

    /**
     * Must stay consistent with equals: two equal visitors produce the
     * same hash code, so hash-based collections find them in one step.
     *
     * @return the hash code of this visitor's ID
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * @return all details of this visitor in a readable form, so printing
     *         a visitor with System.out.println shows everything
     */
    @Override
    public String toString() {
        return "Visitor[id=" + getId() + ", name=" + getName()
                + ", age=" + getAge() + ", ticket=" + ticketType + "]";
    }
}
