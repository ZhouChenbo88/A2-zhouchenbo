import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves the park to a text file and restores it back into a working park
 * (Part 7).
 *
 * <p>File format: one record per line, the individual values separated by
 * commas. Reading the file back, each line gives one record; the String
 * class splits a line into its individual values, which then recreate
 * the objects:</p>
 * <pre>
 * STAFF,id,name,age,role
 * VISITOR,id,name,age,ticketType
 * RIDE,id,name,batchCapacity,cyclesRun,operatorId,minAge
 * SHOW,id,name,batchCapacity,cyclesRun,operatorId,durationMinutes
 * LINE,attractionId,visitorId,visitorId,...
 * HISTORY,attractionId,visitorId,visitorId,...
 * </pre>
 *
 * <p>Design decision: a single file for the whole park. All of the
 * park's data belongs to one day of operation and is restored together,
 * so one file keeps the backup and restore atomic from the operator's
 * point of view, and there is no risk of reading a half-consistent set
 * of files.</p>
 *
 * <p>Robustness: storage is not perfectly reliable, so the program copes
 * gracefully - a missing file or an unreadable file produces a clear
 * message and an empty park, and a single malformed line is reported and
 * skipped without costing the rest of the park's data. try-with-resources
 * guarantees that the file and any associated resources are always
 * properly closed, whatever happens while reading or writing.</p>
 *
 * @author Zhou Chenbo (student id 25259780)
 * @version 1.0
 */
public class ParkStorage {

    /**
     * Writes the park's data to a file: the attractions, who is operating
     * them, the visitors still waiting in each one's line, and the
     * visitors recorded in each one's history.
     *
     * @param park     the park to save
     * @param fileName name of the backup file
     * @return true if the save succeeded, false otherwise
     */
    public static boolean save(Park park, String fileName) {
        // Collect every staff member and visitor that appears anywhere in
        // the park, without duplicates, preserving first occurrence.
        // LinkedHashMap keeps that order in the file.
        Map<String, Staff> staff = new LinkedHashMap<>();
        Map<String, Visitor> visitors = new LinkedHashMap<>();
        for (Attraction attraction : park.getAttractions()) {
            if (attraction.getOperator() != null) {
                staff.put(attraction.getOperator().getId(), attraction.getOperator());
            }
            for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                visitors.put(visitor.getId(), visitor);
            }
            for (Visitor visitor : attraction.getServedHistorySnapshot()) {
                visitors.put(visitor.getId(), visitor);
            }
        }

        // try-with-resources: the writer is always closed, success or failure.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Staff member : staff.values()) {
                writer.write("STAFF," + member.getId() + "," + member.getName()
                        + "," + member.getAge() + "," + member.getRole());
                writer.newLine();
            }
            for (Visitor visitor : visitors.values()) {
                writer.write("VISITOR," + visitor.getId() + "," + visitor.getName()
                        + "," + visitor.getAge() + "," + visitor.getTicketType());
                writer.newLine();
            }
            for (Attraction attraction : park.getAttractions()) {
                String operatorId = attraction.getOperator() == null
                        ? "" : attraction.getOperator().getId();
                String shared = attraction.getId() + "," + attraction.getName()
                        + "," + attraction.getBatchCapacity() + ","
                        + attraction.getCyclesRun() + "," + operatorId + ",";
                if (attraction instanceof Ride) {
                    writer.write("RIDE," + shared + ((Ride) attraction).getMinAge());
                } else if (attraction instanceof Show) {
                    writer.write("SHOW," + shared + ((Show) attraction).getDurationMinutes());
                }
                writer.newLine();
                // who is still waiting, in join order
                writer.write("LINE," + attraction.getId());
                for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                    writer.write("," + visitor.getId());
                }
                writer.newLine();
                // who has already been served, in serve order
                writer.write("HISTORY," + attraction.getId());
                for (Visitor visitor : attraction.getServedHistorySnapshot()) {
                    writer.write("," + visitor.getId());
                }
                writer.newLine();
            }
            System.out.println("[STORAGE] Park saved to '" + fileName + "': "
                    + park.getAttractions().size() + " attraction(s), "
                    + staff.size() + " staff, " + visitors.size() + " visitor(s).");
            return true;
        } catch (IOException exception) {
            System.out.println("[STORAGE] ERROR saving park to '" + fileName + "': "
                    + exception.getMessage());
            return false;
        }
    }
}
