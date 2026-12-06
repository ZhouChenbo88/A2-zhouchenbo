import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PROG2004 Assessment 2 - Theme park attraction and visitor management
 * system.
 *
 * <p>This class contains the main method that demonstrates the whole
 * system as a short, scripted simulation that stands in for real users.
 * There is no user interface, so the console output is the only window
 * into the running system: every method that changes something prints a
 * clear message saying what happened, and the whole simulation can be
 * followed from this output.</p>
 *
 * <p>The main is segmented into eight logical parts, one for each part
 * of the assignment, and each part is demonstrated independently:</p>
 * <ol>
 *   <li>modelling the park's people,</li>
 *   <li>modelling the park's attractions and their capabilities,</li>
 *   <li>the waiting line,</li>
 *   <li>the visit history,</li>
 *   <li>operating an attraction,</li>
 *   <li>managing the park,</li>
 *   <li>backing up and restoring the park,</li>
 *   <li>running the park concurrently.</li>
 * </ol>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class AssignmentTwo {

    /**
     * Entry point: runs the eight-part demonstration of the system.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println(" PROG2004 A2 - Theme Park Attraction & Visitor Management System");
        System.out.println(" Student: Zhou Chenbo    ID: 25259780");
        System.out.println("======================================================================");

        demoPart1();
        demoPart2();
        demoPart3();
        demoPart4();
        demoPart5();
        demoPart6();
        demoPart7();
        demoPart8();

        System.out.println();
        System.out.println("=== Simulation finished ===");
    }

    /** Prints a section banner so the eight parts are easy to follow in the console. */
    private static void banner(String title) {
        System.out.println();
        System.out.println("--------------------------------------------------------------------");
        System.out.println(" " + title);
        System.out.println("--------------------------------------------------------------------");
    }

    // ==================================================================
    // PART 1 - Modelling the park's people
    // ==================================================================

    /** Creates staff and visitors, prints all details, and orders visitors by age. */
    private static void demoPart1() {
        banner("PART 1 - Modelling the park's people");

        // staff members (numeric id, name, age, plus role information)
        Staff rideOperator = new Staff("2001", "Emma Watson", 29, "Ride Operator");
        Staff showHost = new Staff("2002", "Frank Zhang", 45, "Show Host");
        Staff gardener = new Staff("2003", "Grace Liu", 33);   // role defaults to "Attendant"

        // visitors (some with an explicit ticket type, one with the default)
        Visitor alice = new Visitor("1001", "Alice Nguyen", 12, "Child Pass");
        Visitor bob = new Visitor("1002", "Bob Smith", 34);
        Visitor cindy = new Visitor("1003", "Cindy Luo", 28, "Annual Pass");
        Visitor david = new Visitor("1004", "David Kim", 7, "Child Pass");
        Visitor olderAlice = new Visitor("1005", "Alice Nguyen", 41, "Annual Pass");

        System.out.println("Staff and visitor details (toString of every object):");
        System.out.println("  " + rideOperator);
        System.out.println("  " + showHost);
        System.out.println("  " + gardener);
        System.out.println("  " + alice);
        System.out.println("  " + bob);
        System.out.println("  " + cindy);
        System.out.println("  " + david);
        System.out.println("  " + olderAlice);

        // two different objects refer to the same person when the IDs match (equals is ID-based)
        Visitor samePersonNewObject = new Visitor("1001", "Alice Nguyen", 12);
        System.out.println("Same person check (different object, same ID 1001): "
                + alice.equals(samePersonNewObject));
        Visitor someoneElse = new Visitor("1009", "Alice Nguyen", 12);
        System.out.println("Same person check (different object, different ID): "
                + alice.equals(someoneElse));

        // visitors can be ordered by age (natural ordering via Comparable)
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(bob);
        visitors.add(david);
        visitors.add(olderAlice);
        visitors.add(alice);
        visitors.add(cindy);
        System.out.println("Visitors before sorting (join order): " + visitorNames(visitors));
        Collections.sort(visitors);   // uses Visitor.compareTo: order by age
        System.out.println("Visitors after sorting by age:        " + visitorNames(visitors));
    }

    /** Joins the names (with ages) of a visitor list into one readable line. */
    private static String visitorNames(List<Visitor> visitors) {
        StringBuilder builder = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (builder.length() > 0) {
                builder.append(" -> ");
            }
            builder.append(visitor.getName()).append(" (").append(visitor.getAge()).append(")");
        }
        return builder.toString();
    }

    // ==================================================================
    // PART 2 - Modelling the park's attractions
    // ==================================================================

    /** Creates a ride, a show and a toilet; assigns/removes an operator; inspects the ride and the toilet. */
    private static void demoPart2() {
        banner("PART 2 - Modelling the park's attractions");

        // one ride, one show, one toilet
        Ride coaster = new Ride("RD-01", "Thunder Coaster", 4, 10);   // batch of 4, min age 10
        Show dolphin = new Show("SH-01", "Dolphin Splash", 6, 25);    // batch of 6, 25 minutes
        Toilet northToilets = new Toilet("North Gate Toilets");

        System.out.println(coaster);
        System.out.println(dolphin);
        System.out.println(northToilets);

        // assign and remove an operator
        Staff rideOperator = new Staff("2001", "Emma Watson", 29, "Ride Operator");
        Staff showHost = new Staff("2002", "Frank Zhang", 45, "Show Host");
        coaster.assignOperator(rideOperator);
        coaster.removeOperator();
        coaster.assignOperator(rideOperator);
        dolphin.assignOperator(showHost);

        // a staff member inspects a ride: it is closed while the inspection is underway
        showHost.performInspection(coaster, true, "All safety bars working");

        // ... and a toilet: same Inspectable contract, although a toilet is not an attraction
        rideOperator.performInspection(northToilets, false, "Broken tap in cubicle 2");

        System.out.println("Status reports:");
        System.out.println("  " + coaster.getInspectionStatus());
        System.out.println("  " + dolphin);   // a show is not inspectable - it has no inspection status
        System.out.println("  " + northToilets.getInspectionStatus());
    }

    // ==================================================================
    // PART 3 - The waiting line
    // ==================================================================

    /** Adds visitors to a line, displays it, serves the next visitor, and displays it again. */
    private static void demoPart3() {
        banner("PART 3 - The waiting line (first in, first served)");

        Ride merryGoRound = new Ride("RD-02", "Merry-Go-Round", 3, 3);
        merryGoRound.assignOperator(new Staff("2010", "Ivy Chen", 24, "Ride Operator"));

        Visitor v1 = new Visitor("1101", "Liam Novak", 16);
        Visitor v2 = new Visitor("1102", "Mia Torres", 22, "Annual Pass");
        Visitor v3 = new Visitor("1103", "Noah Patel", 19);
        Visitor v4 = new Visitor("1104", "Olivia King", 31);
        Visitor v5 = new Visitor("1105", "Peter Sun", 27, "Annual Pass");

        merryGoRound.joinLine(v1);
        merryGoRound.joinLine(v2);
        merryGoRound.joinLine(v3);
        merryGoRound.joinLine(v4);
        merryGoRound.joinLine(v5);

        merryGoRound.displayWaitingLine();

        merryGoRound.serveNextFromLine();   // Liam joined first, so Liam is served first
        merryGoRound.serveNextFromLine();   // Mia next

        merryGoRound.displayWaitingLine();
    }

    // ==================================================================
    // PART 4 - The visit history
    // ==================================================================

    /** Records visitors in the history, checks membership and count, and displays it in both orders. */
    private static void demoPart4() {
        banner("PART 4 - The visit history and its two orderings");

        Ride logFlume = new Ride("RD-03", "Log Flume", 5, 6);

        Visitor alice = new Visitor("1001", "Alice Nguyen", 12, "Child Pass");
        Visitor bob = new Visitor("1002", "Bob Smith", 34);
        Visitor cindy = new Visitor("1003", "Cindy Luo", 28, "Annual Pass");
        Visitor olderAlice = new Visitor("1005", "Alice Nguyen", 41, "Annual Pass");

        // record visits; the same visitor may appear more than once
        logFlume.recordVisit(bob);
        logFlume.recordVisit(alice);
        logFlume.recordVisit(olderAlice);
        logFlume.recordVisit(cindy);
        logFlume.recordVisit(alice);        // Alice rides the flume a second time

        // does a particular visitor already appear in the history?
        logFlume.hasServed(new Visitor("1002", "Bob Smith", 34));   // same ID -> found
        logFlume.hasServed(new Visitor("1009", "Eva Gray", 22));    // unknown -> not found

        System.out.println("Visitors in history (count, duplicates included): "
                + logFlume.getVisitorsServedCount());

        logFlume.displayHistory();               // serve order
        logFlume.displayHistoryByAge();          // Comparable: natural ordering by age
        logFlume.displayHistoryByNameThenAge();  // Comparator: name, then age for equal names
    }

    // ==================================================================
    // PART 5 - Operating an attraction
    // ==================================================================

    /** Runs cycles on rides and shows, including every refusal case and a show to an empty house. */
    private static void demoPart5() {
        banner("PART 5 - Running cycles (rides and shows decide differently)");

        Staff operator = new Staff("2020", "Hugo Li", 27, "Ride Operator");
        Ride skySwing = new Ride("RD-04", "Sky Swing", 2, 8);        // 2 visitors per cycle
        Show seaLions = new Show("SH-02", "Sea Lion Show", 3, 20);   // 3 visitors per performance

        System.out.println("Cycles run before: Sky Swing=" + skySwing.getCyclesRun()
                + ", Sea Lion Show=" + seaLions.getCyclesRun());

        // case 1: a ride refuses to run without an operator (even with people waiting)
        skySwing.joinLine(new Visitor("1201", "Quinn Yu", 15));
        skySwing.joinLine(new Visitor("1202", "Ryan Wu", 20));
        skySwing.runCycle();                    // REFUSED: no operator assigned

        // case 2: a ride refuses to run when nobody is waiting
        Ride emptyRide = new Ride("RD-99", "Empty Test Ride", 2, 8);
        emptyRide.assignOperator(operator);
        emptyRide.runCycle();                   // REFUSED: no visitors waiting

        // case 3: a successful ride cycle: takes the first 2 visitors from the line
        skySwing.assignOperator(operator);
        skySwing.joinLine(new Visitor("1203", "Sara Ma", 18));
        skySwing.runCycle();                    // serves Quinn and Ryan
        skySwing.displayWaitingLine();
        skySwing.displayHistory();

        // case 4: a ride refuses while it is closed for inspection
        skySwing.closeForInspection();
        skySwing.runCycle();                    // REFUSED: closed for inspection
        skySwing.recordInspectionResult(true, "Routine safety check");   // reopens the ride
        skySwing.runCycle();                    // serves Sara, the last waiting visitor

        // case 5: a show refuses without an operator...
        seaLions.runCycle();                    // REFUSED: no operator assigned

        // case 6: ...but goes ahead with an EMPTY house: an empty performance still counts as a cycle
        seaLions.assignOperator(new Staff("2021", "Ivy Chen", 24, "Show Host"));
        seaLions.runCycle();                    // runs even though the queue is empty
        seaLions.joinLine(new Visitor("1204", "Tom Fu", 30));
        seaLions.joinLine(new Visitor("1205", "Uma Gao", 26));
        seaLions.runCycle();                    // serves both visitors

        System.out.println("Cycles run after: Sky Swing=" + skySwing.getCyclesRun()
                + ", Sea Lion Show=" + seaLions.getCyclesRun()
                + ", Empty Test Ride=" + emptyRide.getCyclesRun());
    }

    // ==================================================================
    // PART 6 - Managing the park
    // ==================================================================

    /** Registers attractions, looks one up by id, reports seats per attraction and distinct visitors park-wide. */
    private static void demoPart6() {
        banner("PART 6 - Managing all attractions at once");

        Park park = new Park();

        Ride verticalDrop = new Ride("RD-05", "Vertical Drop", 3, 12);
        Show magicTheatre = new Show("SH-03", "Magic Theatre", 4, 30);
        Ride carousel = new Ride("RD-06", "Carousel", 2, 3);

        park.registerAttraction(verticalDrop);
        park.registerAttraction(magicTheatre);
        park.registerAttraction(carousel);
        park.registerAttraction(new Ride("RD-06", "Duplicate Carousel", 2, 3));  // rejected: duplicate id

        // look one up directly by its identifier
        Attraction found = park.findById("SH-03");
        System.out.println("  found -> " + found);
        park.findById("RD-99");                 // not found

        // build up some history so the reports have data
        Visitor alice = new Visitor("1001", "Alice Nguyen", 12, "Child Pass");
        Visitor bob = new Visitor("1002", "Bob Smith", 34);
        Visitor cindy = new Visitor("1003", "Cindy Luo", 28, "Annual Pass");
        Visitor david = new Visitor("1004", "David Kim", 7, "Child Pass");

        verticalDrop.assignOperator(new Staff("2030", "Nina Park", 31, "Ride Operator"));
        verticalDrop.joinLine(alice);
        verticalDrop.joinLine(bob);
        verticalDrop.joinLine(cindy);
        verticalDrop.runCycle();                // serves 3 visitors: alice, bob, cindy
        verticalDrop.joinLine(alice);
        verticalDrop.runCycle();                // alice again: 4 seats, but only 3 distinct visitors
        magicTheatre.recordVisit(alice);        // alice also visits the show
        magicTheatre.recordVisit(david);
        carousel.recordVisit(bob);              // bob also rides the carousel

        // "seats" served: the same visitor attending again counts as another seat
        park.reportSeatsServed();

        // distinct visitors across the whole park: alice, bob, cindy, david = 4
        System.out.println("Distinct visitors served across the park (each person counted once): "
                + park.countDistinctVisitors());
    }

    // ==================================================================
    // PART 7 - Backing up and restoring the park
    // ==================================================================

    /** Builds a park, saves it, loads it into a fresh park, verifies it, and survives missing/corrupted files. */
    private static void demoPart7() {
        banner("PART 7 - Saving and restoring the park");

        Park park = new Park();

        Ride ghostTrain = new Ride("RD-07", "Ghost Train", 3, 10);
        Show stuntShow = new Show("SH-04", "Stunt Show", 5, 40);
        Staff tech = new Staff("2040", "Hugo Li", 27, "Ride Operator");
        Staff lead = new Staff("2041", "Gina Wu", 33, "Show Host");

        ghostTrain.assignOperator(tech);
        stuntShow.assignOperator(lead);

        Visitor w1 = new Visitor("1301", "Vera Lin", 14, "Child Pass");
        Visitor w2 = new Visitor("1302", "Wes Ho", 36);
        Visitor w3 = new Visitor("1303", "Xena Du", 25, "Annual Pass");
        ghostTrain.joinLine(w1);
        ghostTrain.joinLine(w2);
        ghostTrain.joinLine(w3);
        ghostTrain.recordVisit(w1);
        ghostTrain.recordVisit(w2);

        Visitor w4 = new Visitor("1304", "Yuki Mori", 20);
        stuntShow.joinLine(w4);
        stuntShow.recordVisit(w1);              // Vera also watched the show

        park.registerAttraction(ghostTrain);
        park.registerAttraction(stuntShow);

        // save the park, then load it into a fresh park
        ParkStorage.save(park, "park_backup.txt");
        Park restored = ParkStorage.load("park_backup.txt");

        System.out.println("--- verifying the restored park ---");
        for (Attraction attraction : restored.getAttractions()) {
            System.out.println("  " + attraction);   // id, name, capacity, operator
            attraction.displayWaitingLine();         // same visitors, same order
            attraction.displayHistory();             // same served visitors, same order
        }

        // a missing file must not crash the program
        ParkStorage.load("no_such_backup.txt");

        // a corrupted file: good records are restored, malformed lines are reported and skipped
        writeCorruptedBackup();
        Park partlyRestored = ParkStorage.load("corrupted_backup.txt");
        Attraction haunted = partlyRestored.findById("RD-90");
        if (haunted != null) {
            haunted.displayWaitingLine();
            haunted.displayHistory();
        }
    }

    /** Creates a backup file that mixes valid records with malformed lines, to test error tolerance. */
    private static void writeCorruptedBackup() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("corrupted_backup.txt"))) {
            writer.write("STAFF,3001,Gina Wu,33,Show Host");
            writer.newLine();
            writer.write("VISITOR,1001,Alice Nguyen,12,Child Pass");
            writer.newLine();
            writer.write("THIS LINE IS COMPLETE GARBAGE");
            writer.newLine();
            writer.write("VISITOR,9999,Bad Record,not-a-number,General");
            writer.newLine();
            writer.write("RIDE,RD-90,Haunted House,2,1,3001,10");
            writer.newLine();
            writer.write("LINE,RD-90,1001,8888");   // visitor 8888 is unknown -> warning
            writer.newLine();
            writer.write("HISTORY,RD-90,1001");
            writer.newLine();
        } catch (IOException exception) {
            System.out.println("[DEMO] Could not write the corrupted test file: "
                    + exception.getMessage());
        }
    }

    // ==================================================================
    // PART 8 - Running the park concurrently
    // ==================================================================

    /** Runs several attractions at the same time on a thread pool and reports the final park-wide total. */
    private static void demoPart8() {
        banner("PART 8 - Running several attractions at the same time");

        Park park = new Park();

        Ride rapidRiver = new Ride("RD-08", "Rapid River", 3, 10);
        Show birdShow = new Show("SH-05", "Bird Show", 4, 15);
        Ride pirateShip = new Ride("RD-09", "Pirate Ship", 2, 8);

        rapidRiver.assignOperator(new Staff("2050", "Nina Park", 31, "Ride Operator"));
        birdShow.assignOperator(new Staff("2051", "Oscar Tan", 38, "Show Host"));
        pirateShip.assignOperator(new Staff("2052", "Pam Ren", 26, "Ride Operator"));

        // 9 visitors queue for the rapids, 7 for the show, 6 for the ship
        for (int i = 1; i <= 9; i++) {
            rapidRiver.joinLine(new Visitor("140" + i, "Rapids Guest " + i, 15 + i));
        }
        for (int i = 1; i <= 7; i++) {
            birdShow.joinLine(new Visitor("150" + i, "Bird Guest " + i, 18 + i));
        }
        for (int i = 1; i <= 6; i++) {
            pirateShip.joinLine(new Visitor("160" + i, "Ship Guest " + i, 12 + i));
        }

        park.registerAttraction(rapidRiver);
        park.registerAttraction(birdShow);
        park.registerAttraction(pirateShip);
        System.out.println("Park-wide total before any cycle: " + park.getTotalVisitorsServed());

        // hand the work of every attraction to a pool of worker threads (not one thread per attraction by hand)
        ExecutorService pool = Executors.newFixedThreadPool(3);
        for (Attraction attraction : park.getAttractions()) {
            pool.execute(new AttractionCycleTask(attraction, 3));   // each attraction runs 3 cycles
        }
        pool.shutdown();

        // wait until every attraction has finished before reporting the final total
        try {
            boolean finished = pool.awaitTermination(60, TimeUnit.SECONDS);
            System.out.println("[POOL] All worker threads finished: " + finished);
        } catch (InterruptedException exception) {
            System.out.println("[POOL] Interrupted while waiting for the pool: "
                    + exception.getMessage());
        }

        System.out.println("Park-wide total visitors served today (AtomicInteger, thread-safe): "
                + park.getTotalVisitorsServed());
        park.reportSeatsServed();
    }
}
