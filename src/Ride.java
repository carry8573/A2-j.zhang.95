import java.util.List;

/**
 * A ride, such as a roller coaster.
 *
 * <p>A ride is an attraction and is also {@link Inspectable}. It only runs a
 * cycle when it has an operator, when at least one visitor is waiting, and when
 * it is not closed for a safety inspection.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private boolean underInspection;

    private String lastInspectionOutcome;

    /**
     * Creates a ride.
     *
     * @param id        the identifier, digits only
     * @param name      the name of the ride
     * @param batchSize how many visitors ride in one cycle
     */
    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
        this.underInspection = false;
        this.lastInspectionOutcome = "not inspected yet";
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
        lastInspectionOutcome = outcome;
        System.out.println("Ride " + getName() + " reopened after inspection, result: "
                + outcome + ".");
    }

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    public String getLastInspectionOutcome() {
        return lastInspectionOutcome;
    }

    @Override
    public String getStatus() {
        String state = underInspection ? "closed for inspection" : "open";
        return "ride " + getName() + " (" + state + ")";
    }
}
