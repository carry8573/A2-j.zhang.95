import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The shared machinery of every attraction in the park.
 *
 * <p>An attraction has an identifier, a name, a waiting line, a record of the
 * visitors it has served, an operator and a batch size, and it can run a
 * cycle. All of that is written once here so that a ride and a show only have
 * to supply the part that really differs: the rule that decides whether a
 * cycle may run.</p>
 *
 * <p>The class is abstract because a "generic attraction" is not a thing the
 * park has. Only the specific kinds, {@link Ride} and {@link Show}, can be
 * created.</p>
 */
public abstract class Attraction {

    /** Attraction ids contain digits only. */
    private final String id;

    private final String name;

    /**
     * The waiting line. A {@link LinkedList} used as a {@link Queue} keeps the
     * order in which visitors joined and lets the first one out quickly, which
     * is exactly first-in first-out behaviour.
     */
    private final Queue<Visitor> waitingLine;

    /**
     * The visitors this attraction has served. A {@link ArrayList} is used
     * because the history keeps growing, the same visitor may legitimately
     * appear more than once, and management wants to walk through it and sort
     * it in different ways.
     */
    private final List<Visitor> history;

    /** The maximum number of visitors served in one cycle. */
    private final int batchSize;

    private Staff operator;

    private int cyclesRun;

    /**
     * Creates an attraction.
     *
     * @param id        the identifier, digits only
     * @param name      the name of the attraction
     * @param batchSize how many visitors are served in one cycle
     */
    protected Attraction(String id, String name, int batchSize) {
        this.id = validateId(id);
        this.name = validateName(name);
        if (batchSize <= 0) {
            throw new IllegalArgumentException("A batch size must be greater than zero.");
        }
        this.batchSize = batchSize;
        this.waitingLine = new LinkedList<Visitor>();
        this.history = new ArrayList<Visitor>();
        this.cyclesRun = 0;
    }

