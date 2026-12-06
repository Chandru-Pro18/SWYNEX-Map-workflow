import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class LeadRouter {

    public static void main(String[] args) throws FileNotFoundException {
        processFile("input/practice-data.csv", "output/routed-output.csv");
        processFile("input/synthetic-test-data.csv", "output/synthetic-output.csv");
    }

    // Reads each row, finds state and owner, writes a new CSV
    static void processFile(String inputName, String outputName) throws FileNotFoundException {
        Scanner sc = new Scanner(new File(inputName));
        PrintWriter out = new PrintWriter(outputName);

        int assigned = 0, followUp = 0, escalated = 0, closed = 0, review = 0;

        System.out.println("\nInput file: " + inputName);

        if (!sc.hasNextLine()) {
            System.out.println("File is empty. No records to route.");
            sc.close();
            out.close();
            return;
        }

        out.println(sc.nextLine() + ",route_state,owner,reason");

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            String[] f = line.split(",", -1);   // -1 keeps empty values

            String problem = validate(f);
            String state;
            String owner;
            String reason;

            if (!problem.equals("")) {
                state = "NEEDS_REVIEW";
                owner = "Operations Reviewer";
                reason = problem;
                review++;
            } else if (f[3].equals("closed")) {
                state = "CLOSED";
                owner = "No owner";
                reason = "status is closed";
                closed++;
            } else if (f[4].equals("3")) {
                state = "ESCALATED";
                owner = getTeam(f[2]) + " Team Lead";
                reason = "not closed and attempt is 3";
                escalated++;
            } else if (f[3].equals("open")) {
                state = "ASSIGNED";
                owner = getTeam(f[2]) + " Sales Team";
                reason = "status is open and attempt below 3";
                assigned++;
            } else {
                state = "FOLLOW_UP";
                owner = getTeam(f[2]) + " Sales Team";
                reason = "status is pending and attempt below 3";
                followUp++;
            }

            String result = state + "," + owner + "," + reason;
            out.println(line + "," + result);
            System.out.println(line + "  ->  " + result);
        }

        int total = assigned + followUp + escalated + closed + review;
        System.out.println("ASSIGNED     : " + assigned);
        System.out.println("FOLLOW_UP    : " + followUp);
        System.out.println("ESCALATED    : " + escalated);
        System.out.println("CLOSED       : " + closed);
        System.out.println("NEEDS_REVIEW : " + review);
        System.out.println("TOTAL        : " + total);

        sc.close();
        out.close();
    }

    // Returns "" if the row is valid, otherwise returns the problem
    static String validate(String[] f) {
        String[] names = {"event_id", "lead_id", "segment", "status", "attempt"};

        if (f.length != 5) {
            return "row must have 5 fields";
        }
        for (int i = 0; i < 5; i++) {
            if (f[i].trim().equals("")) {
                return names[i] + " is missing";
            }
        }
        if (getTeam(f[2]).equals("")) {
            return "unknown segment";
        }
        if (!f[3].equals("open") && !f[3].equals("pending") && !f[3].equals("closed")) {
            return "unknown status";
        }
        if (!f[4].equals("1") && !f[4].equals("2") && !f[4].equals("3")) {
            return "attempt must be 1 to 3";
        }
        return "";
    }

    // Segment name to team name
    static String getTeam(String segment) {
        switch (segment) {
            case "Enterprise":
                return "Enterprise";
            case "Mid-market":
                return "Mid-market";
            case "Small business":
                return "SMB";
            default:
                return "";
        }
    }
}