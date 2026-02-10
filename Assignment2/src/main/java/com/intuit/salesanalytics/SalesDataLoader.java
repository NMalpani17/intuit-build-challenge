package com.intuit.salesanalytics;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Loads and parses sales data from CSV files into {@link SaleRecord} objects.
 *
 * <p>Uses a functional stream pipeline for parsing, with built-in handling
 * for malformed rows (logged and skipped).</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class SalesDataLoader {

    /**
     * Loads sales records from a CSV file on the classpath.
     *
     * @param resourcePath classpath resource path (e.g. "/sales_data.csv")
     * @return list of parsed SaleRecord objects
     * @throws IOException if the file cannot be found or read
     */
    public List<SaleRecord> loadFromClasspath(String resourcePath) throws IOException {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new FileNotFoundException("Resource not found on classpath: " + resourcePath);
            }
            return parseStream(is);
        }
    }

    /**
     * Loads sales records from an external file path.
     *
     * @param filePath absolute or relative file path
     * @return list of parsed SaleRecord objects
     * @throws IOException if the file cannot be found or read
     */
    public List<SaleRecord> loadFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("File not found: " + filePath);
        }
        try (InputStream is = new FileInputStream(file)) {
            return parseStream(is);
        }
    }

    /**
     * Parses an input stream of CSV data into SaleRecord objects.
     * Skips the header row, filters empty lines, and gracefully handles
     * malformed records by logging a warning and skipping them.
     *
     * @param is the input stream to parse
     * @return list of valid SaleRecord objects
     */
    private List<SaleRecord> parseStream(InputStream is) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));

        return reader.lines()
                .skip(1) // Skip CSV header
                .filter(line -> !line.trim().isEmpty())
                .map(line -> line.split(","))
                .filter(fields -> fields.length >= 13)
                .map(fields -> {
                    try {
                        return new SaleRecord(fields);
                    } catch (Exception e) {
                        System.err.println("Warning: Skipping malformed record — " + e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}