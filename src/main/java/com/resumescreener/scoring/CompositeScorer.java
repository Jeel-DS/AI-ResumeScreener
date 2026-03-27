package com.resumescreener.scoring;

import com.resumescreener.exception.ScoringException;
import com.resumescreener.model.Candidate;
import com.resumescreener.model.JobDescription;
import com.resumescreener.model.ScreeningResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Combines multiple ScoringStrategy objects.
 * Each strategy contributes its own score; results are summed into a ScreeningResult.
 * Demonstrates: Composite Pattern, Strategy Pattern, Generics
 */
public class CompositeScorer {

    private final List<ScoringStrategy> strategies = new ArrayList<>();
    private double shortlistThreshold = 50.0;

    public CompositeScorer() {}

    /**
     * Add a scoring strategy to the composite.
     */
    public void addStrategy(ScoringStrategy strategy) {
        if (strategy == null) throw new ScoringException("Cannot add a null strategy.");
        strategies.add(strategy);
    }

    /**
     * Scores a single candidate using all registered strategies.
     * Returns a ScreeningResult with full score breakdown.
     */
    public ScreeningResult scoreCandidate(Candidate candidate, JobDescription jd) {
        if (candidate == null) throw new ScoringException("Candidate cannot be null.");
        if (jd == null)        throw new ScoringException("JobDescription cannot be null.");

        ScreeningResult result = new ScreeningResult(candidate);
        double total = 0.0;

        for (ScoringStrategy strategy : strategies) {
            try {
                double s = strategy.score(candidate, jd);
                // Clamp each sub-score to avoid negatives
                s = Math.max(0.0, s);
                result.addScoreComponent(strategy.getStrategyName(), Math.round(s * 10.0) / 10.0);
                total += s;
            } catch (Exception e) {
                // If one strategy fails, record 0 and continue
                result.addScoreComponent(strategy.getStrategyName() + " [ERROR]", 0.0);
            }
        }

        result.setTotalScore(Math.min(100.0, total));
        result.setShortlisted(total >= shortlistThreshold);

        // Generate feedback string
        result.setFeedback(generateFeedback(result, jd));
        return result;
    }

    private String generateFeedback(ScreeningResult result, JobDescription jd) {
        double score = result.getTotalScore();
        if (score >= 80) return "Excellent match! Strongly recommend for interview.";
        if (score >= 65) return "Good match. Recommended for first-round interview.";
        if (score >= 50) return "Moderate match. Consider for screening call.";
        if (score >= 30) return "Partial match. Missing key skills for " + jd.getJobTitle() + ".";
        return "Poor match. Does not meet minimum requirements.";
    }

    public void setShortlistThreshold(double threshold) {
        this.shortlistThreshold = threshold;
    }

    public double getShortlistThreshold() {
        return shortlistThreshold;
    }

    public int getStrategyCount() {
        return strategies.size();
    }
}