    private static String validateId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("An attraction id is required.");
        }
        for (int i = 0; i < id.length(); i++) {
            char character = id.charAt(i);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(
                        "An attraction id must contain digits only, but was \"" + id + "\".");
            }
        }
        return id;
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction name is required.");
        }
        return name.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public Staff getOperator() {
        return operator;
    }

    public int getCyclesRun() {
        return cyclesRun;
    }

    public int getWaitingCount() {
        return waitingLine.size();
    }

    public int getHistoryCount() {
        return history.size();
    }

    /** A read-only view of the waiting line, in the order visitors joined. */
    public List<Visitor> getWaitingVisitors() {
        return new ArrayList<Visitor>(waitingLine);
    }

    /** A read-only view of the visit history. */
    public List<Visitor> getHistory() {
        return new ArrayList<Visitor>(history);
    }

    /* ------------------------------------------------------------------ */
    /* Part 3 - the waiting line                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining the line
     */
    public void addToWaitingLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Nobody joined " + name + ": no visitor was supplied.");
            return;
        }
        waitingLine.add(visitor);
        System.out.println(visitor.getName() + " joined the line for " + name
                + " (" + waitingLine.size() + " waiting).");
    }

    /**
     * Removes and returns the visitor who has been waiting longest.
     *
     * @return the next visitor, or null when nobody is waiting
     */
    public Visitor takeNextFromLine() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("The line for " + name + " is empty, so there is nobody to serve.");
        } else {
            System.out.println(next.getName() + " left the line for " + name
                    + " (" + waitingLine.size() + " still waiting).");
        }
        return next;
    }

    /** Prints every waiting visitor in the order they joined. */
    public void displayWaitingLine() {
        System.out.println("Waiting line for " + name + " (" + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("   nobody is waiting");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("   " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Shows who is next without removing anybody from the line. Management uses
     * this to see the queue without disturbing it.
     *
     * @return the visitor at the front of the line, or null when it is empty
     */
    public Visitor peekNext() {
        return waitingLine.peek();
    }

    /**
     * Empties the waiting line, for example when an attraction closes early.
     *
     * @return how many visitors were removed
     */
    public int clearWaitingLine() {
        int removed = waitingLine.size();
        waitingLine.clear();
        System.out.println("Cleared " + removed + " visitor(s) from the line for " + name + ".");
        return removed;
    }

    /**
     * The average number of visitors served per cycle, which is one of the
     * figures the park report shows.
     *
     * @return the average, or zero when no cycle has run yet
     */
    public double getAveragePerCycle() {
        if (cyclesRun == 0) {
            return 0.0;
        }
        return (double) history.size() / (double) cyclesRun;
    }

    /* ------------------------------------------------------------------ */
    /* Part 4 - the visit history                                         */
    /* ------------------------------------------------------------------ */

    /**
     * Records that this attraction has served a visitor.
     *
     * @param visitor the visitor who was served
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            return;
        }
        history.add(visitor);
    }

    /**
     * @param visitor the visitor to look for
     * @return true when this visitor already appears in the history
     */
    public boolean hasVisited(Visitor visitor) {
        return history.contains(visitor);
    }

    /** Prints the history in the order visitors were served. */
    public void displayHistory() {
        System.out.println("Visit history for " + name + " (" + history.size() + " visits):");
        if (history.isEmpty()) {
            System.out.println("   no visitors have been served yet");
            return;
        }
        for (Visitor visitor : history) {
            System.out.println("   " + visitor);
        }
    }

    /** Prints the history ordered by age, using Visitor's natural ordering. */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<Visitor>(history);
        Collections.sort(sorted);
        System.out.println("Visit history for " + name + " ordered by age:");
        for (Visitor visitor : sorted) {
            System.out.println("   " + visitor);
        }
    }

    /**
     * Prints the history ordered by name and, for visitors with the same name,
     * by ticket type. This ordering is separate from age and is supplied by a
     * {@link java.util.Comparator}.
     */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> sorted = new ArrayList<Visitor>(history);
        Collections.sort(sorted, new VisitorNameComparator());
        System.out.println("Visit history for " + name + " ordered by name then ticket:");
        for (Visitor visitor : sorted) {
            System.out.println("   " + visitor);
        }
    }

    /* ------------------------------------------------------------------ */
    /* Part 2 and 5 - operator and cycles                                 */
    /* ------------------------------------------------------------------ */

    /**
     * Assigns the member of staff who runs this attraction.
     *
     * @param staffMember the operator
     */
    public void assignOperator(Staff staffMember) {
        if (staffMember == null) {
            System.out.println("No operator was assigned to " + name + ".");
            return;
        }
        this.operator = staffMember;
        System.out.println(staffMember.getName() + " is now operating " + name + ".");
    }

    /**
     * Assigns an operator without printing a message, used when a saved park is
     * restored.
     *
     * @param staffMember the operator
     */
    public void assignOperatorQuietly(Staff staffMember) {
        if (staffMember != null) {
            this.operator = staffMember;
        }
    }

    /** Removes the current operator, if there is one. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println(name + " has no operator to remove.");
            return;
        }
        System.out.println(operator.getName() + " stopped operating " + name + ".");
        this.operator = null;
    }

    /**
     * @return true when an operator is currently assigned
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Removes up to {@link #getBatchSize()} visitors from the front of the
     * waiting line and records them in the history.
     *
     * @return the visitors that were served
     */
    protected List<Visitor> serveBatch() {
        List<Visitor> served = new ArrayList<Visitor>();
        for (int i = 0; i < batchSize; i++) {
            Visitor next = waitingLine.poll();
            if (next == null) {
                break;
            }
            served.add(next);
            history.add(next);
        }
        return served;
    }

    /**
     * Runs one cycle of this attraction and reports what happened.
     *
     * <p>Each kind of attraction supplies its own rule by overriding this
     * method: a ride refuses to run when nobody is waiting, a show runs even
     * to an empty house.</p>
     *
     * @return the number of visitors served in this cycle
     */
    public abstract int runCycle();

    /** Records that a cycle has completed. */
    protected void countCycle() {
        cyclesRun++;
    }

    /**
     * Puts a visitor back into the waiting line without printing a message.
     * It is used when a saved park is restored, where the progress messages
     * would only add noise.
     *
     * @param visitor the visitor to restore
     */
    public void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waitingLine.add(visitor);
        }
    }

    /**
     * Puts a visitor back into the history without printing a message.
     *
     * @param visitor the visitor to restore
     */
    public void restoreServedVisitor(Visitor visitor) {
        if (visitor != null) {
            history.add(visitor);
        }
    }

    /**
     * Sets the number of cycles already run, used when a saved park is restored.
     *
     * @param cycles the number of cycles
     */
    public void restoreCycles(int cycles) {
        if (cycles >= 0) {
            this.cyclesRun = cycles;
        }
    }

    /** Describes the batch of served visitors as a readable list of names. */
    protected String describeServed(List<Visitor> served) {
        if (served.isEmpty()) {
            return "nobody";
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < served.size(); i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(served.get(i).getName());
        }
        return text.toString();
    }

    /** @return the visitors served by any attraction kind, used by the park. */
    public Collection<Visitor> servedVisitors() {
        return new ArrayList<Visitor>(history);
    }

    @Override
    public String toString() {
        String operatorName = (operator == null) ? "none" : operator.getName();
        return String.format("%s (ID %s, batch %d, waiting %d, served %d, cycles %d, operator %s)",
                name, id, batchSize, waitingLine.size(), history.size(), cyclesRun, operatorName);
    }
}
