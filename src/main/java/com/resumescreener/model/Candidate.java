package com.resumescreener.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a job applicant parsed from a resume file.
 * Demonstrates: Inheritance (extends Person), Encapsulation, Polymorphism (displayProfile)
 */
public class Candidate extends Person {
    private List<String> skills;
    private List<Education> educationList;
    private List<Experience> experienceList;
    private double score;
    private String resumeFilePath;
    private String summary;

    public Candidate() {
        super();
        this.skills = new ArrayList<>();
        this.educationList = new ArrayList<>();
        this.experienceList = new ArrayList<>();
        this.score = 0.0;
    }

    public Candidate(String firstName, String lastName, String email, String phone) {
        super(firstName, lastName, email, phone);
        this.skills = new ArrayList<>();
        this.educationList = new ArrayList<>();
        this.experienceList = new ArrayList<>();
        this.score = 0.0;
    }

    /**
     * Concrete implementation of abstract method from Person.
     * Demonstrates: Polymorphism
     */
    @Override
    public void displayProfile() {
        System.out.println("========================================");
        System.out.println("  CANDIDATE PROFILE");
        System.out.println("========================================");
        System.out.println("Name    : " + getFullName());
        System.out.println("Email   : " + email);
        System.out.println("Phone   : " + phone);
        System.out.println("Score   : " + String.format("%.1f", score) + "/100");
        System.out.println("Skills  : " + String.join(", ", skills));
        System.out.println("Education:");
        for (Education edu : educationList) System.out.println("  - " + edu);
        System.out.println("Experience:");
        for (Experience exp : experienceList) System.out.println("  - " + exp);
        System.out.println("========================================");
    }

    /**
     * Calculates total years of experience across all jobs.
     */
    public int calculateTotalExperience() {
        return experienceList.stream()
                .mapToInt(Experience::getDurationYears)
                .sum();
    }

    /**
     * Returns highest education level from the list.
     */
    public int getHighestEducationLevel() {
        return educationList.stream()
                .mapToInt(Education::getDegreeLevel)
                .max()
                .orElse(0);
    }

    public void addSkill(String skill) {
        if (skill != null && !skill.isBlank() && !skills.contains(skill.trim())) {
            skills.add(skill.trim());
        }
    }

    public void addEducation(Education education) {
        educationList.add(education);
    }

    public void addExperience(Experience experience) {
        experienceList.add(experience);
    }

    /**
     * Formats candidate info as a single-line report entry.
     */
    public String toReportString() {
        return String.format("%-25s | %-30s | Score: %5.1f | Skills: %d | Exp: %d yrs",
                getFullName(), email, score, skills.size(), calculateTotalExperience());
    }

    // Getters & Setters
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public List<Education> getEducationList() { return educationList; }
    public void setEducationList(List<Education> educationList) { this.educationList = educationList; }

    public List<Experience> getExperienceList() { return experienceList; }
    public void setExperienceList(List<Experience> experienceList) { this.experienceList = experienceList; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public String getResumeFilePath() { return resumeFilePath; }
    public void setResumeFilePath(String resumeFilePath) { this.resumeFilePath = resumeFilePath; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
