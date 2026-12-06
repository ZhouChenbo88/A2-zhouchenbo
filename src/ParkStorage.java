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

    /**
     * Reads a park back from a backup file and restores the attractions
     * with their waiting lines and histories into a working park.
     *
     * <p>Records are applied in two passes: people and attractions first,
     * then the waiting lines and histories (they reference visitors by
     * id). A record that cannot be parsed - wrong number of values,
     * non-numeric numbers, an invalid object - is reported with its line
     * number and skipped; the rest of the park is still restored.</p>
     *
     * @param fileName name of the backup file
     * @return the restored park (an empty park if the file could not be read)
     */
    public static Park load(String fileName) {
        Park park = new Park();
        Map<String, Staff> staff = new LinkedHashMap<>();
        Map<String, Visitor> visitors = new LinkedHashMap<>();
        Map<String, Attraction> attractions = new LinkedHashMap<>();
        List<String[]> lineRecords = new ArrayList<>();
        List<String[]> historyRecords = new ArrayList<>();
        int lineNumber = 0;

        // try-with-resources: the reader is always closed, success or failure.
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            while (line != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    parseRecord(line, lineNumber, staff, visitors,
                            attractions, lineRecords, historyRecords);
                }
                line = reader.readLine();
            }
        } catch (FileNotFoundException exception) {
            System.out.println("[STORAGE] ERROR: backup file '" + fileName
                    + "' does not exist - returning an empty park.");
            return park;
        } catch (IOException exception) {
            System.out.println("[STORAGE] ERROR: could not read '" + fileName
                    + "': " + exception.getMessage() + " - returning an empty park.");
            return park;
        }

        // second pass: waiting lines and histories reference attractions and visitors
        for (String[] record : lineRecords) {
            applyLineRecord(record, attractions, visitors);
        }
        for (String[] record : historyRecords) {
            applyHistoryRecord(record, attractions, visitors);
        }

        for (Attraction attraction : attractions.values()) {
            park.registerAttraction(attraction);
        }
        System.out.println("[STORAGE] Park restored from '" + fileName + "': "
                + attractions.size() + " attraction(s).");
        return park;
    }

    /**
     * Parses one record line. Any problem (unknown record type, wrong
     * number of values, non-numeric numbers, invalid object state)
     * produces a warning naming the line; the line is skipped and the
     * program carries on, so a single bad line does not cost the rest of
     * the park's data.
     */
    private static void parseRecord(String line, int lineNumber,
                                    Map<String, Staff> staff,
                                    Map<String, Visitor> visitors,
                                    Map<String, Attraction> attractions,
                                    List<String[]> lineRecords,
                                    List<String[]> historyRecords) {
        String[] values = line.split(",");
        String type = values[0].trim();
        try {
            if (type.equals("STAFF") && values.length == 5) {
                Staff member = new Staff(values[1], values[2],
                        Integer.parseInt(values[3]), values[4]);
                staff.put(member.getId(), member);
            } else if (type.equals("VISITOR") && values.length == 5) {
                Visitor visitor = new Visitor(values[1], values[2],
                        Integer.parseInt(values[3]), values[4]);
                visitors.put(visitor.getId(), visitor);
            } else if (type.equals("RIDE") && values.length == 7) {
                Ride ride = new Ride(values[1], values[2],
                        Integer.parseInt(values[3]), Integer.parseInt(values[6]));
                ride.setCyclesRun(Integer.parseInt(values[4]));
                linkOperator(ride, values[5], staff);
                attractions.put(ride.getId(), ride);
            } else if (type.equals("SHOW") && values.length == 7) {
                Show show = new Show(values[1], values[2],
                        Integer.parseInt(values[3]), Integer.parseInt(values[6]));
                show.setCyclesRun(Integer.parseInt(values[4]));
                linkOperator(show, values[5], staff);
                attractions.put(show.getId(), show);
            } else if (type.equals("LINE") && values.length >= 2) {
                lineRecords.add(values);
            } else if (type.equals("HISTORY") && values.length >= 2) {
                historyRecords.add(values);
            } else {
                System.out.println("[STORAGE] WARNING: skipping malformed line "
                        + lineNumber + ": \"" + line + "\" (unknown record or wrong number of values)");
            }
        } catch (NumberFormatException exception) {
            System.out.println("[STORAGE] WARNING: skipping malformed line "
                    + lineNumber + ": \"" + line + "\" (a number could not be parsed)");
        } catch (IllegalArgumentException exception) {
            System.out.println("[STORAGE] WARNING: skipping malformed line "
                    + lineNumber + ": \"" + line + "\" (" + exception.getMessage() + ")");
        }
    }

    /**
     * Links the restored operator to a restored attraction. If the staff
     * record was missing or malformed, the attraction is still restored,
     * just without an operator, and a warning explains why.
     */
    private static void linkOperator(Attraction attraction, String operatorId,
                                     Map<String, Staff> staff) {
        if (operatorId == null || operatorId.isBlank()) {
            return;   // the attraction was saved without an operator
        }
        Staff member = staff.get(operatorId);
        if (member == null) {
            System.out.println("[STORAGE] WARNING: operator " + operatorId
                    + " is unknown - " + attraction.getName() + " is restored without an operator.");
        } else {
            attraction.assignOperator(member);
        }
    }

    /**
     * Restores one waiting line: adds the referenced visitors to the
     * attraction's line in the order they appear in the record, so the
     * join order survives the restart.
     */
    private static void applyLineRecord(String[] values,
                                        Map<String, Attraction> attractions,
                                        Map<String, Visitor> visitors) {
        Attraction attraction = attractions.get(values[1]);
        if (attraction == null) {
            System.out.println("[STORAGE] WARNING: waiting line references unknown attraction "
                    + values[1] + " - line skipped.");
            return;
        }
        for (int i = 2; i < values.length; i++) {
            Visitor visitor = visitors.get(values[i]);
            if (visitor == null) {
                System.out.println("[STORAGE] WARNING: waiting visitor " + values[i]
                        + " is unknown - visitor skipped.");
            } else {
                attraction.joinLine(visitor);
            }
        }
    }

    /**
     * Restores one visit history: records the referenced visitors in the
     * order they appear in the record, so the serve order survives the
     * restart.
     */
    private static void applyHistoryRecord(String[] values,
                                           Map<String, Attraction> attractions,
                                           Map<String, Visitor> visitors) {
        Attraction attraction = attractions.get(values[1]);
        if (attraction == null) {
            System.out.println("[STORAGE] WARNING: history references unknown attraction "
                    + values[1] + " - history skipped.");
            return;
        }
        for (int i = 2; i < values.length; i++) {
            Visitor visitor = visitors.get(values[i]);
            if (visitor == null) {
                System.out.println("[STORAGE] WARNING: served visitor " + values[i]
                        + " is unknown - visitor skipped.");
            } else {
                attraction.recordVisit(visitor);
            }
        }
    }
}
