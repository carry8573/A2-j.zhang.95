import java.util.List;

/**
 * A show, such as a live performance.
 *
 * <p>A show is an attraction but it is not {@link Inspectable}: performers on a
 * stage are not inspected for technical safety. A show runs a cycle whenever it
 * has an operator, whether or not anybody is waiting, and an empty performance
 * still counts as a cycle.</p>
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id        the identifier, digits only
     * @param name      the name of the show
     * @param batchSize how many visitors are admitted to one performance
     */
    public Show(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    /**
     * Runs one performance. The only reason a show refuses to run is a missing
     * operator.
     *
     * @return the number of visitors admitted
     */
    @Override
    public int runCycle() {
        if (!hasOperator()) {
            System.out.println("Show " + getName() + " cannot run: no operator is assigned.");
            return 0;
        }
        List<Visitor> served = serveBatch();
        countCycle();
        if (served.isEmpty()) {
            System.out.println("Show " + getName() + " performed to an empty house (cycle "
                    + getCyclesRun() + ").");
        } else {
            System.out.println("Show " + getName() + " admitted "
                    + describeServed(served) + " (" + served.size() + " visitors, cycle "
                    + getCyclesRun() + ").");
        }
        return served.size();
    }
}
