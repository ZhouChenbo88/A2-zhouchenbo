/**
 * Abstract base class for every person connected with the theme park.
 *
 * <p>Person holds the information that staff members and visitors share:
 * a numeric identifier, a name and an age. The class is abstract because
 * the park only ever deals with specific kinds of people (staff or
 * visitors), never with a "generic person".</p>
 *
 * <p>Encapsulation: every field is private and final. Values are validated
 * once, in the constructor, so a Person can never exist in an invalid
 * state. External code reads the data through getters only; there are no
 * setters, because a person's identity data does not change during the
 * day the system models.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public abstract class Person {

    /** Unique identifier of the person. Must consist of digits only. */
    private final String id;

    /** Full name of the person. */
    private final String name;

    /** Age of the person in completed years. Must not be negative. */
    private final int age;

    /**
     * Creates a person after validating every value.
     *
     * @param id   numeric identifier (digits only)
     * @param name full name (must not be blank)
     * @param age  age in years (must not be negative)
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Person(String id, String name, int age) {
        if (id == null || id.isEmpty() || !isAllDigits(id)) {
            throw new IllegalArgumentException("ID must consist of digits only: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative: " + age);
        }
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * Checks that every character of the given text is a digit.
     *
     * @param text the text to check
     * @return true if the text is non-empty and consists of digits only
     */
    private static boolean isAllDigits(String text) {
        for (char c : text.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    /** @return the numeric identifier of this person */
    public String getId() {
        return id;
    }

    /** @return the full name of this person */
    public String getName() {
        return name;
    }

    /** @return the age of this person in years */
    public int getAge() {
        return age;
    }
}
