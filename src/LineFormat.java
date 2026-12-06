import java.util.ArrayList;
import java.util.List;

/**
 * Small helper that breaks one line of the data file into its values.
 *
 * <p>The data file keeps one record per line and separates the values with a
 * vertical bar, for example {@code 1001|Amy|22|Adult}. This class does that
 * splitting with a plain loop instead of a regular expression, so the code only
 * uses the string handling covered in the unit.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 1.0
 */
public final class LineFormat {

    /** The character used between two values in the data file. */
    private static final char SEPARATOR = '|';

    /** This class only holds a static helper, so it is never instantiated. */
    private LineFormat() {
    }

    /**
     * Splits one line into its values.
     *
     * <p>Empty pieces are kept, because an empty value in the file should be
     * reported as a bad line rather than quietly dropped.</p>
     *
     * @param line the line to split
     * @return the values in the order they appear on the line
     */
    public static String[] splitFields(String line) {
        if (line == null) {
            throw new IllegalArgumentException("A line cannot be null.");
        }
        List<String> values = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (character == SEPARATOR) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        values.add(current.toString());
        String[] result = new String[values.size()];
        for (int index = 0; index < values.size(); index++) {
            result[index] = values.get(index);
        }
        return result;
    }
}
