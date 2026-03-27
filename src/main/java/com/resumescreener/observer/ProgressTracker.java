package com.resumescreener.observer;

import com.resumescreener.model.ScreeningResult;
import java.util.List;

/**
 * Tracks and displays real-time progress of screening in the console.
 * Demonstrates: Observer Pattern, Inheritance (implements ScreeningObserver)
 */
public class ProgressTracker implements ScreeningObserver {

    private int totalCandidates;
    private int processedCount;
    private int errorCount;
    private long startTimeMs;

    public ProgressTracker(int totalCandidates) {
        this.totalCandidates = totalCandidates;
        this.processedCount  = 0;
        this.errorCount      = 0;
        this.startTimeMs     = System.currentTimeMillis();
    }

    @Override
    public void onCandidateScored(ScreeningResult result) {
        processedCount++;
        int percent = (int) ((processedCount / (double) totalCandidates) * 100);
        String bar  = buildProgressBar(percent);
        String status = result.isShortlisted() ? "✓ SHORTLISTED" : "  not listed ";

        System.out.printf("  [%s] %3d%% | %-25s | Score: %5.1f | %s%n",
                bar,
                percent,
                truncate(result.getCandidate().getFullName(), 25),
                result.getTotalScore(),
                status);
    }

    @Override
    public void onScreeningComplete(List<ScreeningResult> allResults) {
        long elapsed = System.currentTimeMillis() - startTimeMs;
        long shortlisted = allResults.stream().filter(ScreeningResult::isShortlisted).count();

        System.out.println();
        System.out.println("  ════════════════════════════════════════════════");
        System.out.printf ("  Screening complete in %.2f seconds.%n", elapsed / 1000.0);
        System.out.printf ("  Total: %d | Shortlisted: %d | Errors: %d%n",
                allResults.size(), shortlisted, errorCount);
        System.out.println("  ════════════════════════════════════════════════");
    }

    @Override
    public void onError(String candidateFilePath, Exception e) {
        errorCount++;
        System.out.printf("  [ERROR] Could not process: %s → %s%n",
                candidateFilePath, e.getMessage());
    }

    public int getProgressPercent() {
        if (totalCandidates == 0) return 100;
        return (int) ((processedCount / (double) totalCandidates) * 100);
    }

    private String buildProgressBar(int percent) {
        int filled = percent / 10;   // 10-char bar
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) bar.append(i < filled ? "█" : "░");
        return bar.toString();
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 3) + "...";
    }
}
