package com.resumescreener.model;

import java.util.*;

/**
 * Represents a job posting with required skills, qualifications, and weights.
 */
public class JobDescription {
    private String jobTitle;
    private String companyName;
    private String description;
    private Map<String, Double> skillWeights; // skill -> importance weight
    private int minExperienceYears;
    private List<String> preferredQualifications;
    private String filePath;

    public JobDescription() {
        this.skillWeights = new LinkedHashMap<>();
        this.preferredQualifications = new ArrayList<>();
        this.minExperienceYears = 0;
    }

    public JobDescription(String jobTitle, String companyName) {
        this();
        this.jobTitle = jobTitle;
        this.companyName = companyName;
    }

    public void addRequiredSkill(String skill, double weight) {
        if (skill != null && !skill.isBlank()) {
            skillWeights.put(skill.trim().toLowerCase(), weight);
        }
    }

    public void addRequiredSkill(String skill) {
        addRequiredSkill(skill, 1.0);
    }

    public double getSkillWeight(String skill) {
        return skillWeights.getOrDefault(skill.toLowerCase(), 0.0);
    }

    public List<String> getRequiredSkills() {
        return new ArrayList<>(skillWeights.keySet());
    }

    public void addPreferredQualification(String qual) {
        preferredQualifications.add(qual);
    }

    @Override
    public String toString() {
        return jobTitle + " @ " + companyName
                + " | Required Skills: " + skillWeights.keySet()
                + " | Min Exp: " + minExperienceYears + " yrs";
    }

    // Getters & Setters
    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Double> getSkillWeights() {
        return skillWeights;
    }

    public void setSkillWeights(Map<String, Double> skillWeights) {
        this.skillWeights = skillWeights;
    }

    public int getMinExperienceYears() {
        return minExperienceYears;
    }

    public void setMinExperienceYears(int minExperienceYears) {
        this.minExperienceYears = minExperienceYears;
    }

    public List<String> getPreferredQualifications() {
        return preferredQualifications;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
