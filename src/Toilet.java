/**
 * A park facility that is not an attraction but must still be inspected, for
 * example a toilet.
 *
 * <p>It shares no ancestor with {@link Attraction}; the only thing it has in
 * common with a ride is that staff can inspect it, and that is expressed by the
 * {@link Inspectable} interface. While the inspection runs the toilet is closed
 * and cannot be used.</p>
 */
public class Toilet implements Inspectable {

    private final String id;

    private final String name;

    private boolean underInspection;

    private String lastInspectionOutcome;

    /**
     * Creates a toilet.
     *
     * @param id   the identifier, digits only
     * @param name the location description, for example "Toilet near the gate"
     */
    public Toilet(String id, String name) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("A toilet id is required.");
        }
        for (int i = 0; i < id.length(); i++) {
            char character = id.charAt(i);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(
                        "A toilet id must contain digits only, but was \"" + id + "\".");
            }
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A toilet name is required.");
        }
        this.id = id;
        this.name = name.trim();
        this.underInspection = false;
        this.lastInspectionOutcome = "not inspected yet";
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLastInspectionOutcome() {
        return lastInspectionOutcome;
    }

    @Override
    public void startInspection(String inspectorName, String reason) {
        if (underInspection) {
            System.out.println(name + " is already being inspected.");
            return;
        }
        underInspection = true;
        System.out.println(name + " closed for inspection by " + inspectorName
                + " (" + reason + ").");
    }

    @Override
    public void completeInspection(String outcome) {
        if (!underInspection) {
            System.out.println(name + " is not under inspection.");
            return;
        }
        underInspection = false;
        lastInspectionOutcome = outcome;
        System.out.println(name + " reopened after inspection, result: " + outcome + ".");
    }

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    @Override
    public String getStatus() {
        String state = underInspection ? "closed for inspection" : "open";
        return name + " (" + state + ")";
    }

    @Override
    public String toString() {
        return name + " (ID " + id + ", facility)";
    }
}
