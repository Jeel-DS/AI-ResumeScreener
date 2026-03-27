package com.resumescreener.parser;

import com.resumescreener.exception.InvalidJobDescriptionException;
import com.resumescreener.model.JobDescription;
import com.resumescreener.util.FileUtil;

import java.util.*;
import java.util.regex.*;

/**
 * Reads and parses .txt job description files into JobDescription objects.
 */
public class JobDescriptionParser {

    // Default skill weights (if not specified explicitly)
    private static final Map<String, Double> DEFAULT_WEIGHTS = new HashMap<>();

    static {
        // Core technical skills weighted higher
        DEFAULT_WEIGHTS.put("java", 2.0);
        DEFAULT_WEIGHTS.put("python", 2.0);
        DEFAULT_WEIGHTS.put("sql", 1.5);
        DEFAULT_WEIGHTS.put("spring boot", 1.8);
        DEFAULT_WEIGHTS.put("machine learning", 2.0);
        DEFAULT_WEIGHTS.put("leadership", 1.2);
    }

    public JobDescription parse(String filePath) {
        try {
            String content = FileUtil.readFileAsString(filePath);
            if (content == null || content.isBlank()) {
                throw new InvalidJobDescriptionException("Job description file is empty: " + filePath);
            }

            JobDescription jd = new JobDescription();
            jd.setFilePath(filePath);

            extractTitle(content, jd);
            extractCompany(content, jd);
            extractRequiredSkills(content, jd);
            extractMinExperience(content, jd);
            jd.setDescription(content);

            return jd;

        } catch (InvalidJobDescriptionException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidJobDescriptionException("Could not parse job description: " + filePath, e);
        }
    }

    private void extractTitle(String content, JobDescription jd) {
        Pattern p = Pattern.compile("(?i)(?:job title|position|role)\\s*:?\\s*(.+)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            jd.setJobTitle(m.group(1).trim());
        } else {
            // First non-blank line
            for (String line : content.split("\\n")) {
                if (!line.isBlank()) { jd.setJobTitle(line.trim()); break; }
            }
        }
    }

    private void extractCompany(String content, JobDescription jd) {
        Pattern p = Pattern.compile("(?i)(?:company|organization|employer)\\s*:?\\s*(.+)");
        Matcher m = p.matcher(content);
        if (m.find()) jd.setCompanyName(m.group(1).trim());
        else jd.setCompanyName("Unknown Company");
    }

    private void extractRequiredSkills(String content, JobDescription jd) {
        String lower = content.toLowerCase();

        // Find REQUIRED SKILLS section
        int start = lower.indexOf("required skills");
        if (start < 0) start = lower.indexOf("technical skills");
        if (start < 0) start = lower.indexOf("skills required");
        if (start < 0) start = lower.indexOf("skills:");

        String skillsBlock = start >= 0 ? content.substring(start, Math.min(content.length(), start + 600)) : content;

        // Extract comma/bullet separated tokens
        String[] tokens = skillsBlock.split("[,\\n\\r•\\-*|]+");
        for (String token : tokens) {
            String t = token.trim().toLowerCase().replaceAll("[^a-z0-9+.# /]", "").trim();
            if (t.length() > 1 && t.length() < 30 && !t.isBlank()) {
                double weight = DEFAULT_WEIGHTS.getOrDefault(t, 1.0);
                jd.addRequiredSkill(t, weight);
            }
        }

        // Fallback: if no skills found, add some defaults
        if (jd.getRequiredSkills().isEmpty()) {
            jd.addRequiredSkill("java", 2.0);
            jd.addRequiredSkill("sql", 1.5);
            jd.addRequiredSkill("communication", 1.0);
        }
    }

    private void extractMinExperience(String content, JobDescription jd) {
        Pattern p = Pattern.compile("(\\d+)\\+?\\s*(?:years?|yrs?)\\s*(?:of\\s*)?(?:experience|exp)",
                Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(content);
        if (m.find()) {
            jd.setMinExperienceYears(Integer.parseInt(m.group(1)));
        }
    }
}
