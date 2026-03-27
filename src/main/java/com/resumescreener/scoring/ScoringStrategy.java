package com.resumescreener.scoring;

import com.resumescreener.model.Candidate;
import com.resumescreener.model.JobDescription;

/**
 * Strategy interface for all scoring algorithms.
 * Demonstrates: Strategy Pattern, Interface, Abstraction
 */
public interface ScoringStrategy {
    /**
     * Scores a candidate against a job description.
     * @return score value (0.0 to the strategy's max)
     */
    double score(Candidate candidate, JobDescription jd);

    /**
     * Human-readable name for this strategy (used in score breakdown report).
     */
    String getStrategyName();
}
