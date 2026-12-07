import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demonstrates the theme park system, one section for each part of the
 * assessment.
 *
 * <p>The park has no user interface, so this class is the only way the system is
 * ever exercised: it creates the objects, drives them through their behaviour
 * and prints what happened. Every section below is labelled so the console
 * output can be followed part by part.</p>
 *
 * <p><b>Student:</b> Jiarui Zhang (25259638), MySCU username j.zhang.95<br>
 * <b>Unit:</b> PROG2004 Object Oriented Programming, Assessment 2<br>
 * <b>Project:</b> A2-j.zhang.95<br>
 * <b>Repository:</b> https://github.com/carry8573/A2-j.zhang.95<br>
 * <b>Video:</b> https://scuonline-my.sharepoint.com/:v:/g/personal/j_zhang_95_student_scu_edu_au/IQDehEGH0eOeQJ_uR3j4bIqQAWF1a7u9jDZPUDVdRS-R_g4?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&amp;e=f5v9pJ</p>
 *
 * <p><b>GenAI declaration (this unit classifies Assessment 2 as Level 2):</b>
 * I acknowledge that I have used Generative AI tools to complete this
 * assessment in accordance with the conditions outlined in the Assessment
 * Brief. I used DeepSeek to research ideas, to assist my learning of the Java
 * concepts taught in the unit, and to assist with debugging by checking my
 * understanding of the program's behaviour. My use of the tool was limited to
 * those purposes, which are the three uses the brief permits at Level 2.</p>
 */
public class AssignmentTwo {

    /** This class is only ever used through its static methods. */
    private AssignmentTwo() {
    }

