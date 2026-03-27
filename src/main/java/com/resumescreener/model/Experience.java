package com.resumescreener.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one work experience entry on a resume.
 */
public class Experience {
    private String jobTitle;
    private String company;
    private int startYear;
    private int endYear;       // 0 = present/current
    private List<String> responsibilities;

    public Experience(String jobTitle, String company, int startYear, int endYear) {
        this.jobTitle = jobTitle;
        this.company = company;
        this.startYear = startYear;
        this.endYear = endYear;
        this.responsibilities = new ArrayList<>();
    }

    /**
     * Returns approximate duration in years.
     */
    public int getDurationYears() {
        int end = (endYear == 0) ? java.time.Year.now().getValue() : endYear;
        return Math.max(0, end - startYear);
    }

    public void addResponsibility(String resp) {
        responsibilities.add(resp);
    }

    @Override
    public String toString() {
        String endStr = (endYear == 0) ? "Present" : String.valueOf(endYear);
        return jobTitle + " at " + company + " (" + startYear + " - " + endStr + ")";
    }

    // Getters & Setters
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public int getStartYear() { return startYear; }
    public void setStartYear(int startYear) { this.startYear = startYear; }

    public int getEndYear() { return endYear; }
    public void setEndYear(int endYear) { this.endYear = endYear; }

    public List<String> getResponsibilities() { return responsibilities; }
    public void setResponsibilities(List<String> responsibilities) { this.responsibilities = responsibilities; }
}
