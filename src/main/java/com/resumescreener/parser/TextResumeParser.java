package com.resumescreener.parser;

import com.resumescreener.exception.ResumeParseException;
import com.resumescreener.model.Candidate;
import com.resumescreener.model.Education;
import com.resumescreener.model.Experience;
import com.resumescreener.util.FileUtil;

import java.util.*;
import java.util.regex.*;

/**
 * Parses plain-text (.txt) resumes using Regex patterns.
 * Demonstrates: Interface implementation, Encapsulation
 */
public class TextResumeParser implements ResumeParser {

    // ── Regex Patterns ────────────────────────────────────────────────────
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("(\\+?\\d[\\d\\s\\-().]{7,14}\\d)");

    private static final Pattern YEAR_PATTERN =
            Pattern.compile("\\b(19|20)\\d{2}\\b");

    // Known technical and soft skills for keyword matching
    private static final List<String> KNOWN_SKILLS = Arrays.asList(
        "java", "python", "c++", "c#", "javascript", "typescript", "kotlin", "swift",
        "sql", "mysql", "postgresql", "mongodb", "redis", "oracle",
        "spring", "spring boot", "hibernate", "maven", "gradle",
        "react", "angular", "vue", "node.js", "express",
        "html", "css", "restful", "rest api", "graphql", "microservices",
        "docker", "kubernetes", "aws", "azure", "gcp", "linux", "git", "jenkins",
        "machine learning", "deep learning", "tensorflow", "pytorch", "nlp",
        "data analysis", "data science", "tableau", "power bi", "excel",
        "agile", "scrum", "jira", "testing", "junit", "selenium",
        "android", "ios", "flutter", "react native",
        "communication", "teamwork", "leadership", "problem solving", "critical thinking"
    );

    @Override
    public Candidate parse(String filePath) {
        try {
            String content = FileUtil.readFileAsString(filePath);
            if (content == null || content.isBlank()) {
                throw new ResumeParseException("Resume file is empty: " + filePath);
            }

            Candidate candidate = new Candidate();
            candidate.setResumeFilePath(filePath);

            extractName(content, candidate);
            extractEmail(content, candidate);
            extractPhone(content, candidate);
            extractSkills(content, candidate);
            extractEducation(content, candidate);
            extractExperience(content, candidate);
            extractSummary(content, candidate);

            return candidate;

        } catch (ResumeParseException e) {
            throw e;
        } catch (Exception e) {
            throw new ResumeParseException("Failed to parse resume: " + filePath, e);
        }
    }

    @Override
    public boolean isSupported(String fileExtension) {
        return "txt".equalsIgnoreCase(fileExtension);
    }

    // ── Private Extraction Methods ─────────────────────────────────────────

