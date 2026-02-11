package com.intuit.salesanalytics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SalesDataLoaderTest {

    private final SalesDataLoader loader = new SalesDataLoader();

    @Test
    @DisplayName("Test loading CSV from classpath")
    void testLoadFromClasspath() throws IOException {
        List<SaleRecord> records = loader.loadFromClasspath("/sales_data.csv");
        assertFalse(records.isEmpty());
        assertEquals(1000, records.size());
    }

    @Test
    @DisplayName("Test file not found throws exception")
    void testFileNotFound() {
        assertThrows(FileNotFoundException.class,
                () -> loader.loadFromClasspath("/nonexistent.csv"));
    }

    @Test
    @DisplayName("Test loaded records have valid fields")
    void testRecordFieldsAreValid() throws IOException {
        List<SaleRecord> records = loader.loadFromClasspath("/sales_data.csv");
        SaleRecord first = records.get(0);

        assertNotNull(first.getTransactionId());
        assertNotNull(first.getDate());
        assertNotNull(first.getRegion());
        assertTrue(first.getTotalAmount() >= 0);
        assertTrue(first.getQuantity() > 0);
    }

    @Test
    @DisplayName("Test external file not found throws exception")
    void testExternalFileNotFound() {
        assertThrows(FileNotFoundException.class,
                () -> loader.loadFromFile("/fake/path/data.csv"));
    }
}