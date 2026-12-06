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

}
