import java.util.Objects;

/**
 * A person who visits the park, queues for attractions and is served by them.
 *
 * <p>The state is validated in the constructor so a visitor can never exist
 * with an invalid id, an empty name or a negative age. All fields are final,
 * which makes a visitor immutable: once created it always represents the same
 * person.</p>
 *
 * <p>Two visitors are considered the same person when their ids match. That is
 * what lets a {@link java.util.HashSet} keep the park-wide count of distinct
 * visitors correct even when somebody attends several attractions.</p>
 */
public class Visitor implements Comparable<Visitor> {

    /** Visitor ids contain digits only. */
    private final String id;

    private final String name;

    private final int age;

    /** The kind of ticket the visitor holds, for example "Adult". */
    private final String ticketType;

    /**
     * Creates a visitor.
     *
     * @param id         the identifier, digits only
     * @param name       the visitor's name
     * @param age        the visitor's age in years
     * @param ticketType the ticket the visitor holds
     */
    public Visitor(String id, String name, int age, String ticketType) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.age = validateAge(age);
        this.ticketType = validateTicketType(ticketType);
    }

    /** Convenience constructor that uses "Adult" when no ticket is supplied. */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Adult");
    }

    private static String validateId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("A visitor id is required.");
        }
        for (int i = 0; i < id.length(); i++) {
            char character = id.charAt(i);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(
                        "A visitor id must contain digits only, but was \"" + id + "\".");
            }
        }
        return id;
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A visitor name is required.");
        }
        return name.trim();
    }

    private static int validateAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("A visitor age must be between 0 and 120.");
        }
        return age;
    }

    private static String validateTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("A ticket type is required.");
        }
        return ticketType.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, and by name when two visitors are the same age.
     * The park uses this ordering when management asks to see the visit history
     * sorted by age.
     */
    @Override
    public int compareTo(Visitor other) {
        if (this.age < other.age) {
            return -1;
        }
        if (this.age > other.age) {
            return 1;
        }
        return this.name.compareTo(other.name);
    }

    /**
     * Two visitor objects are the same person when they carry the same id.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor that = (Visitor) other;
        return this.id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s (ID %s, age %d, ticket %s)", name, id, age, ticketType);
    }

    /** The form used by the data file, values separated by a vertical bar. */
    public String toFileLine() {
        return id + "|" + name + "|" + age + "|" + ticketType;
    }

    /**
     * Rebuilds a visitor from one line of the data file.
     *
     * @param line a line in the form id|name|age|ticket
     * @return the visitor
     * @throws IllegalArgumentException when the line is not in that form
     */
    public static Visitor fromFileLine(String line) {
        String[] parts = LineFormat.splitFields(line);
        if (parts.length != 4) {
            throw new IllegalArgumentException("A visitor line needs four values.");
        }
        int age;
        try {
            age = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("The age in a visitor line is not a number.");
        }
        return new Visitor(parts[0].trim(), parts[1].trim(), age, parts[3].trim());
    }
}
