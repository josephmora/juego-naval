package com.cvc.batalla_naval.persistence;

/**
 * Interface for handling plain text files (CSV, TXT).
 * Follows Interface Segregation Principle.
 */
public interface IPlainTextFileHandler {
    void writeToFile(String fileName, String content);
    String[] readFromFile(String fileName);
    void appendToFile(String fileName, String content);
}