package com.resumescreener.util;

import com.resumescreener.model.ScreeningResult;
import com.resumescreener.model.Candidate;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Generates formatted shortlist reports as .txt files.
 * Demonstrates: Composition, File I/O, String formatting
 */
public class ReportGenerator {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int LINE_WIDTH = 72;

    /**
     * Generates a full text report and saves it to the output directory.
     * @return the absolute path of the generated file
     */
    public String generateTextReport(List<ScreeningResult> results, String outputDirectory) {
        FileUtil.ensureDirectoryExists(outputDirectory);

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName  = "screening_report_" + timestamp + ".txt";
        String fullPath  = outputDirectory + File.separator + fileName;

        String content = buildReport(results);
        FileUtil.writeToFile(content, fullPath);
        return fullPath;
    }

    private String buildReport(List<ScreeningResult> results) {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(LINE_WIDTH);
        String dash = "-".repeat(LINE_WIDTH);

        long shortlistedCount = results.stream().filter(ScreeningResult::isShortlisted).count();
        double avgScore = results.stream()
                .mapToDouble(ScreeningResult::getTotalScore).average().orElse(0.0);

        // ── Header ──
        sb.append(line).append("\n");
        sb.append(center("AI-POWERED RESUME SCREENER", LINE_WIDTH)).append("\n");
        sb.append(center("Candidate Screening Report", LINE_WIDTH)).append("\n");
        sb.append(center("Generated: " + LocalDateTime.now().format(DATE_FMT), LINE_WIDTH)).append("\n");
        sb.append(line).append("\n\n");

        // ── Summary Stats ──
        sb.append("SUMMARY\n");
        sb.append(dash).append("\n");
        sb.append(String.format("  Total Candidates  : %d%n", results.size()));
        sb.append(String.format("  Shortlisted       : %d%n", shortlistedCount));
        sb.append(String.format("  Rejected          : %d%n", results.size() - shortlistedCount));
        sb.append(String.format("  Average Score     : %.1f / 100%n", avgScore));
        sb.append(String.format("  Top Score         : %.1f%n",
                results.stream().mapToDouble(ScreeningResult::getTotalScore).max().orElse(0)));
        sb.append("\n");

        // ── Shortlisted Candidates ──
        sb.append("SHORTLISTED CANDIDATES\n");
        sb.append(dash).append("\n");
        sb.append(String.format("  %-4s %-25s %-30s %-8s %s%n",
                "Rank", "Name", "Email", "Score", "Feedback"));
        sb.append("  " + "-".repeat(LINE_WIDTH - 2)).append("\n");

        results.stream()
               .filter(ScreeningResult::isShortlisted)
               .forEach(r -> {
                   Candidate c = r.getCandidate();
                   sb.append(String.format("  #%-3d %-25s %-30s %-8.1f %s%n",
                           r.getRank(),
                           truncate(c.getFullName(), 25),
                           truncate(c.getEmail(), 30),
                           r.getTotalScore(),
                           r.getFeedback()));
               });

        if (shortlistedCount == 0) sb.append("  (No candidates met the shortlist threshold)\n");
        sb.append("\n");

        // ── Full Rankings ──
        sb.append("FULL RANKINGS\n");
        sb.append(dash).append("\n");

        for (ScreeningResult r : results) {
            Candidate c = r.getCandidate();
            sb.append(String.format("%n  Rank #%d  |  %s  |  Score: %.1f/100  |  %s%n",
                    r.getRank(), c.getFullName(), r.getTotalScore(),
                    r.isShortlisted() ? "SHORTLISTED" : "Not Shortlisted"));
            sb.append(String.format("  Email: %s  |  Phone: %s%n", c.getEmail(), c.getPhone()));
            sb.append(String.format("  Experience: %d yr(s)  |  Skills: %d listed%n",
                    c.calculateTotalExperience(), c.getSkills().size()));

            if (!c.getSkills().isEmpty()) {
                sb.append("  Skills: ").append(String.join(", ", c.getSkills())).append("\n");
            }

            // Score breakdown
            sb.append("  Score Breakdown:\n");
            for (Map.Entry<String, Double> entry : r.getScoreBreakdown().entrySet()) {
                sb.append(String.format("    %-35s : %5.1f%n", entry.getKey(), entry.getValue()));
            }
            sb.append("  Feedback: ").append(r.getFeedback()).append("\n");
            sb.append("  ").append("-".repeat(LINE_WIDTH - 2)).append("\n");
        }

        sb.append("\n").append(line).append("\n");
        sb.append(center("End of Report", LINE_WIDTH)).append("\n");
        sb.append(line).append("\n");

        return sb.toString();
    }

    public String generateSummaryStats(List<ScreeningResult> results) {
        long shortlisted = results.stream().filter(ScreeningResult::isShortlisted).count();
        double avg = results.stream().mapToDouble(ScreeningResult::getTotalScore).average().orElse(0);
        return String.format("Total: %d | Shortlisted: %d | Avg Score: %.1f",
                results.size(), shortlisted, avg);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private String center(String text, int width) {
        if (text.length() >= width) return text;
        int pad = (width - text.length()) / 2;
        return " ".repeat(pad) + text;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 3) + "...";
    }
}
