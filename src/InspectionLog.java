import java.util.ArrayList;
import java.util.List;

/**
 * The inspections carried out on one item, oldest first.
 *
 * <p>Both a {@link Ride} and a {@link Toilet} have to remember what has happened
 * to them, and neither can inherit that from the other. Instead of copying the
 * code into both classes, each one holds its own log and asks it to do the work.
 * That is composition: an object that needs behaviour it cannot inherit simply
 * owns something that provides it.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public class InspectionLog {

    /** Fixed wording for an item that has never been looked at. */
    private static final String NEVER_INSPECTED = "not inspected yet";

    private final List<InspectionRecord> records;

    /** Creates an empty log. */
    public InspectionLog() {
        this.records = new ArrayList<InspectionRecord>();
    }

    /**
     * Opens a new record and keeps it in the log.
     *
     * @param staffName the inspector
     * @param reason    why the inspection is happening
     * @return the record that was started
     */
    public InspectionRecord start(String staffName, String reason) {
        InspectionRecord record = new InspectionRecord(records.size() + 1, staffName, reason);
        records.add(record);
        return record;
    }

    /**
     * Completes the record that is still open.
     *
     * @param result what the inspector decided
     * @return true when there was an open record to complete
     */
    public boolean completeLast(String result) {
        InspectionRecord open = findOpenRecord();
        if (open == null) {
            return false;
        }
        open.complete(result);
        return true;
    }

    /**
     * @return the record still in progress, or null when there is none
     */
    public InspectionRecord findOpenRecord() {
        for (int i = records.size() - 1; i >= 0; i--) {
            InspectionRecord record = records.get(i);
            if (!record.isFinished()) {
                return record;
            }
        }
        return null;
    }

    /** @return how many inspections have been started on this item. */
    public int count() {
        return records.size();
    }

    /**
     * @return the result of the most recent completed inspection
     */
    public String getLastOutcome() {
        for (int i = records.size() - 1; i >= 0; i--) {
            InspectionRecord record = records.get(i);
            if (record.isFinished()) {
                return record.getOutcome();
            }
        }
        return NEVER_INSPECTED;
    }

    /**
     * Prints every inspection carried out on an item.
     *
     * @param itemName the item the log belongs to
     */
    public void display(String itemName) {
        System.out.println("Inspection log for " + itemName + " (" + records.size() + "):");
        if (records.isEmpty()) {
            System.out.println("   never inspected");
            return;
        }
        for (InspectionRecord record : records) {
            System.out.println("   " + record);
        }
    }
}
