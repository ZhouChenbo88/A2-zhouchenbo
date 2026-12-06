import java.util.Comparator;

/**
 * Orders visitors by a second means, fully independent of the age-based
 * natural ordering from Part 1: name first (alphabetical, case
 * insensitive), and for visitors with the same name, age decides the
 * order.
 *
 * <p>Comparator is the additional mechanism for ordering on the second
 * set of attributes: it supplies an ordering that belongs to a
 * particular use (presenting the history) rather than to the visitor
 * class itself.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class VisitorNameAgeComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name; if the names are equal, by age.
     *
     * @param a the first visitor
     * @param b the second visitor
     * @return a negative number, zero or a positive number as the first
     *         visitor should come before, equals, or after the second
     */
    @Override
    public int compare(Visitor a, Visitor b) {
        int byName = a.getName().compareToIgnoreCase(b.getName());
        if (byName != 0) {
            return byName;
        }
        // same name: the additional attribute (age) decides the order
        return Integer.compare(a.getAge(), b.getAge());
    }
}
