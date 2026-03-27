package com.resumescreener.util;

import com.resumescreener.exception.ResumeParseException;
import com.resumescreener.exception.ReportGenerationException;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Static file I/O helpers used across the application.
 * Demonstrates: Utility class, Exception Handling, File I/O
 */
public class FileUtil {

    // Prevent instantiation
    private FileUtil() {}

    /**
     * Reads an entire file into a single String.
     */
    public static String readFileAsString(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new ResumeParseException("File path cannot be null or empty.");
        }
        File file = new File(filePath);
        if (!file.exists()) {
            throw new ResumeParseException("File not found: " + filePath);
        }
        if (!file.isFile()) {
            throw new ResumeParseException("Path is not a file: " + filePath);
        }
        try {
            return new String(Files.readAllBytes(file.toPath()));
        } catch (IOException e) {
            throw new ResumeParseException("Could not read file: " + filePath, e);
        }
    }

    /**
     * Returns a list of file paths inside a directory matching the given extension.
     */
    public static List<String> getFilesInDirectory(String directoryPath, String extension) {
        List<String> filePaths = new ArrayList<>();
        File dir = new File(directoryPath);

        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("[FileUtil] Directory not found: " + directoryPath);
            return filePaths;
        }

        File[] files = dir.listFiles((d, name) ->
                name.toLowerCase().endsWith("." + extension.toLowerCase()));

        if (files != null) {
            for (File f : files) {
                filePaths.add(f.getAbsolutePath());
            }
        }
        return filePaths;
    }

    /**
     * Writes a string to a file, creating parent directories if needed.
     */
    public static void writeToFile(String content, String filePath) {
        try {
            File file = new File(filePath);
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(content);
            }
        } catch (IOException e) {
            throw new ReportGenerationException("Could not write to file: " + filePath, e);
        }
    }

    /**
     * Returns the file extension (without dot), e.g. "resume.txt" → "txt".
     */
    public static String getExtension(String filePath) {
        if (filePath == null || !filePath.contains(".")) return "";
        return filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase().trim();
    }

    /**
     * Returns just the filename without directory, e.g. "/data/resumes/john.txt" → "john.txt"
     */
    public static String getFileName(String filePath) {
        if (filePath == null) return "";
        return new File(filePath).getName();
    }

    /**
     * Returns true if the file exists and is readable.
     */
    public static boolean fileExists(String filePath) {
        if (filePath == null) return false;
        File f = new File(filePath);
        return f.exists() && f.isFile();
    }

    /**
     * Creates a directory (and parents) if it doesn't already exist.
     */
    public static void ensureDirectoryExists(String dirPath) {
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
