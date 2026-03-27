package com.resumescreener.scoring;

import com.resumescreener.model.Candidate;
import com.resumescreener.model.JobDescription;

import java.util.List;
import java.util.Map;

/**
 * Scoring strategy: matches candidate skills against JD required skills.
 * Each matched skill earns its weight. Score normalized to MAX_SCORE.
 * Demonstrates: Strategy Pattern, Interface implementation
 */
public class KeywordMatchingStrategy implements ScoringStrategy {

    private static final double MAX_SCORE = 60.0;
    private final boolean caseSensitive;

    public KeywordMatchingStrategy() {
        this.caseSensitive = false;
    }

    public KeywordMatchingStrategy(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    @Override
    public double score(Candidate candidate, JobDescription jd) {
        List<String> candidateSkills = candidate.getSkills();
        Map<String, Double> requiredSkills = jd.getSkillWeights();

        if (requiredSkills.isEmpty()) return 0.0;

        double totalWeight = requiredSkills.values().stream()
                .mapToDouble(Double::doubleValue).sum();

        if (totalWeight == 0) return 0.0;

        double earnedWeight = 0.0;
        for (Map.Entry<String, Double> entry : requiredSkills.entrySet()) {
            String required = entry.getKey();
            double weight   = entry.getValue();

            boolean matched = candidateSkills.stream().anyMatch(skill ->
                caseSensitive
                    ? skill.contains(required) || required.contains(skill)
                    : skill.toLowerCase().contains(required.toLowerCase())
                      || required.toLowerCase().contains(skill.toLowerCase())
            );

            if (matched) earnedWeight += weight;
        }

        return (earnedWeight / totalWeight) * MAX_SCORE;
    }

    @Override
    public String getStrategyName() {
        return "Keyword Matching (60%)";
    }
}
