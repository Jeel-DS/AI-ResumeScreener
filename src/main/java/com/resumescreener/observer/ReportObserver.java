package com.resumescreener.observer;

import com.resumescreener.model.ScreeningResult;
import com.resumescreener.util.ReportGenerator;
import java.util.List;

/**
 * Automatically generates a report file when screening completes.
 * Demonstrates: Observer Pattern, Composition
 */
public class ReportObserver implements ScreeningObserver {

    private final String outputDirectory;
    private final ReportGenerator reportGenerator;
    private String lastReportPath;

    public ReportObserver(String outputDirectory) {
        this.outputDirectory   = outputDirectory;
        this.reportGenerator   = new ReportGenerator();
    }

    @Override
    public void onCandidateScored(ScreeningResult result) {
        // Nothing to do per-candidate — we wait for completion
    }

    @Override
    public void onScreeningComplete(List<ScreeningResult> allResults) {
        try {
            lastReportPath = reportGenerator.generateTextReport(allResults, outputDirectory);
            System.out.println("  Report saved → " + lastReportPath);
        } catch (Exception e) {
            System.err.println("  [WARNING] Could not auto-generate report: " + e.getMessage());
        }
    }

    @Override
    public void onError(String candidateFilePath, Exception e) {
        // Errors are handled by ProgressTracker; nothing extra needed here
    }

    public String getLastReportPath() {
        return lastReportPath;
    }
}
