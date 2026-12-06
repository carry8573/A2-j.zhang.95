/**
 * The small formatting helpers used by the console output.
 *
 * <p>The demonstration prints a lot of different sections, and hand-writing the
 * same separators and column widths in every class would mean the output slowly
 * drifts out of line. These methods keep the shape of the report in one place.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public final class Report {

    /** Width of a label column in the two-column rows. */
    private static final int LABEL_WIDTH = 30;

    private Report() {
    }

    /**
     * Prints a section heading with a rule under it.
     *
     * @param title the heading
     */
    public static void heading(String title) {
        System.out.println();
        System.out.println(title);
        rule(title.length() + 4);
    }

    /**
     * Prints a smaller heading for a group inside a section.
     *
     * @param title the sub-heading
     */
    public static void subheading(String title) {
        System.out.println(title);
    }

    /**
     * Prints a line of dashes.
     *
     * @param width how many dashes
     */
    public static void rule(int width) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < width; i++) {
            line.append('-');
        }
        System.out.println(line.toString());
    }

    /**
     * Prints one label and value pair with the labels lined up.
     *
     * @param label the name of the value
     * @param value the value itself
     */
    public static void row(String label, String value) {
        System.out.println("   " + pad(label, LABEL_WIDTH) + " " + value);
    }

    /**
     * Prints a row of a simple three-column table.
     *
     * @param first  the first column
     * @param second the second column
     * @param third  the third column
     */
    public static void columns(String first, String second, String third) {
        System.out.println("   " + pad(first, 24) + pad(second, 10) + pad(third, 12));
    }

    /**
     * Pads text with spaces until it is at least the given width.
     *
     * @param text  the text to pad
     * @param width the smallest acceptable width
     * @return the padded text
     */
    private static String pad(String text, int width) {
        String value = (text == null) ? "" : text;
        StringBuilder padded = new StringBuilder(value);
        while (padded.length() < width) {
            padded.append(' ');
        }
        return padded.toString();
    }

    /**
     * Writes a count with the right singular or plural word, so the report says
     * "1 cycle" instead of "1 cycles".
     *
     * @param count how many there are
     * @param word  the thing being counted, in the singular
     * @return the count and the word, for example "1 cycle" or "3 cycles"
     */
    public static String plural(int count, String word) {
        if (count == 1) {
            return count + " " + word;
        }
        return count + " " + word + "s";
    }
}