    /**
     * Runs the eight demonstrations.
     *
     * @param args not used
     */
    public static void main(String[] args) {

        System.out.println("==================================================");
        System.out.println(" PROG2004 Assessment 2 - Theme Park System");
        System.out.println("==================================================");

        /* ============================================================== */
        /* PART 1 - MODELLING THE PARK'S PEOPLE                           */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 1: the park's people -------------------------------");

        Staff rideOperator = new Staff("101", "Tom Lee", 28, "Ride Operator");
        Staff showOperator = new Staff("102", "Maria Gomez", 34, "Show Operator");
        Staff inspector = new Staff("103", "Sam Patel", 45);

        Visitor amy = new Visitor("201", "Amy Chen", 24, "Adult");
        Visitor ben = new Visitor("202", "Ben Carter", 12, "Child");
        Visitor cara = new Visitor("203", "Cara Ng", 24, "Concession");

        System.out.println("Staff:");
        System.out.println("   " + rideOperator);
        System.out.println("   " + showOperator);
        System.out.println("   " + inspector);
        System.out.println("Visitors:");
        System.out.println("   " + amy);
        System.out.println("   " + ben);
        System.out.println("   " + cara);

        // Visitors have a natural ordering (by age) because Visitor implements
        // Comparable, so Collections.sort can order them directly.
        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(amy);
        visitors.add(ben);
        visitors.add(cara);
        Collections.sort(visitors);
        System.out.println("Visitors ordered by age:");
        for (Visitor visitor : visitors) {
            System.out.println("   " + visitor);
        }

        Visitor amyAgain = new Visitor("201", "Amy Chen", 24, "Adult");
        System.out.println("Amy and a second object with id 201 are the same visitor: "
                + amy.equals(amyAgain));

        /* ============================================================== */
        /* PART 2 - MODELLING THE PARK'S ATTRACTIONS                      */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 2: attractions and inspections ---------------------");

        Ride coaster = new Ride("301", "Thunder Coaster", 2);
        Show acrobatShow = new Show("302", "Acrobat Show", 3);
        Toilet toilet = new Toilet("401", "Toilet near the gate");

        System.out.println("Created " + coaster);
        System.out.println("Created " + acrobatShow);
        System.out.println("Created " + toilet);

        coaster.assignOperator(rideOperator);
        acrobatShow.assignOperator(showOperator);
        coaster.removeOperator();
        coaster.assignOperator(rideOperator);

        // The same method inspects a ride and a toilet: both honour the
        // Inspectable contract, even though they share no superclass.
        inspector.performInspection(coaster, "passed");
        inspector.performInspection(toilet, "passed");

        // Show what "closed during an inspection" means in practice.
        coaster.startInspection(inspector.getName(), "Annual technical check");
        System.out.println("Coaster state during the inspection: " + coaster.getStatus());
        coaster.runCycle();
        coaster.completeInspection("passed");

        // Both kinds of equipment keep a log of every inspection, even though
        // they share no superclass: the log is owned, not inherited.
        coaster.displayInspectionLog();
        toilet.displayInspectionLog();

        /* ============================================================== */
        /* PART 3 - THE WAITING LINE                                      */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 3: the waiting line --------------------------------");

        coaster.addToWaitingLine(amy);
        coaster.addToWaitingLine(ben);
        coaster.addToWaitingLine(cara);
        coaster.displayWaitingLine();

        Visitor servedNext = coaster.takeNextFromLine();
        System.out.println("The next visitor to be served was " + servedNext.getName() + ".");
        coaster.displayWaitingLine();
        coaster.takeNextFromLine();
        coaster.takeNextFromLine();
        coaster.takeNextFromLine();

        // Management can look at the queue and empty it without serving anybody.
        coaster.addToWaitingLine(amy);
        coaster.addToWaitingLine(ben);
        Visitor peeked = coaster.peekNext();
        System.out.println("Who is next without leaving the line: "
                + (peeked == null ? "nobody" : peeked.getName()));
        System.out.println("Still waiting: " + coaster.getWaitingCount());
        coaster.clearWaitingLine();
        System.out.println("After clearing: " + coaster.getWaitingCount() + " waiting");

        /* ============================================================== */
        /* PART 4 - THE VISIT HISTORY                                     */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 4: the visit history -------------------------------");

        Ride historyRide = new Ride("303", "Ferris Wheel", 3);
        historyRide.recordVisit(amy);
        historyRide.recordVisit(ben);
        historyRide.recordVisit(cara);
        historyRide.recordVisit(amy);
        System.out.println("Has Amy visited the Ferris Wheel? " + historyRide.hasVisited(amy));
        System.out.println("Has Ben visited the Ferris Wheel? " + historyRide.hasVisited(ben));
        System.out.println("Visits recorded: " + historyRide.getHistoryCount());
        historyRide.displayHistory();
        historyRide.displayHistoryByAge();
        historyRide.displayHistoryByNameThenTicket();

        /* ============================================================== */
        /* PART 5 - OPERATING AN ATTRACTION                               */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 5: running cycles ----------------------------------");

        Ride partFiveRide = new Ride("304", "Pirate Ship", 2);
        Show partFiveShow = new Show("305", "Puppet Show", 2);

        System.out.println("A ride with no operator refuses to run:");
        partFiveRide.runCycle();

        partFiveRide.assignOperator(rideOperator);
        System.out.println("The same ride with an operator but an empty line still refuses:");
        partFiveRide.runCycle();

        partFiveRide.addToWaitingLine(amy);
        partFiveRide.addToWaitingLine(ben);
        partFiveRide.addToWaitingLine(cara);
        System.out.println("Before the cycle: waiting " + partFiveRide.getWaitingCount()
                + ", served " + partFiveRide.getHistoryCount()
                + ", cycles " + partFiveRide.getCyclesRun());
        partFiveRide.runCycle();
        System.out.println("After the cycle: waiting " + partFiveRide.getWaitingCount()
                + ", served " + partFiveRide.getHistoryCount()
                + ", cycles " + partFiveRide.getCyclesRun());

        System.out.println("A show runs even when nobody is waiting:");
        partFiveShow.assignOperator(showOperator);
        partFiveShow.runCycle();
        System.out.println("Show cycles: " + partFiveShow.getCyclesRun());

        /* ============================================================== */
        /* PART 6 - MANAGING THE PARK                                     */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 6: managing the whole park -------------------------");

        Park park = new Park();
        Ride skyDrop = new Ride("501", "Sky Drop", 2);
        Show dolphinShow = new Show("502", "Dolphin Show", 3);
        skyDrop.assignOperator(rideOperator);
        dolphinShow.assignOperator(showOperator);

        try {
            park.register(skyDrop);
            park.register(dolphinShow);
            // The same id twice is a mistake the caller has to handle, so the
            // park reports it with a checked exception.
            park.register(new Ride("501", "Duplicate Sky Drop", 2));
        } catch (ParkException error) {
            System.out.println("The park refused a registration: " + error.getMessage());
        }

        Attraction found = park.findById("502");
        if (found != null) {
            System.out.println("Looked up by id: " + found.getName());
        }
        park.findById("999");

        skyDrop.addToWaitingLine(amy);
        skyDrop.addToWaitingLine(ben);
        skyDrop.runCycle();

        dolphinShow.addToWaitingLine(amy);
        dolphinShow.addToWaitingLine(cara);
        dolphinShow.runCycle();

        park.reportVisitorCounts();
        System.out.println("Distinct visitors across the park: " + park.countDistinctVisitors());
        park.reportStatistics();

        /* ============================================================== */
        /* PART 7 - BACKING UP AND RESTORING THE PARK                     */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 7: backup and restore ------------------------------");

        ParkStorage storage = new ParkStorage();
        String dataFile = ParkStorage.getDefaultFile();

        // Give the park some visitors who are still waiting and some who have
        // already been served, so both parts of the state are tested.
        skyDrop.addToWaitingLine(cara);
        dolphinShow.addToWaitingLine(ben);

        boolean saved = storage.savePark(park, dataFile);

        if (saved) {
            Park restored = storage.loadPark(dataFile);
            RestoreReport report = storage.getLastReport();
            report.display();
            restored.reportVisitorCounts();
            System.out.println("Restored distinct visitors: " + restored.countDistinctVisitors());

            Attraction restoredSkyDrop = restored.findById("501");
            if (restoredSkyDrop != null) {
                System.out.println("Restored waiting line for " + restoredSkyDrop.getName() + ":");
                restoredSkyDrop.displayWaitingLine();
                System.out.println("Restored operator: "
                        + (restoredSkyDrop.getOperator() == null
                                ? "none" : restoredSkyDrop.getOperator().getName()));
            }
        }

        System.out.println("Loading a file that does not exist:");
        storage.loadPark("no-such-park.txt");

        System.out.println("Loading a file with a damaged line:");
        writeDamagedFile();
        Park damaged = storage.loadPark("damaged-park.txt");
        storage.getLastReport().display();
        System.out.println("Attractions recovered from the damaged file: "
                + damaged.getAttractionCount());

        /* ============================================================== */
        /* PART 8 - RUNNING THE PARK CONCURRENTLY                         */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- PART 8: attractions running at the same time ------------");

        Park livePark = new Park();
        final Ride fastRide = new Ride("601", "Speed Loop", 2);
        final Show bigShow = new Show("602", "Night Gala", 2);
        fastRide.assignOperator(rideOperator);
        bigShow.assignOperator(showOperator);
        try {
            livePark.register(fastRide);
            livePark.register(bigShow);
        } catch (ParkException error) {
            System.out.println("The park refused a registration: " + error.getMessage());
        }

        // Two ticket sellers work the same window while the attractions run.
        // The window only sells a ticket if one is left, and the check and the
        // update happen inside one synchronized method.
        final TicketOffice gate = new TicketOffice("Main gate", 20);
        final int attemptsPerSeller = 15;

        // Enough visitors for several cycles at each attraction.
        for (int i = 1; i <= 6; i++) {
            fastRide.addToWaitingLine(new Visitor("70" + i, "Rider" + i, 20 + i));
            bigShow.addToWaitingLine(new Visitor("80" + i, "Guest" + i, 30 + i));
        }

        // The attractions and the two ticket sellers hand their work to a small
        // pool of worker threads instead of the main thread running everything
        // one after the other.
        ExecutorService pool = Executors.newFixedThreadPool(4);
        pool.submit(new Runnable() {
            @Override
            public void run() {
                runCycles(fastRide, 3, livePark);
            }
        });
        pool.submit(new Runnable() {
            @Override
            public void run() {
                runCycles(bigShow, 3, livePark);
            }
        });
        pool.submit(new Runnable() {
            @Override
            public void run() {
                sellTickets(gate, attemptsPerSeller);
            }
        });
        pool.submit(new Runnable() {
            @Override
            public void run() {
                sellTickets(gate, attemptsPerSeller);
            }
        });
        pool.shutdown();

        try {
            if (pool.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("Both attractions have finished running.");
            } else {
                System.out.println("The attractions did not finish in time.");
            }
        } catch (InterruptedException error) {
            System.out.println("Waiting for the attractions was interrupted.");
        }

        livePark.reportVisitorCounts();
        System.out.println("Park-wide total of visitors served: " + livePark.getTotalServed());
        System.out.println("Tickets: " + gate + ", " + gate.getRemaining() + " left");
        int sold = gate.getSold();
        int capacity = gate.getCapacity();
        System.out.println("Two sellers asked for " + (attemptsPerSeller * 2)
                + " tickets and the window sold " + sold + " of " + capacity + ".");
        System.out.println("No ticket was oversold: " + (sold <= capacity));

        /* ============================================================== */
        /* SELF CHECK - the rules, checked without looking at the output   */
        /* ============================================================== */
        System.out.println();
        System.out.println("--- SELF CHECK: are the rules really holding? ---------------");

        SelfCheck.runAll();

        System.out.println();
        System.out.println("==================================================");
        System.out.println(" End of demonstration");
        System.out.println("==================================================");
    }

