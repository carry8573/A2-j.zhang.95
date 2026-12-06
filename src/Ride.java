import java.util.List;

/**
 * A ride, such as a roller coaster.
 *
 * <p>A ride is an attraction and is also {@link Inspectable}. It only runs a
 * cycle when it has an operator, when at least one visitor is waiting, and when
 * it is not closed for a safety inspection.</p>
 */
public class Ride extends Attraction implements Inspectable {

    /** Every inspection this ride has had, oldest first. */
    private final InspectionLog inspections;

    private boolean underInspection;

    /**
     * Creates a ride.
     *
     * @param id        the identifier, digits only
     * @param name      the name of the ride
     * @param batchSize how many visitors ride in one cycle
     */
    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
        this.inspections = new InspectionLog();
        this.underInspection = false;
    }

    /**
     * Runs one cycle of the ride.
     *
     * <p>The ride refuses to run, and says why, when it has no operator, when
     * it is closed for inspection, or when nobody is waiting.</p>
     *
     * @return the number of visitors served
     */
    @Override
    public int runCycle() {
        if (!hasOperator()) {
            System.out.println("Ride " + getName() + " cannot run: no operator is assigned.");
            return 0;
        }
        if (underInspection) {
            System.out.println("Ride " + getName() + " cannot run: it is closed for inspection.");
            return 0;
        }
        if (getWaitingCount() == 0) {
            System.out.println("Ride " + getName() + " cannot run: nobody is waiting.");
            return 0;
        }
        List<Visitor> served = serveBatch();
        countCycle();
        System.out.println("Ride " + getName() + " dispatched with "
                + describeServed(served) + " (" + served.size() + " riders, cycle "
                + getCyclesRun() + ").");
        return served.size();
    }

    @Override
    public void startInspection(String inspectorName, String reason) {
        if (underInspection) {
            System.out.println("Ride " + getName() + " is already being inspected.");
            return;
        }
        underInspection = true;
        inspections.start(inspectorName, reason);
        System.out.println("Ride " + getName() + " closed for inspection by "
                + inspectorName + " (" + reason + ").");
    }

    @Override
    public void completeInspection(String outcome) {
        if (!underInspection) {
            System.out.println("Ride " + getName() + " is not under inspection.");
            return;
        }
        underInspection = false;
        inspections.completeLast(outcome);
        System.out.println("Ride " + getName() + " reopened after inspection, result: "
                + outcome + ".");
    }

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    /** @return the result of the most recent inspection. */
    public String getLastInspectionOutcome() {
        return inspections.getLastOutcome();
    }

    /** @return how many inspections have been started on this ride. */
    public int getInspectionCount() {
        return inspections.count();
    }

    /** Prints every inspection this ride has had. */
    public void displayInspectionLog() {
        inspections.display("Ride " + getName());
    }

    @Override
    public String getStatus() {
        String state = underInspection ? "closed for inspection" : "open";
        return "ride " + getName() + " (" + state + ")";
    }
}
