/**
 * A member of park staff. Staff operate attractions and can inspect anything
 * that is {@link Inspectable}, whether it is an attraction or a facility such
 * as a toilet.
 */
public class Staff {

    /** Staff ids contain digits only. */
    private final String id;

    private final String name;

    private final int age;

    /** The job the staff member does, for example "Ride Operator". */
    private final String role;

    /**
     * Creates a staff member.
     *
     * @param id   the identifier, digits only
     * @param name the staff member's name
     * @param age  the staff member's age in years
     * @param role the job title
     */
    public Staff(String id, String name, int age, String role) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.age = validateAge(age);
        this.role = validateRole(role);
    }

    /** Convenience constructor that uses "Attraction Operator" as the role. */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attraction Operator");
    }

    private static String validateId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("A staff id is required.");
        }
        for (int i = 0; i < id.length(); i++) {
            char character = id.charAt(i);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(
                        "A staff id must contain digits only, but was \"" + id + "\".");
            }
        }
        return id;
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A staff name is required.");
        }
        return name.trim();
    }

    private static int validateAge(int age) {
        if (age < 16 || age > 80) {
            throw new IllegalArgumentException("A staff age must be between 16 and 80.");
        }
        return age;
    }

    private static String validateRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("A staff role is required.");
        }
        return role.trim();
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

    public String getRole() {
        return role;
    }

    /**
     * Carries out an inspection on anything that honours the {@link Inspectable}
     * contract. The object is closed while the inspection runs and reopened
     * when it finishes.
     *
     * @param target  the ride, toilet or other inspectable object
     * @param outcome the result of the inspection
     */
    public void performInspection(Inspectable target, String outcome) {
        if (target == null) {
            System.out.println("Inspection refused: there is nothing to inspect.");
            return;
        }
        if (target.isUnderInspection()) {
            System.out.println("Inspection refused: " + target.getStatus()
                    + " is already being inspected.");
            return;
        }
        System.out.println(name + " (" + role + ") starts an inspection of " + target.getStatus() + ".");
        target.startInspection(name, "Routine safety inspection");
        System.out.println("   " + target.getStatus() + " is now closed and cannot be used.");
        target.completeInspection(outcome);
        System.out.println("   Inspection result recorded: " + outcome + ".");
        System.out.println("   " + target.getStatus() + " has been reopened.");
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Staff)) {
            return false;
        }
        Staff that = (Staff) other;
        return this.id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s (ID %s, age %d, role %s)", name, id, age, role);
    }

    /** The form used by the data file, values separated by a vertical bar. */
    public String toFileLine() {
        return id + "|" + name + "|" + age + "|" + role;
    }

    /**
     * Rebuilds a staff member from one line of the data file.
     *
     * @param line a line in the form id|name|age|role
     * @return the staff member
     * @throws IllegalArgumentException when the line is not in that form
     */
    public static Staff fromFileLine(String line) {
        String[] parts = LineFormat.splitFields(line);
        if (parts.length != 4) {
            throw new IllegalArgumentException("A staff line needs four values.");
        }
        int age;
        try {
            age = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("The age in a staff line is not a number.");
        }
        return new Staff(parts[0].trim(), parts[1].trim(), age, parts[3].trim());
    }
}
