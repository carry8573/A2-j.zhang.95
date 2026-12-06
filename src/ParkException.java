/**
 * A problem the park can report to the code that called it.
 *
 * <p>Not every bad situation is a programming mistake. Asking the park to
 * register an attraction id that is already taken, or asking a ticket window to
 * sell more tickets than it has left, are things the program is expected to
 * handle rather than crash on. Those cases are signalled with this checked
 * exception so the caller has to decide what to do, while a genuinely wrong
 * argument (a null name, a negative age) still throws
 * {@link IllegalArgumentException}.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public class ParkException extends Exception {

    /** Kept so the class matches the usual exception shape. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong, in plain words
     */
    public ParkException(String message) {
        super(message);
    }

    /**
     * Creates the exception and keeps the original cause, so the reason a
     * restore failed is not lost.
     *
     * @param message what went wrong
     * @param cause   the exception that caused it
     */
    public ParkException(String message, Throwable cause) {
        super(message, cause);
    }
}
