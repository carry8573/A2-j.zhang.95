/**
 * One safety inspection of one piece of equipment.
 *
 * <p>A record is created when an inspection starts and completed when the
 * outcome is known, so the log can show who looked at what, why, and what they
 * decided. The object never changes after it is completed, which keeps the log
 * honest: an entry cannot be rewritten later.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public class InspectionRecord {

    /** Which inspection this was for that item, starting at one. */
    private final int number;

    private final String staffName;

    private final String reason;

    private String outcome;

    private boolean finished;

    /**
     * Starts a record.
     *
     * @param number    the inspection number for this item
     * @param staffName the member of staff carrying out the inspection
     * @param reason    why the item was inspected
     */
    public InspectionRecord(int number, String staffName, String reason) {
        if (staffName == null || staffName.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection needs the name of the staff member.");
        }
        this.number = number;
        this.staffName = staffName.trim();
        this.reason = (reason == null) ? "no reason given" : reason.trim();
        this.outcome = "in progress";
        this.finished = false;
    }

    /**
     * Completes the record with the result of the inspection.
     *
     * @param result what the inspector decided, for example "passed"
     */
    public void complete(String result) {
        if (result == null || result.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection result is required.");
        }
        this.outcome = result.trim();
        this.finished = true;
    }

    public int getNumber() {
        return number;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getReason() {
        return reason;
    }

    public String getOutcome() {
        return outcome;
    }

    public boolean isFinished() {
        return finished;
    }

    @Override
    public String toString() {
        return String.format("#%d by %s (%s) - %s", number, staffName, reason, outcome);
    }
}
