import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * A short set of checks that proves the main rules actually hold.
 *
 * <p>Running the demonstration shows that the program produces output; it does
 * not show that the output is correct. These checks call the classes directly
 * and compare what they return with what the rules say, so a change that breaks
 * the first-in first-out order, the duplicate check or the synchronized counter
 * fails loudly instead of quietly producing different printouts.</p>
 *
 * <p>Nothing here uses a testing library: each check is a comparison and a
 * message, which is all that is needed to be sure the behaviour is right.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public final class SelfCheck {

    /** How many checks have passed so far. */
    private static int passed;

    private SelfCheck() {
    }

    /**
     * Runs every check.
     *
     * @return how many checks passed
     * @throws IllegalStateException when one of the rules does not hold
     */
    public static int runAll() {
        passed = 0;

        checkFirstInFirstOut();
        checkPeekAndClear();
        checkDuplicateAttractionRejected();
        checkRideNeedsOperator();
        checkShowRunsToAnEmptyHouse();
        checkBusiestAttractionFirst();
        checkInspectionLog();
        checkVisitorEquality();
        checkTicketOfficeDoesNotOversell();
        checkDamagedFileIsSkipped();

        System.out.println("All " + passed + " checks passed.");
        return passed;
    }

    /* ------------------------------------------------------------------ */
    /* The individual checks                                              */
    /* ------------------------------------------------------------------ */

    private static void checkFirstInFirstOut() {
        Ride ride = new Ride("900", "Check Ride", 2);
        Visitor first = new Visitor("901", "First", 20, "Adult");
        Visitor second = new Visitor("902", "Second", 21, "Adult");
        ride.addToWaitingLine(first);
        ride.addToWaitingLine(second);
        Visitor served = ride.takeNextFromLine();
        check(served != null && served.equals(first), "the waiting line serves the first visitor first");
        check(ride.getWaitingCount() == 1, "one visitor is still waiting");
    }

    private static void checkPeekAndClear() {
        Ride ride = new Ride("910", "Check Ride", 2);
        Visitor first = new Visitor("911", "First", 20, "Adult");
        Visitor second = new Visitor("912", "Second", 21, "Adult");
        ride.addToWaitingLine(first);
        ride.addToWaitingLine(second);
        Visitor peeked = ride.peekNext();
        check(peeked != null && peeked.equals(first), "peek shows the first visitor");
        check(ride.getWaitingCount() == 2, "peeking does not remove anybody");
        int cleared = ride.clearWaitingLine();
        check(cleared == 2 && ride.getWaitingCount() == 0, "clearing removes the whole line");
    }

    private static void checkDuplicateAttractionRejected() {
        Park park = new Park();
        boolean rejected = false;
        try {
            park.register(new Ride("920", "First Copy", 2));
            park.register(new Ride("920", "Second Copy", 2));
        } catch (ParkException error) {
            rejected = true;
        }
        check(rejected, "a duplicate attraction id is rejected with a ParkException");
        check(park.getAttractionCount() == 1, "the park still holds one attraction after the rejection");
    }

    private static void checkRideNeedsOperator() {
        Ride ride = new Ride("930", "Check Ride", 2);
        ride.addToWaitingLine(new Visitor("931", "Rider", 20, "Adult"));
        check(ride.runCycle() == 0, "a ride with no operator serves nobody");
        check(ride.getCyclesRun() == 0, "a refused cycle is not counted");
    }

    private static void checkShowRunsToAnEmptyHouse() {
        Show show = new Show("940", "Check Show", 2);
        show.assignOperator(new Staff("941", "Operator", 30));
        check(show.runCycle() == 0, "a show admits nobody when the house is empty");
        check(show.getCyclesRun() == 1, "an empty performance still counts as a cycle");
    }

    private static void checkBusiestAttractionFirst() {
        Park park = new Park();
        Ride quiet = new Ride("950", "Quiet Ride", 3);
        Ride busy = new Ride("951", "Busy Ride", 3);
        addVisitors(quiet, 1);
        addVisitors(busy, 2);
        quiet.assignOperator(new Staff("952", "Operator", 30));
        busy.assignOperator(new Staff("953", "Operator", 31));
        quiet.runCycle();
        busy.runCycle();
        List<Attraction> ordered = new ArrayList<Attraction>();
        ordered.add(quiet);
        ordered.add(busy);
        Collections.sort(ordered, new BusiestFirstComparator());
        check(ordered.get(0).getName().equals("Busy Ride"), "the busiest attraction sorts first");
    }

    private static void checkInspectionLog() {
        Ride ride = new Ride("960", "Check Ride", 2);
        ride.startInspection("Sam Patel", "annual check");
        ride.completeInspection("passed");
        check(ride.getInspectionCount() == 1, "the inspection is kept in the log");
        check("passed".equals(ride.getLastInspectionOutcome()), "the last result is remembered");

        Toilet toilet = new Toilet("961", "Check Toilet");
        toilet.startInspection("Sam Patel", "cleaning check");
        toilet.completeInspection("clean");
        check(toilet.getInspectionCount() == 1, "a facility keeps its own inspection log");
    }

    private static void checkVisitorEquality() {
        Visitor one = new Visitor("970", "Amy Chen", 24, "Adult");
        Visitor two = new Visitor("970", "Someone Else", 55, "Child");
        check(one.equals(two), "two visitor objects with the same id are the same visitor");
        check(one.hashCode() == two.hashCode(), "equal visitors have equal hash codes");
        Set<Visitor> set = new HashSet<Visitor>();
        set.add(one);
        set.add(two);
        check(set.size() == 1, "a HashSet keeps only one copy of the same visitor");
    }

    private static void checkTicketOfficeDoesNotOversell() {
        final TicketOffice office = new TicketOffice("Main gate", 60);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int seller = 0; seller < 2; seller++) {
            pool.submit(new Runnable() {
                @Override
                public void run() {
                    for (int attempt = 0; attempt < 50; attempt++) {
                        office.sellTicket();
                    }
                }
            });
        }
        pool.shutdown();
        try {
            pool.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            System.out.println("The ticket check was interrupted.");
        }
        check(office.getSold() == 60, "two sellers never sell more tickets than the window holds");
    }

    private static void checkDamagedFileIsSkipped() {
        String file = "self-check-park.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("VERSION|2");
            writer.println("STAFF|980|Check Operator|30|Ride Operator");
            writer.println("RIDE|981|Check Ride|2|980|1");
            writer.println("RIDE|982|Broken Ride|not a number|980|1");
        } catch (IOException error) {
            System.out.println("Could not create the check file: " + error.getMessage());
        }
        ParkStorage storage = new ParkStorage();
        Park park = storage.loadPark(file);
        RestoreReport report = storage.getLastReport();
        check(park.getAttractionCount() == 1, "the good attraction is restored");
        check(report.getSkippedCount() == 1, "the damaged line is reported as skipped");
        check(report.getVersion() == 2, "the file version is read from the header");
        File created = new File(file);
        if (created.exists()) {
            created.delete();
        }
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * Fails the program when a rule does not hold.
     *
     * @param condition the rule being checked
     * @param message   what the rule says
     */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Check failed: " + message);
        }
        passed++;
        System.out.println("   ok: " + message);
    }

    /**
     * Puts a number of visitors in the line of an attraction.
     *
     * @param attraction the attraction
     * @param howMany    how many visitors to add
     */
    private static void addVisitors(Attraction attraction, int howMany) {
        for (int i = 0; i < howMany; i++) {
            attraction.addToWaitingLine(new Visitor("99" + i, "Guest" + i, 20 + i));
        }
    }
}
