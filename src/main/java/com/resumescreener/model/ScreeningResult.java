package com.resumescreener.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Holds the final score and breakdown for one candidate after screening.
 */
public class ScreeningResult implements Comparable<ScreeningResult> {
    private Candidate candidate;
    private double totalScore;
    private Map<String, Double> scoreBreakdown;   // strategy name -> score
    private boolean shortlisted;
    private int rank;
    private String feedback;

    public ScreeningResult(Candidate candidate) {
        this.candidate = candidate;
        this.totalScore = 0.0;
        this.scoreBreakdown = new LinkedHashMap<>();
        this.shortlisted = false;
        this.rank = 0;
    }

    public void addScoreComponent(String strategyName, double score) {
        scoreBreakdown.put(strategyName, score);
    }

    public boolean isShortlisted() {
        return shortlisted;
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Rank #%d | %s | Score: %.1f/100 | %s\n",
                rank, candidate.getFullName(), totalScore,
                shortlisted ? "SHORTLISTED" : "Not Shortlisted"));
        sb.append("  Score Breakdown:\n");
        scoreBreakdown.forEach((k, v) ->
                sb.append(String.format("    %-30s : %.1f\n", k, v)));
        return sb.toString();
    }

    /**
     * Natural ordering: higher score = lower rank (ascending rank, descending score).
     */
    @Override
    public int compareTo(ScreeningResult other) {
        return Double.compare(other.totalScore, this.totalScore);
    }

    // Getters & Setters
    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) {
        this.totalScore = Math.min(100.0, Math.max(0.0, totalScore));
        candidate.setScore(this.totalScore);
    }

    public Map<String, Double> getScoreBreakdown() { return scoreBreakdown; }

    public void setShortlisted(boolean shortlisted) { this.shortlisted = shortlisted; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
}
