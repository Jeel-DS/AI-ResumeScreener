package com.resumescreener.scoring;

import com.resumescreener.model.Candidate;
import com.resumescreener.model.JobDescription;

/**
 * Scoring strategy: awards points based on highest education degree.
 * PhD=15, Master=12, Bachelor=8, Diploma=4, None=0
 * Demonstrates: Strategy Pattern, Polymorphism
 */
public class EducationScoreStrategy implements ScoringStrategy {

    private static final double MAX_SCORE = 15.0;

    @Override
    public double score(Candidate candidate, JobDescription jd) {
        int level = candidate.getHighestEducationLevel();
        switch (level) {
            case 4: return MAX_SCORE;           // PhD / Doctorate
            case 3: return MAX_SCORE * 0.80;    // Master's
            case 2: return MAX_SCORE * 0.55;    // Bachelor's
            case 1: return MAX_SCORE * 0.28;    // Diploma / Associate
            default: return 0.0;                // No formal education listed
        }
    }

    @Override
    public String getStrategyName() {
        return "Education Score (15%)";
    }
}
