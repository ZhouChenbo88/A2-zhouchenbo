/**
 * Runs a given number of cycles of one attraction on a worker thread
 * (Part 8).
 *
 * <p>Instead of creating and starting a separate thread for each
 * attraction by hand, the main program hands these tasks to a pool of
 * worker threads (an ExecutorService) and waits for them all to finish
 * together. The task object carries everything a worker thread needs:
 * the attraction and how many cycles to run.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class AttractionCycleTask implements Runnable {

    /** The attraction whose cycles this task runs. */
    private final Attraction attraction;

    /** How many cycles this task runs. */
    private final int cyclesToRun;

    /**
     * Creates a task for the given attraction.
     *
     * @param attraction   the attraction to run
     * @param cyclesToRun  how many cycles to run
     */
    public AttractionCycleTask(Attraction attraction, int cyclesToRun) {
        this.attraction = attraction;
        this.cyclesToRun = cyclesToRun;
    }

    /**
     * Runs the attraction's cycles on the worker thread this task was
     * handed to. A short pause between cycles lets the other attractions
     * interleave their cycles, which is visible in the console output.
     */
    @Override
    public void run() {
        System.out.println("[THREAD] " + attraction.getName() + " starts running on "
                + Thread.currentThread().getName());
        for (int i = 0; i < cyclesToRun; i++) {
            attraction.runCycle();
            try {
                Thread.sleep(100);
            } catch (InterruptedException exception) {
                System.out.println("[THREAD] " + attraction.getName()
                        + " was interrupted - stopping early.");
                return;
            }
        }
        System.out.println("[THREAD] " + attraction.getName() + " finished all "
                + cyclesToRun + " cycle(s) on " + Thread.currentThread().getName());
    }
}
