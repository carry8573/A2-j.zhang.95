import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves a park to a text file and reads it back again.
 *
 * <p>One record is written per line and the values are separated by a vertical
 * bar. The first value of every line says what kind of record it is, and the
 * first record of the file is a version marker, so a later version of the
 * program can tell which layout it is looking at.</p>
 *
 * <p>Saving is done in two steps: the park is written to a temporary file and
 * only renamed to the real name once everything has been written. If the write
 * fails half way through, the previous backup is still intact instead of being
 * a half-written file.</p>
 *
 * <p>Reading never crashes the program. A missing file, a file that cannot be
 * opened and a malformed line are each recorded in a {@link RestoreReport} and
 * skipped, and the rest of the park is still restored.</p>
 */
public class ParkStorage {

    /** The file the park is saved to. */
    private static final String DEFAULT_FILE = "park-data.txt";

    /** The version written into the first record of every file. */
    public static final int FILE_VERSION = 2;

    /** The result of the most recent load. */
    private RestoreReport lastReport;

    /** @return the default file name used by the demonstrations. */
    public static String getDefaultFile() {
        return DEFAULT_FILE;
    }

    /**
     * @return the report produced by the most recent call to
     *         {@link #loadPark(String)}, or null when nothing has been loaded
     */
    public RestoreReport getLastReport() {
        return lastReport;
    }

    /**
     * Writes the whole park to a file: the version, the staff, the attractions,
     * who operates each one, and the visitors waiting for and served by each
     * one.
     *
     * @param park the park to save
     * @param file the file to write
     * @return true when the park was saved
     */
    public boolean savePark(Park park, String file) {
        if (park == null || file == null) {
            System.out.println("Backup failed: there is no park to save.");
            return false;
        }
        File temporary = new File(file + ".tmp");
        // try-with-resources closes the writer even if writing fails.
        try (PrintWriter writer = new PrintWriter(new FileWriter(temporary))) {
            writer.println("# Theme park data file");
            writer.println("# one record per line, values separated by |");
            writer.println("VERSION|" + FILE_VERSION);

            List<Staff> savedStaff = new ArrayList<Staff>();
            for (Attraction attraction : park.listAttractions()) {
                Staff operator = attraction.getOperator();
                if (operator != null && !savedStaff.contains(operator)) {
                    savedStaff.add(operator);
                }
            }
            for (Staff staffMember : savedStaff) {
                writer.println("STAFF|" + staffMember.toFileLine());
            }

            for (Attraction attraction : park.listAttractions()) {
                String kind = (attraction instanceof Ride) ? "RIDE" : "SHOW";
                String operatorId = (attraction.getOperator() == null)
                        ? "" : attraction.getOperator().getId();
                writer.println(kind + "|" + attraction.getId() + "|" + attraction.getName()
                        + "|" + attraction.getBatchSize() + "|" + operatorId + "|"
                        + attraction.getCyclesRun());
            }

            for (Attraction attraction : park.listAttractions()) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.println("LINE|" + attraction.getId() + "|" + visitor.toFileLine());
                }
            }

