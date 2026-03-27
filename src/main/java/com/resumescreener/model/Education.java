package com.resumescreener.model;

/**
 * Represents one educational qualification on a resume.
 */
public class Education {
    private String degree;
    private String fieldOfStudy;
    private String institution;
    private int graduationYear;
    private double gpa;

    public Education(String degree, String fieldOfStudy, String institution, int graduationYear, double gpa) {
        this.degree = degree;
        this.fieldOfStudy = fieldOfStudy;
        this.institution = institution;
        this.graduationYear = graduationYear;
        this.gpa = gpa;
    }

    public Education(String degree, String institution, int graduationYear) {
        this(degree, "", institution, graduationYear, 0.0);
    }

    /**
     * Returns a numeric level for the degree:
     * PhD=4, Master=3, Bachelor=2, Diploma=1, Other=0
     */
    public int getDegreeLevel() {
        String deg = degree.toLowerCase();
        if (deg.contains("phd") || deg.contains("doctorate") || deg.contains("doctor")) return 4;
        if (deg.contains("master") || deg.contains("msc") || deg.contains("mba") || deg.contains("me ") || deg.contains("m.e") || deg.contains("mtech") || deg.contains("m.tech")) return 3;
        if (deg.contains("bachelor") || deg.contains("bsc") || deg.contains("be ") || deg.contains("b.e") || deg.contains("btech") || deg.contains("b.tech") || deg.contains("bca") || deg.contains("bcs")) return 2;
        if (deg.contains("diploma") || deg.contains("associate")) return 1;
        return 0;
    }

    @Override
    public String toString() {
        return degree + (fieldOfStudy.isEmpty() ? "" : " in " + fieldOfStudy)
                + " from " + institution + " (" + graduationYear + ")"
                + (gpa > 0 ? " GPA: " + gpa : "");
    }

    // Getters & Setters
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }
}
