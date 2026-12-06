/**
 * The ticket window at the gate.
 *
 * <p>Two seller threads take tickets from the same window at the same time, so
 * the number sold is shared state. The counter is only changed inside a
 * synchronized method: without that, two threads could read the same value,
 * both add one and write it back, and one sale would disappear. This is the
 * small, complete example of why synchronization exists.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public class TicketOffice {

    private final String name;

    private final int capacity;

    private int sold;

    /**
     * Creates a ticket window.
     *
     * @param name     the name of the window
     * @param capacity how many tickets it may sell
     */
    public TicketOffice(String name, int capacity) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A ticket window needs a name.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("A ticket window needs a capacity above zero.");
        }
        this.name = name.trim();
        this.capacity = capacity;
        this.sold = 0;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    /**
     * Sells one ticket if there is one left.
     *
     * <p>The whole check-then-update is synchronized, so two threads cannot both
     * pass the check on the last ticket.</p>
     *
     * @return true when a ticket was sold, false when the window is sold out
     */
    public synchronized boolean sellTicket() {
        if (sold >= capacity) {
            return false;
        }
        sold++;
        return true;
    }

    /** @return how many tickets have been sold. */
    public synchronized int getSold() {
        return sold;
    }

    /** @return how many tickets are left. */
    public synchronized int getRemaining() {
        return capacity - sold;
    }

    @Override
    public String toString() {
        return name + " (" + getSold() + " of " + capacity + " sold)";
    }
}
