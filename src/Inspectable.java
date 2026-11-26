/**
 * Anything in the park that a member of staff can inspect for safety.
 *
 * <p>A ride is an attraction and can be inspected, a toilet is not an
 * attraction and can still be inspected, and in the future car parks and
 * first-aid stations will be inspectable as well. Those types share no
 * common ancestor, so the contract is written as an interface rather than
 * as a method on the attraction superclass.</p>
 *
 * <p>While an inspection is underway the object is closed: it cannot be
 * used or operated until the inspection is finished and the object is
 * opened again.</p>
 */
public interface Inspectable {

    /**
     * Starts an inspection and closes the object for the duration.
     *
     * @param inspectorName the staff member carrying out the inspection
     * @param reason        why the inspection is taking place
     */
    void startInspection(String inspectorName, String reason);

    /**
     * Finishes the inspection, records the result and reopens the object.
     *
     * @param outcome the result of the inspection, for example "passed"
     */
    void completeInspection(String outcome);

    /**
     * @return true while an inspection is in progress and the object is closed
     */
    boolean isUnderInspection();

    /**
     * @return a short readable description of the object and its state
     */
    String getStatus();
}
