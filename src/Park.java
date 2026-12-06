import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the whole collection of the park's attractions at once (Part
 * 6) and the park-wide tally of visitors served (Part 8).
 *
 * <p>Collection choices:</p>
 * <ul>
 *   <li>Attractions live in a HashMap, which associates each identifier
 *       with the attraction it belongs to, so any attraction can be
 *       retrieved directly by its identifier in a single step instead of
 *       searching through every one.</li>
 *   <li>The distinct visitors served across the day are united in a
 *       HashSet: it holds no duplicates, and it recognises two visitor
 *       objects as the same person because Visitor overrides equals and
 *       hashCode. This differs from an attraction's history (a List),
 *       where the same visitor may legitimately appear more than once.</li>
 *   <li>The park-wide total is an AtomicInteger: every attraction
 *       updates it as it runs, and several attractions run at the same
 *       time in Part 8.</li>
 * </ul>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class Park {

    /** All attractions, keyed by unique identifier for one-step lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /**
     * Park-wide tally of visitors served, kept up to date as attractions
     * run. Every registered attraction updates this counter from its own
     * runCycle, possibly at the same time, hence AtomicInteger.
     */
    private final AtomicInteger totalVisitorsServed = new AtomicInteger(0);

    /**
     * Registers an attraction with the park. Identifiers are unique, so
     * registering a second attraction under an existing id is rejected.
     * The shared park-wide counter is wired into the attraction, so from
     * now on it updates the park total as it runs.
     *
     * @param attraction the attraction to register
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[PARK] Cannot register: no attraction given.");
            return;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[PARK] Cannot register " + attraction.getName()
                    + ": id " + attraction.getId() + " already exists.");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        attraction.setParkTotalCounter(totalVisitorsServed);
        System.out.println("[PARK] Registered attraction: " + attraction);
    }

    /**
     * Retrieves an attraction directly by its identifier - a single-step
     * lookup in the HashMap, no searching through every attraction.
     *
     * @param id the identifier to look up
     * @return the attraction with that id, or null if there is none
     */
    public Attraction findById(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("[PARK] Lookup '" + id + "': no such attraction.");
        } else {
            System.out.println("[PARK] Lookup '" + id + "': found " + found.getName() + ".");
        }
        return found;
    }

    /**
     * Reports, for each attraction, how many "seats" it has served so
     * far. The same visitor attending the attraction multiple times
     * counts as multiple seats, which the history (a List that allows
     * duplicates) records naturally.
     */
    public void reportSeatsServed() {
        System.out.println("[PARK] Seats served per attraction (same visitor again = another seat):");
        for (Attraction attraction : attractions.values()) {
            System.out.println("    " + attraction.getId() + " " + attraction.getName()
                    + ": " + attraction.getVisitorsServedCount() + " seats, "
                    + attraction.getCyclesRun() + " cycle(s)");
        }
    }

    /**
     * Reports how many distinct visitors the park has admitted across
     * all attractions: the same visitor attending more than once is only
     * ever counted once. All histories are united in a HashSet, which
     * removes duplicates based on Visitor's equals/hashCode.
     *
     * @return the number of distinct visitors served across the park
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getServedHistorySnapshot());
        }
        System.out.println("[PARK] Uniting all served visitors in a HashSet (duplicates counted once).");
        return distinct.size();
    }

    /** @return all registered attractions */
    public Collection<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * @return the park-wide total of visitors served, updated by every
     *         attraction as it runs (thread-safe)
     */
    public int getTotalVisitorsServed() {
        return totalVisitorsServed.get();
    }
}
