import java.util.ArrayList;
import java.util.List;

/**
 * What happened while a saved park was being read back.
 *
 * <p>Returning the park alone hides the interesting part: a restore that
 * recovered eight records and skipped two is very different from a clean one,
 * even though both hand back a usable park. The report keeps the counts and the
 * reason for every skipped line so the demonstration can print them and the
 * program can decide whether to warn the user.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public class RestoreReport {

    private final int version;

    private int restored;

    private final List<String> skippedLines;

    /**
     * Creates an empty report.
     *
     * @param version the version number found in the file, or zero when the file
     *                had no version header
     */
    public RestoreReport(int version) {
        this.version = version;
        this.restored = 0;
        this.skippedLines = new ArrayList<String>();
    }

    /** Records that one line was read successfully. */
    public void countRestored() {
        restored++;
    }

    /**
     * Records a line that could not be used.
     *
     * @param lineNumber which line of the file it was
     * @param reason     why it was skipped
     */
    public void addSkipped(int lineNumber, String reason) {
        skippedLines.add("line " + lineNumber + ": " + reason);
    }

    public int getVersion() {
        return version;
    }

    public int getRestored() {
        return restored;
    }

    public int getSkippedCount() {
        return skippedLines.size();
    }

    /**
     * @return a copy of the reasons, so the caller cannot change the report
     */
    public List<String> getSkippedLines() {
        return new ArrayList<String>(skippedLines);
    }

    /** @return true when every line was read successfully. */
    public boolean isClean() {
        return skippedLines.isEmpty();
    }

    /** Prints the report in a form that can be read in the console. */
    public void display() {
        System.out.println("Restore report:");
        System.out.println("   file version: " + (version == 0 ? "none (treated as version 1)" : version));
        System.out.println("   records restored: " + restored);
        System.out.println("   lines skipped: " + skippedLines.size());
        for (String reason : skippedLines) {
            System.out.println("      " + reason);
        }
    }
}