            for (Attraction attraction : park.listAttractions()) {
                for (Visitor visitor : attraction.getHistory()) {
                    writer.println("HISTORY|" + attraction.getId() + "|" + visitor.toFileLine());
                }
            }
        } catch (IOException error) {
            System.out.println("Backup failed: the file could not be written ("
                    + error.getMessage() + ").");
            return false;
        }

        File destination = new File(file);
        if (destination.exists() && !destination.delete()) {
            System.out.println("Backup failed: the old " + file + " could not be replaced.");
            return false;
        }
        if (!temporary.renameTo(destination)) {
            System.out.println("Backup failed: the temporary file could not be renamed to "
                    + file + ".");
            return false;
        }
        System.out.println("Backup complete: park saved to " + file
                + " (file version " + FILE_VERSION + ").");
        return true;
    }

    /**
     * Reads a park back from a file.
     *
     * @param file the file to read
     * @return the restored park, which is empty when nothing could be read
     */
    public Park loadPark(String file) {
        Park park = new Park();
        File source = new File(file);
        lastReport = new RestoreReport(0);
        if (!source.exists()) {
            System.out.println("Restore failed: " + file
                    + " does not exist, so an empty park was used.");
            return park;
        }

        Map<String, Staff> staffById = new HashMap<String, Staff>();

        try (BufferedReader reader = new BufferedReader(new FileReader(source))) {
            String line = reader.readLine();
            int lineNumber = 0;
            while (line != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    if (trimmed.startsWith("VERSION|")) {
                        readVersion(trimmed);
                    } else {
                        try {
                            restoreLine(trimmed, park, staffById);
                            lastReport.countRestored();
                        } catch (IllegalArgumentException error) {
                            lastReport.addSkipped(lineNumber, error.getMessage());
                        }
                    }
                }
                line = reader.readLine();
            }
        } catch (IOException error) {
            System.out.println("Restore failed: the file could not be read ("
                    + error.getMessage() + ").");
            return park;
        }

        if (lastReport.isClean()) {
            System.out.println("Restore complete: park loaded from " + file + ".");
        } else {
            System.out.println("Restore finished with " + lastReport.getSkippedCount()
                    + " skipped line(s); the rest of the park was kept.");
        }
        return park;
    }

    /**
     * Reads the version marker of the file.
     *
     * <p>An unknown version is not treated as an error: the reader keeps going
     * and simply reports which version it found, because the record types it
     * knows are still safe to read.</p>
     *
     * @param line the version record
     */
    private void readVersion(String line) {
        String[] parts = LineFormat.splitFields(line);
        if (parts.length != 2) {
            System.out.println("   the version record is malformed and was ignored");
            return;
        }
        int version = 0;
        try {
            version = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException error) {
            System.out.println("   the version number is not a number: " + parts[1]);
            return;
        }
        lastReport = new RestoreReport(version);
        if (version > FILE_VERSION) {
            System.out.println("   the file was written by a newer version (" + version
                    + "); unknown records will be skipped");
        }
    }

    /**
     * Restores one record from one line.
     *
     * @param line      the line to read
     * @param park      the park being rebuilt
     * @param staffById staff already restored, so operators can be attached
     * @throws IllegalArgumentException when the line is not in the expected form
     */
    private void restoreLine(String line, Park park, Map<String, Staff> staffById) {
        String[] parts = LineFormat.splitFields(line);
        String kind = parts[0];

        if ("STAFF".equals(kind)) {
            if (parts.length != 5) {
                throw new IllegalArgumentException("a staff record needs four values");
            }
            Staff staffMember = Staff.fromFileLine(parts[1] + "|" + parts[2] + "|" + parts[3] + "|" + parts[4]);
            staffById.put(staffMember.getId(), staffMember);
            return;
        }

        if ("RIDE".equals(kind) || "SHOW".equals(kind)) {
            if (parts.length != 6) {
                throw new IllegalArgumentException("an attraction record needs six values");
            }
            String id = parts[1].trim();
            String name = parts[2].trim();
            int batchSize = parseNumber(parts[3], "batch size");
            String operatorId = parts[4].trim();
            int cycles = parseNumber(parts[5], "cycle count");

            Attraction attraction = "RIDE".equals(kind)
                    ? new Ride(id, name, batchSize)
                    : new Show(id, name, batchSize);
            if (!operatorId.isEmpty() && staffById.containsKey(operatorId)) {
                attraction.assignOperatorQuietly(staffById.get(operatorId));
            }
            attraction.restoreCycles(cycles);
            park.registerQuietly(attraction);
            return;
        }

        if ("LINE".equals(kind) || "HISTORY".equals(kind)) {
            if (parts.length != 6) {
                throw new IllegalArgumentException("a visitor record needs four visitor values");
            }
            String attractionId = parts[1].trim();
            Visitor visitor = Visitor.fromFileLine(parts[2] + "|" + parts[3] + "|" + parts[4] + "|" + parts[5]);
            Attraction attraction = park.findQuietly(attractionId);
            if (attraction == null) {
                throw new IllegalArgumentException("unknown attraction id " + attractionId);
            }
            if ("LINE".equals(kind)) {
                attraction.restoreWaitingVisitor(visitor);
            } else {
                attraction.restoreServedVisitor(visitor);
            }
            return;
        }

        throw new IllegalArgumentException("unknown record type " + kind);
    }

    private int parseNumber(String text, String what) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("the " + what + " is not a number");
        }
    }
}
