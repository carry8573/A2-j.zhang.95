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
 * bar, so a line can be split with {@code String.split} when it is read back.
 * The first value of every line says what kind of record it is.</p>
 *
 * <p>Storage is not perfectly reliable, so reading never crashes the program:
 * a missing file, a file that cannot be opened and a malformed line are each
 * reported and skipped, and the rest of the park is still restored.</p>
 */
public class ParkStorage {

    /** The file the park is saved to. */
    private static final String DEFAULT_FILE = "park-data.txt";

    /** @return the default file name used by the demonstrations. */
    public static String getDefaultFile() {
        return DEFAULT_FILE;
    }

    /**
     * Writes the whole park to a file: the staff, the attractions, who operates
     * each one, and the visitors waiting for and served by each one.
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
        // try-with-resources closes the writer even if writing fails.
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("# Theme park data file");
            writer.println("# one record per line, values separated by |");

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

            System.out.println("Backup complete: park saved to " + file + ".");
            return true;
        } catch (IOException error) {
            System.out.println("Backup failed: the file could not be written (" + error.getMessage() + ").");
            return false;
        }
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
        if (!source.exists()) {
            System.out.println("Restore failed: " + file + " does not exist, so an empty park was used.");
            return park;
        }

        Map<String, Staff> staffById = new HashMap<String, Staff>();
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(source))) {
            String line = reader.readLine();
            int lineNumber = 0;
            while (line != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    try {
                        restoreLine(trimmed, park, staffById);
                    } catch (IllegalArgumentException error) {
                        skipped++;
                        System.out.println("   skipped line " + lineNumber + ": " + error.getMessage());
                    }
                }
                line = reader.readLine();
            }
        } catch (IOException error) {
            System.out.println("Restore failed: the file could not be read (" + error.getMessage() + ").");
            return park;
        }

        if (skipped > 0) {
            System.out.println("Restore finished with " + skipped + " skipped line(s); the rest of the park was kept.");
        } else {
            System.out.println("Restore complete: park loaded from " + file + ".");
        }
        return park;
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
