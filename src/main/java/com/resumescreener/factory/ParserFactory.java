package com.resumescreener.factory;

import com.resumescreener.exception.ResumeParseException;
import com.resumescreener.parser.ResumeParser;
import com.resumescreener.parser.TextResumeParser;

import java.util.HashMap;
import java.util.Map;

/**
 * Creates the correct parser instance based on file type.
 * Demonstrates: Factory Pattern, Open/Closed Principle (add new parsers without changing engine)
 */
public class ParserFactory {

    // Registry maps file extension -> parser instance (Polymorphism in action)
    private static final Map<String, ResumeParser> registry = new HashMap<>();

    // Static initializer registers all supported parsers
    static {
        registry.put("txt", new TextResumeParser());
        // Future: registry.put("pdf", new PdfResumeParser());
        // Future: registry.put("docx", new DocxResumeParser());
    }

    /**
     * Returns the appropriate parser for the given file extension.
     * @param fileExtension e.g. "txt", "pdf"
     * @return ResumeParser instance
     * @throws ResumeParseException if extension is unsupported
     */
    public static ResumeParser getParser(String fileExtension) {
        if (fileExtension == null || fileExtension.isBlank()) {
            throw new ResumeParseException("File extension cannot be null or empty.");
        }
        ResumeParser parser = registry.get(fileExtension.toLowerCase().trim());
        if (parser == null) {
            throw new ResumeParseException(
                "No parser registered for file type: ." + fileExtension
                + ". Supported types: " + registry.keySet()
            );
        }
        return parser;
    }

    /**
     * Allows runtime registration of new parsers (Open/Closed Principle).
     */
    public static void registerParser(String extension, ResumeParser parser) {
        registry.put(extension.toLowerCase(), parser);
    }

    /**
     * Checks if a file extension is supported.
     */
    public static boolean isSupported(String extension) {
        return registry.containsKey(extension.toLowerCase());
    }
}
