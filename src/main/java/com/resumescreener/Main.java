package com.resumescreener;

import com.resumescreener.model.JobDescription;
import com.resumescreener.model.ScreeningResult;
import com.resumescreener.service.ScreeningService;
import com.resumescreener.util.AppConfig;

import java.util.*;

/**
 * Application entry point — console-based interactive menu.
 * Demonstrates: Full integration of all OOP layers
 *
 * Run: javac -d out -sourcepath src/main/java src/main/java/com/resumescreener/Main.java
 *      java -cp out com.resumescreener.Main
 */
public class Main {

    private static final Scanner scanner      = new Scanner(System.in);
    private static final ScreeningService svc = new ScreeningService();
    private static final AppConfig config     = AppConfig.getInstance();

    private static List<ScreeningResult> lastResults = new ArrayList<>();

    public static void main(String[] args) {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> runScreening();
                case "2" -> viewResults();
                case "3" -> viewShortlisted();
                case "4" -> viewTopN();
                case "5" -> viewCandidateDetail();
                case "6" -> setThreshold();
                case "7" -> generateReport();
                case "8" -> showHelp();
                case "0" -> { running = false; System.out.println("\n  Goodbye!\n"); }
                default  -> System.out.println("  [!] Invalid choice. Enter 0-8.\n");
            }
        }
        scanner.close();
    }

    // ── Menu Screens ──────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║       AI-POWERED RESUME SCREENER  v1.0           ║");
        System.out.println("  ║       Java OOP Project — University Edition      ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  Strategies : Keyword Matching (60%) + Experience (25%) + Education (15%)");
        System.out.println("  Patterns   : Factory · Strategy · Observer · Singleton · Composite");
        System.out.println("  Threshold  : " + config.getDouble("shortlist.threshold") + " / 100");
        System.out.println();
    }

    private static void printMenu() {
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.println("  │           MAIN MENU                 │");
        System.out.println("  ├─────────────────────────────────────┤");
        System.out.println("  │  1. Run Screening                   │");
        System.out.println("  │  2. View All Results                │");
        System.out.println("  │  3. View Shortlisted Only           │");
        System.out.println("  │  4. View Top N Candidates           │");
        System.out.println("  │  5. View Candidate Detail           │");
        System.out.println("  │  6. Set Shortlist Threshold         │");
        System.out.println("  │  7. Generate / Export Report        │");
        System.out.println("  │  8. Help & File Format Guide        │");
        System.out.println("  │  0. Exit                            │");
        System.out.println("  └─────────────────────────────────────┘");
        System.out.print("  Choice: ");
    }

    // ── Actions ───────────────────────────────────────────────────────────

    private static void runScreening() {
        System.out.println("\n  ── Run Screening ──────────────────────────────");

        System.out.print("  Job description file path  [default: data/jobs/job1.txt] : ");
        String jdPath = scanner.nextLine().trim();
        if (jdPath.isEmpty()) jdPath = "data/jobs/job1.txt";

        System.out.print("  Resume folder path         [default: data/resumes]       : ");
        String resumeDir = scanner.nextLine().trim();
        if (resumeDir.isEmpty()) resumeDir = config.get("resume.dir", "data/resumes");

        System.out.println();
        try {
            lastResults = svc.runFullScreening(jdPath, resumeDir);
            if (!lastResults.isEmpty()) {
                System.out.println("\n  Screening done. " + lastResults.size() + " candidate(s) processed.");
                System.out.println("  Type '2' to view all results or '3' for shortlisted only.\n");
            }
        } catch (Exception e) {
            System.out.println("  [ERROR] " + e.getMessage() + "\n");
        }
    }

    private static void viewResults() {
        if (lastResults.isEmpty()) { noResults(); return; }

        System.out.println("\n  ── All Candidates (Ranked) ─────────────────────");
        System.out.printf("  %-4s %-25s %-8s %-6s %-13s %s%n",
                "Rank", "Name", "Score", "Exp", "Status", "Feedback");
        System.out.println("  " + "-".repeat(80));

        for (ScreeningResult r : lastResults) {
            System.out.printf("  #%-3d %-25s %-8.1f %-6s %-13s %s%n",
                    r.getRank(),
                    truncate(r.getCandidate().getFullName(), 25),
                    r.getTotalScore(),
                    r.getCandidate().calculateTotalExperience() + " yr",
                    r.isShortlisted() ? "SHORTLISTED" : "-",
                    truncate(r.getFeedback(), 35));
        }
        System.out.println();
    }

    private static void viewShortlisted() {
        if (lastResults.isEmpty()) { noResults(); return; }

        List<ScreeningResult> shortlisted = svc.getShortlisted(lastResults);
        System.out.println("\n  ── Shortlisted Candidates ──────────────────────");

        if (shortlisted.isEmpty()) {
            System.out.println("  No candidates met the threshold of "
                    + svc.getTopN(lastResults, 1).get(0).getTotalScore()
                    + ". Consider lowering the threshold (option 6).\n");
            return;
        }

        for (ScreeningResult r : shortlisted) {
            System.out.printf("  #%-3d %-25s Score: %5.1f  |  %s%n",
                    r.getRank(),
                    r.getCandidate().getFullName(),
                    r.getTotalScore(),
                    r.getFeedback());
        }
        System.out.println();
    }

    private static void viewTopN() {
        if (lastResults.isEmpty()) { noResults(); return; }

        System.out.print("  How many top candidates to show? [default: 3] : ");
        String input = scanner.nextLine().trim();
        int n = 3;
        try { if (!input.isEmpty()) n = Integer.parseInt(input); }
        catch (NumberFormatException e) { System.out.println("  Invalid number, showing top 3."); }

        List<ScreeningResult> top = svc.getTopN(lastResults, n);
        System.out.println("\n  ── Top " + n + " Candidates ───────────────────────────");
        for (ScreeningResult r : top) {
            System.out.printf("  #%d  %-25s  Score: %.1f%n",
                    r.getRank(), r.getCandidate().getFullName(), r.getTotalScore());
        }
        System.out.println();
    }

    private static void viewCandidateDetail() {
        if (lastResults.isEmpty()) { noResults(); return; }

        System.out.print("  Enter candidate rank number to view detail: ");
        String input = scanner.nextLine().trim();
        try {
            int rank = Integer.parseInt(input);
            ScreeningResult result = lastResults.stream()
                    .filter(r -> r.getRank() == rank)
                    .findFirst()
                    .orElse(null);

            if (result == null) {
                System.out.println("  [!] No candidate with rank #" + rank + "\n");
                return;
            }

            System.out.println();
            result.getCandidate().displayProfile();   // Polymorphism: calls overridden method
            System.out.println("\n  ── Score Breakdown ─────────────────────");
            result.getScoreBreakdown().forEach((k, v) ->
                    System.out.printf("  %-35s : %5.1f%n", k, v));
            System.out.printf("  %-35s : %5.1f%n", "TOTAL SCORE", result.getTotalScore());
            System.out.println("  Feedback: " + result.getFeedback());
            System.out.println("  Status  : " + (result.isShortlisted() ? "SHORTLISTED ✓" : "Not Shortlisted"));
            System.out.println();

        } catch (NumberFormatException e) {
            System.out.println("  [!] Please enter a valid number.\n");
        }
    }

    private static void setThreshold() {
        System.out.print("  Current threshold: " + AppConfig.getInstance().getDouble("shortlist.threshold")
                + ". Enter new value (0-100): ");
        String input = scanner.nextLine().trim();
        try {
            double t = Double.parseDouble(input);
            if (t < 0 || t > 100) { System.out.println("  [!] Must be between 0 and 100.\n"); return; }
            svc.setShortlistThreshold(t);
            AppConfig.getInstance().set("shortlist.threshold", String.valueOf(t));
            System.out.println("  Threshold set to " + t + ". Re-run screening to apply.\n");
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid number.\n");
        }
    }

    private static void generateReport() {
        if (lastResults.isEmpty()) { noResults(); return; }
        try {
            String path = svc.generateReport(lastResults);
            System.out.println("  Report generated: " + path + "\n");
        } catch (Exception e) {
            System.out.println("  [ERROR] Could not generate report: " + e.getMessage() + "\n");
        }
    }

    private static void showHelp() {
        System.out.println();
        System.out.println("  ── Help & File Format Guide ────────────────────");
        System.out.println();
        System.out.println("  RESUME FORMAT (data/resumes/candidate_name.txt)");
        System.out.println("  ─────────────────────────────────────────────");
        System.out.println("  John Doe");
        System.out.println("  john.doe@email.com");
        System.out.println("  +91-9876543210");
        System.out.println();
        System.out.println("  Summary");
        System.out.println("  Experienced Java developer with 4 years of experience.");
        System.out.println();
        System.out.println("  Skills");
        System.out.println("  Java, Spring Boot, SQL, REST API, Docker, Git");
        System.out.println();
        System.out.println("  Education");
        System.out.println("  B.Tech in Computer Science - SVNIT Surat - 2020");
        System.out.println();
        System.out.println("  Experience");
        System.out.println("  Java Developer at TCS  2020 - 2024");
        System.out.println("  Software Intern at Infosys  2019 - 2020");
        System.out.println();
        System.out.println("  JOB DESCRIPTION FORMAT (data/jobs/job1.txt)");
        System.out.println("  ─────────────────────────────────────────────");
        System.out.println("  Job Title: Senior Java Developer");
        System.out.println("  Company: Tech Corp");
        System.out.println("  Required Skills: Java, Spring Boot, SQL, REST API, Docker");
        System.out.println("  2+ years of experience required.");
        System.out.println();
        System.out.println("  SCORING WEIGHTS");
        System.out.println("  ─────────────────────────────────────────────");
        System.out.println("  Keyword Match  : 60 points");
        System.out.println("  Experience     : 25 points");
        System.out.println("  Education      : 15 points");
        System.out.println("  ─────────────────────────────────────────────");
        System.out.println("  Total          : 100 points");
        System.out.println();
    }

    // ── Utility ───────────────────────────────────────────────────────────

    private static void noResults() {
        System.out.println("  [!] No screening results yet. Run option 1 first.\n");
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