    private void extractName(String content, Candidate candidate) {
        String[] lines = content.split("\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isBlank()) continue;
            // Skip lines that look like headers/labels
            if (line.toLowerCase().startsWith("name:")) {
                String name = line.substring(5).trim();
                String[] parts = name.split("\\s+");
                if (parts.length >= 2) {
                    candidate.setFirstName(parts[0]);
                    candidate.setLastName(String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)));
                } else {
                    candidate.setFirstName(name);
                    candidate.setLastName("");
                }
                return;
            }
            // First non-empty line that doesn't contain email/phone and has 2+ words
            if (!EMAIL_PATTERN.matcher(line).find()
                    && !PHONE_PATTERN.matcher(line).find()
                    && line.split("\\s+").length >= 2
                    && line.split("\\s+").length <= 5
                    && line.matches("[A-Za-z .'-]+")) {
                String[] parts = line.split("\\s+");
                candidate.setFirstName(parts[0]);
                candidate.setLastName(parts.length > 1
                        ? String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)) : "");
                return;
            }
        }
        candidate.setFirstName("Unknown");
        candidate.setLastName("");
    }

    private void extractEmail(String content, Candidate candidate) {
        Matcher m = EMAIL_PATTERN.matcher(content);
        if (m.find()) candidate.setEmail(m.group());
        else candidate.setEmail("N/A");
    }

    private void extractPhone(String content, Candidate candidate) {
        Matcher m = PHONE_PATTERN.matcher(content);
        if (m.find()) candidate.setPhone(m.group().trim());
        else candidate.setPhone("N/A");
    }

    private void extractSkills(String content, Candidate candidate) {
        String lower = content.toLowerCase();

        // First: look for SKILLS section block
        int skillsStart = findSectionStart(lower, "skills");
        int skillsEnd   = findNextSectionStart(lower, skillsStart + 1);
        String skillsBlock = skillsStart >= 0
                ? content.substring(skillsStart, skillsEnd == -1 ? content.length() : skillsEnd)
                : content;

        String blockLower = skillsBlock.toLowerCase();

        // Match all known skills present in the block
        for (String skill : KNOWN_SKILLS) {
            if (blockLower.contains(skill)) {
                candidate.addSkill(skill);
            }
        }

        // Also extract comma/pipe-separated tokens from the skills section
        if (skillsStart >= 0) {
            String[] tokens = skillsBlock.split("[,|\\n\\r•\\-*]+");
            for (String token : tokens) {
                String t = token.trim().toLowerCase()
                        .replaceAll("[^a-z0-9+.# ]", "").trim();
                if (t.length() > 1 && t.length() < 30 && !t.isBlank()) {
                    candidate.addSkill(t);
                }
            }
        }
    }

    private void extractEducation(String content, Candidate candidate) {
        int start = findSectionStart(content.toLowerCase(), "education");
        if (start < 0) return;

        int end = findNextSectionStart(content.toLowerCase(), start + 1);
        String block = content.substring(start, end == -1 ? content.length() : end);
        String[] lines = block.split("\\n");

        for (String line : lines) {
            line = line.trim();
            if (line.isBlank()) continue;

            // Look for degree keywords
            String lower = line.toLowerCase();
            boolean hasDegree = lower.contains("bachelor") || lower.contains("master")
                    || lower.contains("phd") || lower.contains("b.tech")
                    || lower.contains("btech") || lower.contains("m.tech")
                    || lower.contains("mtech") || lower.contains("bsc")
                    || lower.contains("msc") || lower.contains("mba")
                    || lower.contains("diploma") || lower.contains("b.e")
                    || lower.contains("m.e") || lower.contains("bca")
                    || lower.contains("doctorate");

            if (hasDegree) {
                // Extract year from line
                Matcher yearMatcher = YEAR_PATTERN.matcher(line);
                int year = 2020;
                if (yearMatcher.find()) year = Integer.parseInt(yearMatcher.group());

                // Guess institution — next line or same line after dash/comma
                String institution = "Unknown University";
                String[] parts = line.split("[-,|]");
                if (parts.length > 1) {
                    institution = parts[parts.length - 1].trim();
                }

                candidate.addEducation(new Education(line.split("[-,|]")[0].trim(), institution, year));
            }
        }
    }

    private void extractExperience(String content, Candidate candidate) {
        int start = findSectionStart(content.toLowerCase(), "experience");
        if (start < 0) start = findSectionStart(content.toLowerCase(), "work history");
        if (start < 0) start = findSectionStart(content.toLowerCase(), "employment");
        if (start < 0) return;

        int end = findNextSectionStart(content.toLowerCase(), start + 1);
        String block = content.substring(start, end == -1 ? content.length() : end);
        String[] lines = block.split("\\n");

        String currentTitle = null, currentCompany = null;
        int startYear = 0, endYear = 0;

        for (String line : lines) {
            line = line.trim();
            if (line.isBlank()) continue;

            // Detect year ranges like "2019 - 2022" or "2020 – Present"
            Pattern yearRange = Pattern.compile("(\\d{4})\\s*[-–—]\\s*(\\d{4}|present|current)", Pattern.CASE_INSENSITIVE);
            Matcher yrm = yearRange.matcher(line);
            if (yrm.find()) {
                if (currentTitle != null) {
                    candidate.addExperience(new Experience(currentTitle,
                            currentCompany != null ? currentCompany : "Unknown Company",
                            startYear, endYear));
                }
                startYear = Integer.parseInt(yrm.group(1));
                String endStr = yrm.group(2).toLowerCase();
                endYear = (endStr.equals("present") || endStr.equals("current")) ? 0
                        : Integer.parseInt(endStr);

                // Job title is likely before the year on the same line
                String beforeYear = line.substring(0, yrm.start()).trim()
                        .replaceAll("[|,\\-–]", "").trim();
                if (!beforeYear.isBlank()) currentTitle = beforeYear;
                else currentTitle = "Software Developer"; // default

                // Company may be on same line after year
                String afterYear = line.substring(yrm.end()).trim()
                        .replaceAll("^[|,\\-–@at]+", "").trim();
                currentCompany = afterYear.isBlank() ? "Unknown Company" : afterYear;
            }
        }

        // Add last experience
        if (currentTitle != null) {
            candidate.addExperience(new Experience(currentTitle,
                    currentCompany != null ? currentCompany : "Unknown Company",
                    startYear, endYear));
        }
    }

    private void extractSummary(String content, Candidate candidate) {
        int start = findSectionStart(content.toLowerCase(), "summary");
        if (start < 0) start = findSectionStart(content.toLowerCase(), "objective");
        if (start < 0) start = findSectionStart(content.toLowerCase(), "profile");
        if (start < 0) return;

        int end = findNextSectionStart(content.toLowerCase(), start + 1);
        String block = content.substring(start, end == -1 ? Math.min(content.length(), start + 400) : end);
        // Remove the section header line
        String[] lines = block.split("\\n");
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < lines.length && i < 5; i++) {
            if (!lines[i].isBlank()) sb.append(lines[i].trim()).append(" ");
        }
        candidate.setSummary(sb.toString().trim());
    }

    // ── Utility Helpers ───────────────────────────────────────────────────

    private static final List<String> SECTION_HEADERS = Arrays.asList(
        "summary", "objective", "profile", "skills", "technical skills",
        "education", "experience", "work history", "employment",
        "projects", "certifications", "achievements", "references"
    );

    private int findSectionStart(String content, String sectionName) {
        // Match section header at start of line (case-insensitive)
        Pattern p = Pattern.compile("(?m)^\\s*" + Pattern.quote(sectionName) + "\\s*:?\\s*$",
                Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(content);
        return m.find() ? m.start() : -1;
    }

    private int findNextSectionStart(String content, int after) {
        int earliest = -1;
        for (String header : SECTION_HEADERS) {
            Pattern p = Pattern.compile("(?m)^\\s*" + Pattern.quote(header) + "\\s*:?\\s*$",
                    Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(content);
            while (m.find()) {
                if (m.start() > after && (earliest == -1 || m.start() < earliest)) {
                    earliest = m.start();
                }
            }
        }
        return earliest;
    }
}