    /**
     * Sells tickets until there is nothing left or the attempt count runs out.
     * Each seller runs on its own worker thread and calls the same window.
     *
     * @param office   the ticket window
     * @param attempts how many times this seller may ask for a ticket
     */
    private static void sellTickets(TicketOffice office, int attempts) {
        for (int i = 0; i < attempts; i++) {
            if (!office.sellTicket()) {
                return;
            }
            try {
                Thread.sleep(20);
            } catch (InterruptedException error) {
                System.out.println("Selling tickets was interrupted.");
                return;
            }
        }
    }

    /**
     * Runs a number of cycles on one attraction and adds the seats it served to
     * the park-wide total. Each call happens on its own worker thread.
     *
     * @param attraction the attraction to run
     * @param cycles     how many cycles to attempt
     * @param park       the park whose total is updated
     */
    private static void runCycles(Attraction attraction, int cycles, Park park) {
        for (int i = 0; i < cycles; i++) {
            int served = attraction.runCycle();
            if (served > 0) {
                park.addServed(served);
            }
            try {
                // A short pause stands in for the time a real cycle takes, so
                // the two attractions are visibly running alongside each other.
                Thread.sleep(150);
            } catch (InterruptedException error) {
                System.out.println("The cycle for " + attraction.getName() + " was interrupted.");
                return;
            }
        }
    }

    /**
     * Writes a small park file that contains one deliberately damaged line, so
     * the restore code can be shown coping with it.
     */
    private static void writeDamagedFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("damaged-park.txt"))) {
            writer.println("STAFF|901|Damaged Operator|30|Ride Operator");
            writer.println("RIDE|902|Broken Records Ride|2|901|1");
            writer.println("LINE|902|1|Visitor One|30|Adult");
            writer.println("this line is not a record at all");
            writer.println("HISTORY|902|2|Visitor Two|31|Adult");
        } catch (IOException error) {
            System.out.println("Could not create the damaged file: " + error.getMessage());
        }
        File file = new File("damaged-park.txt");
        if (file.exists()) {
            System.out.println("   created " + file.getName() + " with one damaged line");
        }
    }
}
