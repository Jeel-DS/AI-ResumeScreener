package com.resumescreener.service;

import com.resumescreener.model.JobDescription;
import com.resumescreener.model.ScreeningResult;
import com.resumescreener.observer.ProgressTracker;
import com.resumescreener.observer.ReportObserver;
import com.resumescreener.observer.ScreeningObserver;
import com.resumescreener.parser.JobDescriptionParser;
import com.resumescreener.util.AppConfig;
import com.resumescreener.util.FileUtil;
import com.resumescreener.util.ReportGenerator;

import java.util.ArrayList;
import java.util.List;

/**
 * Application service layer — called by Main or the GUI.
 * Coordinates engine, parsers, observers, and reporting.
 * Demonstrates: Composition, Dependency injection, Service layer pattern
 */
public class ScreeningService {

    private final ScreeningEngine engine;
    private final JobDescriptionParser jdParser;
    private final ReportGenerator reportGenerator;
    private final AppConfig config;

    public ScreeningService() {
        this.engine          = ScreeningEngine.getInstance();
        this.jdParser        = new JobDescriptionParser();
        this.reportGenerator = new ReportGenerator();
        this.config          = AppConfig.getInstance();
    }

    /**
     * Full pipeline: load JD → discover resumes → screen → return results.
     *
     * @param jdFilePath    path to the job description .txt file
     * @param resumeFolder  folder containing resume .txt files
     * @return ranked list of ScreeningResult
     */
    public List<ScreeningResult> runFullScreening(String jdFilePath, String resumeFolder) {
        // 1. Parse job description
        JobDescription jd = loadJobDescription(jdFilePath);
        System.out.println("\n  Job: " + jd.getJobTitle() + " @ " + jd.getCompanyName());
        System.out.println("  Required Skills : " + jd.getRequiredSkills());
        System.out.println("  Min Experience  : " + jd.getMinExperienceYears() + " yr(s)");
        System.out.println();

        // 2. Discover resume files
        List<String> resumePaths = loadResumePaths(resumeFolder);
        if (resumePaths.isEmpty()) {
            System.out.println("  [WARNING] No .txt resume files found in: " + resumeFolder);
            return new ArrayList<>();
        }
        System.out.println("  Found " + resumePaths.size() + " resume(s). Screening...\n");

        // 3. Register observers
        String outputDir = config.get("output.dir", "output");
        ProgressTracker progressTracker = new ProgressTracker(resumePaths.size());
        ReportObserver  reportObserver  = new ReportObserver(outputDir);

        engine.addObserver(progressTracker);
        engine.addObserver(reportObserver);

        // 4. Run screening
        List<ScreeningResult> results = engine.screenAll(resumePaths, jd);

        // 5. Clean up observers for next run
        engine.removeObserver(progressTracker);
        engine.removeObserver(reportObserver);

        return results;
    }

    /**
     * Loads and parses a job description file.
     */
    public JobDescription loadJobDescription(String filePath) {
        return jdParser.parse(filePath);
    }

    /**
     * Returns all .txt file paths from the given folder.
     */
    public List<String> loadResumePaths(String folderPath) {
        return FileUtil.getFilesInDirectory(folderPath, "txt");
    }

    /**
     * Manually adds an extra observer before screening (e.g. a GUI progress observer).
     */
    public void addObserver(ScreeningObserver observer) {
        engine.addObserver(observer);
    }

    public void setShortlistThreshold(double threshold) {
        engine.setShortlistThreshold(threshold);
    }

    public List<ScreeningResult> getShortlisted(List<ScreeningResult> results) {
        return engine.getShortlisted(results);
    }

    public List<ScreeningResult> getTopN(List<ScreeningResult> results, int n) {
        return engine.getTopN(results, n);
    }

    public String generateReport(List<ScreeningResult> results) {
        String outputDir = config.get("output.dir", "output");
        return reportGenerator.generateTextReport(results, outputDir);
    }
}
