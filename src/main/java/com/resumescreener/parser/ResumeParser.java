package com.resumescreener.parser;

import com.resumescreener.model.Candidate;

/**
 * Contract for all resume parsers.
 * Demonstrates: Interface, Abstraction, Polymorphism
 */
public interface ResumeParser {
    /**
     * Parses a resume file and returns a populated Candidate object.
     */
    Candidate parse(String filePath);

    /**
     * Returns true if this parser supports the given file extension.
     */
    boolean isSupported(String fileExtension);
}
