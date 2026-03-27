package com.resumescreener.scoring;

import com.resumescreener.model.Candidate;
import com.resumescreener.model.JobDescription;

/**
 * Scoring strategy: awards points based on years of experience vs minimum required.
 * Demonstrates: Strategy Pattern, Polymorphism
 */
public class ExperienceWeightStrategy implements ScoringStrategy {

    private static final double MAX_SCORE      = 25.0;
    private static final double BONUS_PER_YEAR = 2.0;  // bonus per extra year beyond minimum

    @Override
    public double score(Candidate candidate, JobDescription jd) {
        int candidateYears = candidate.calculateTotalExperience();
        int requiredYears  = jd.getMinExperienceYears();

        if (requiredYears <= 0) {
            // No requirement — award based on raw years (capped)
            return Math.min(MAX_SCORE, candidateYears * BONUS_PER_YEAR);
        }

        if (candidateYears >= requiredYears) {
            double baseScore  = MAX_SCORE * 0.7;                             // 70% for meeting minimum
            double extraYears = candidateYears - requiredYears;
            double bonus      = Math.min(MAX_SCORE * 0.3, extraYears * BONUS_PER_YEAR); // 30% max bonus
            return baseScore + bonus;
        } else {
            // Partial credit: proportion of required years met
            return (candidateYears / (double) requiredYears) * MAX_SCORE * 0.7;
        }
    }

    @Override
    public String getStrategyName() {
        return "Experience Score (25%)";
    }
}
