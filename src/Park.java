import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The whole park: every attraction it runs and the park-wide visitor figures.
 *
 * <p>The attractions are held in a {@link HashMap} keyed by attraction id, so
 * management can go straight to one attraction without searching through the
 * whole collection. The distinct visitors are held in a {@link HashSet}: adding
 * the same visitor twice has no effect, which is exactly the rule that a
 * visitor who attends several attractions only counts once.</p>
 *
 * <p>The park-wide total of served visitors is updated by attractions that may
 * be running at the same time, so the counter is only changed inside a
 * synchronized method.</p>
 */
public class Park {

    /** Attraction id to attraction. Fast lookup by key. */
    private final Map<String, Attraction> attractions;

    /** Visitors already served across the park, with no duplicates. */
    private final Set<Visitor> distinctVisitors;

    /** Total seats served across all attractions, kept up to date as they run. */
    private long totalServed;

    /** Creates an empty park. */
    public Park() {
        this.attractions = new HashMap<String, Attraction>();
        this.distinctVisitors = new HashSet<Visitor>();
        this.totalServed = 0L;
    }

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to add
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            System.out.println("No attraction was registered.");
            return;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("Attraction id " + attraction.getId()
                    + " is already registered, so it was not added again.");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("Registered " + attraction.getName()
                + " with the park (id " + attraction.getId() + ").");
    }

    /**
     * Registers an attraction without printing a message, used when a saved
     * park is being restored.
     *
     * @param attraction the attraction to add
     */
    public void registerQuietly(Attraction attraction) {
        if (attraction != null && !attractions.containsKey(attraction.getId())) {
            attractions.put(attraction.getId(), attraction);
        }
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * @param id the identifier to look for
     * @return the attraction, or null when the park has none with that id
     */
    public Attraction findById(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("No attraction is registered with id " + id + ".");
        } else {
            System.out.println("Found attraction " + found.getName() + " for id " + id + ".");
        }
        return found;
    }

    /**
     * Looks an attraction up without printing a message, used when a saved park
     * is being restored.
     *
     * @param id the identifier to look for
     * @return the attraction, or null when there is none with that id
     */
    public Attraction findQuietly(String id) {
        return attractions.get(id);
    }

    /**
     * @return every attraction in the park
     */
    public Collection<Attraction> getAttractions() {
        return new ArrayList<Attraction>(attractions.values());
    }

    /**
     * Reports how many seats each attraction has served so far.
     */
    public void reportVisitorCounts() {
        System.out.println("Seats served by each attraction:");
        if (attractions.isEmpty()) {
            System.out.println("   the park has no attractions");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("   " + attraction.getName() + ": "
                    + attraction.getHistoryCount() + " seats, "
                    + attraction.getCyclesRun() + " cycles");
        }
    }

    /**
     * Counts the distinct visitors the park has admitted, rebuilding the set
     * from the history of every attraction.
     *
     * @return the number of distinct visitors
     */
    public int countDistinctVisitors() {
        distinctVisitors.clear();
        for (Attraction attraction : attractions.values()) {
            for (Visitor visitor : attraction.getHistory()) {
                distinctVisitors.add(visitor);
            }
        }
        return distinctVisitors.size();
    }

    /**
     * Reports the park-wide figures.
     */
    public void reportParkSummary() {
        int distinct = countDistinctVisitors();
        System.out.println("Park summary:");
        System.out.println("   attractions: " + attractions.size());
        System.out.println("   distinct visitors admitted: " + distinct);
        System.out.println("   total seats served: " + getTotalServed());
    }

    /**
     * Adds to the park-wide total of served visitors. The method is
     * synchronized so that two attractions running at the same time cannot lose
     * an update to the shared counter.
     *
     * @param seats the number of visitors served in one cycle
     */
    public synchronized void addServed(int seats) {
        totalServed += seats;
    }

    /**
     * @return the park-wide total of visitors served
     */
    public synchronized long getTotalServed() {
        return totalServed;
    }

    /**
     * @return the distinct visitors currently known to the park
     */
    public Set<Visitor> getDistinctVisitors() {
        return new HashSet<Visitor>(distinctVisitors);
    }

    /** @return the number of attractions registered with the park. */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * @param id the identifier to test
     * @return true when an attraction with that id is registered
     */
    public boolean contains(String id) {
        return attractions.containsKey(id);
    }

    /**
     * @return the attractions as a list, used when saving the park to storage
     */
    public List<Attraction> listAttractions() {
        return new ArrayList<Attraction>(attractions.values());
    }
}
