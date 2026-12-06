import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
     * <p>A duplicate id is a normal thing to get wrong while using the system,
     * so it is reported with a checked {@link ParkException} that the caller has
     * to deal with, rather than a message the caller can silently ignore.</p>
     *
     * @param attraction the attraction to add
     * @throws ParkException when an attraction with the same id is already here
     */
    public void register(Attraction attraction) throws ParkException {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required.");
        }
        if (attractions.containsKey(attraction.getId())) {
            throw new ParkException("Attraction id " + attraction.getId()
                    + " is already registered, so " + attraction.getName()
                    + " was not added.");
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
                    + Report.plural(attraction.getHistoryCount(), "seat") + ", "
                    + Report.plural(attraction.getCyclesRun(), "cycle"));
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
     * Prints a table of how every attraction is doing: how many cycles it has
     * run, how many seats it has served and what that averages per cycle.
     *
     * <p>The attractions are put in a list and sorted with a
     * {@link java.util.Comparator} that compares the number of seats served, so
     * the busiest attraction is listed first. This is a different ordering from
     * the one used for visitors, which is why it is a Comparator rather than
     * Comparable: the class cannot know in advance how it will be sorted.</p>
     */
    public void reportStatistics() {
        Report.heading("Park statistics");
        List<Attraction> ordered = listAttractions();
        Collections.sort(ordered, new BusiestFirstComparator());
        Report.columns("Attraction", "Cycles", "Seats served");
        for (Attraction attraction : ordered) {
            Report.columns(attraction.getName(),
                    String.valueOf(attraction.getCyclesRun()),
                    String.valueOf(attraction.getHistoryCount()));
        }
        Report.rule(48);
        Report.row("attractions", String.valueOf(attractions.size()));
        Report.row("seats served in total", String.valueOf(countServedSeats()));
        Report.row("distinct visitors admitted", String.valueOf(countDistinctVisitors()));
        Attraction busiest = findBusiest();
        Report.row("busiest attraction", (busiest == null) ? "none" : busiest.getName());
    }

    /**
     * Adds up the history of every attraction, which gives the same total as the
     * synchronized counter but is rebuilt from the data instead of being kept.
     *
     * @return the number of seats served across the park
     */
    public int countServedSeats() {
        int seats = 0;
        for (Attraction attraction : attractions.values()) {
            seats = seats + attraction.getHistoryCount();
        }
        return seats;
    }

    /**
     * @return the attraction that has served the most visitors, or null when the
     *         park has no attractions
     */
    public Attraction findBusiest() {
        List<Attraction> ordered = listAttractions();
        if (ordered.isEmpty()) {
            return null;
        }
        Collections.sort(ordered, new BusiestFirstComparator());
        return ordered.get(0);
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
