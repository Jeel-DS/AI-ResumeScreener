package com.resumescreener.service;

import com.resumescreener.exception.ResumeParseException;
import com.resumescreener.factory.ParserFactory;
import com.resumescreener.model.Candidate;
import com.resumescreener.model.JobDescription;
import com.resumescreener.model.ScreeningResult;
import com.resumescreener.observer.ScreeningNotifier;
import com.resumescreener.parser.ResumeParser;
import com.resumescreener.scoring.*;
import com.resumescreener.util.FileUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core orchestrator — parses resumes, scores candidates, ranks results.
 * Demonstrates: Singleton Pattern, Inheritance (extends ScreeningNotifier),
 *               Observer notification, Factory usage, Strategy usage
 */
public class ScreeningEngine extends ScreeningNotifier {

    // ── Singleton ─────────────────────────────────────────────────────────
    private static ScreeningEngine instance;

    private final CompositeScorer scorer;

    private ScreeningEngine() {
        scorer = new CompositeScorer();
        // Register the three scoring strategies
        scorer.addStrategy(new KeywordMatchingStrategy());
        scorer.addStrategy(new ExperienceWeightStrategy());
        scorer.addStrategy(new EducationScoreStrategy());
    }

    public static synchronized ScreeningEngine getInstance() {
        if (instance == null) instance = new ScreeningEngine();
        return instance;
    }

    // ── Core Methods ──────────────────────────────────────────────────────

    /**
     * Screens all resumes against a job description.
     * Fires observer events per candidate and on completion.
     *
     * @param resumePaths list of absolute file paths to resume files
     * @param jd          the job description to screen against
     * @return ranked list of ScreeningResult (best first)
     */
    public List<ScreeningResult> screenAll(List<String> resumePaths, JobDescription jd) {
        List<ScreeningResult> results = new ArrayList<>();

        for (String path : resumePaths) {
            try {
                String ext = FileUtil.getExtension(path);
                ResumeParser parser = ParserFactory.getParser(ext);
                Candidate candidate = parser.parse(path);

                ScreeningResult result = scorer.scoreCandidate(candidate, jd);
                results.add(result);

                // Notify all observers (e.g. ProgressTracker, GUI)
                notifyScored(result);

            } catch (ResumeParseException e) {
                notifyError(path, e);
            } catch (Exception e) {
                notifyError(path, new ResumeParseException("Unexpected error: " + e.getMessage(), e));
            }
        }

        List<ScreeningResult> ranked = rankResults(results);

        // Notify all observers that screening is done
        notifyComplete(ranked);
        return ranked;
    }

    /**
     * Sorts results by score descending and assigns rank numbers.
     */
    public List<ScreeningResult> rankResults(List<ScreeningResult> results) {
        Collections.sort(results);   // Uses ScreeningResult.compareTo (descending score)
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setRank(i + 1);
        }
        return results;
    }

    /**
     * Filters only shortlisted candidates from a ranked list.
     */
    public List<ScreeningResult> getShortlisted(List<ScreeningResult> results) {
        List<ScreeningResult> shortlisted = new ArrayList<>();
        for (ScreeningResult r : results) {
            if (r.isShortlisted()) shortlisted.add(r);
        }
        return shortlisted;
    }

    /**
     * Returns the top N candidates from a ranked list.
     */
    public List<ScreeningResult> getTopN(List<ScreeningResult> results, int n) {
        return results.subList(0, Math.min(n, results.size()));
    }

    public void setShortlistThreshold(double threshold) {
        scorer.setShortlistThreshold(threshold);
    }

    public double getShortlistThreshold() {
        return scorer.getShortlistThreshold();
    }
}
