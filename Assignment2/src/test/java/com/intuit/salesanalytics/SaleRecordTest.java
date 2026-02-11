package com.intuit.salesanalytics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SaleRecordTest {

    private SaleRecord createTestRecord() {
        String[] fields = {"1001", "2023-01-15", "Alice", "North", "5000.00", "10",
                "Electronics", "200.00", "500.00", "New", "0.10", "Credit Card", "Online"};
        return new SaleRecord(fields);
    }

    @Test
    @DisplayName("Test valid record construction and field parsing")
    void testValidConstruction() {
        SaleRecord record = createTestRecord();

        assertAll(
                () -> assertEquals("1001", record.getTransactionId()),
                () -> assertEquals(LocalDate.of(2023, 1, 15), record.getDate()),
                () -> assertEquals("Alice", record.getSalesperson()),
                () -> assertEquals("North", record.getRegion()),
                () -> assertEquals(5000.00, record.getTotalAmount(), 0.01),
                () -> assertEquals(10, record.getQuantity()),
                () -> assertEquals("Electronics", record.getProductCategory()),
                () -> assertEquals(200.00, record.getUnitCost(), 0.01),
                () -> assertEquals(500.00, record.getUnitPrice(), 0.01),
                () -> assertEquals("New", record.getCustomerType()),
                () -> assertEquals(0.10, record.getDiscount(), 0.01),
                () -> assertEquals("Credit Card", record.getPaymentMethod()),
                () -> assertEquals("Online", record.getSalesChannel())
        );
    }

    @Test
    @DisplayName("Test profit calculation: totalAmount - (unitCost * quantity)")
    void testProfitCalculation() {
        SaleRecord record = createTestRecord();
        // Profit = 5000 - (200 * 10) = 3000
        assertEquals(3000.00, record.getProfit(), 0.01);
    }

    @Test
    @DisplayName("Test profit margin percentage")
    void testProfitMargin() {
        SaleRecord record = createTestRecord();
        // Margin = (3000 / 5000) * 100 = 60%
        assertEquals(60.00, record.getProfitMargin(), 0.01);
    }

    @Test
    @DisplayName("Test profit margin is 0 when totalAmount is 0")
    void testProfitMarginZeroAmount() {
        String[] fields = {"1001", "2023-01-15", "Alice", "North", "0.00", "10",
                "Electronics", "200.00", "500.00", "New", "0.10", "Credit Card", "Online"};
        SaleRecord record = new SaleRecord(fields);
        assertEquals(0.0, record.getProfitMargin(), 0.01);
    }

    @Test
    @DisplayName("Test quarter calculation for all 4 quarters")
    void testQuarterCalculation() {
        assertEquals("Q1", makeRecordWithDate("2023-01-15").getQuarter());
        assertEquals("Q1", makeRecordWithDate("2023-03-31").getQuarter());
        assertEquals("Q2", makeRecordWithDate("2023-04-01").getQuarter());
        assertEquals("Q3", makeRecordWithDate("2023-07-15").getQuarter());
        assertEquals("Q4", makeRecordWithDate("2023-10-15").getQuarter());
    }

    @Test
    @DisplayName("Test month format returns YYYY-MM")
    void testMonthFormat() {
        SaleRecord record = createTestRecord();
        assertEquals("2023-01", record.getMonth());
    }

    @Test
    @DisplayName("Test invalid date throws exception")
    void testInvalidDate() {
        String[] fields = {"1001", "15-01-2023", "Alice", "North", "5000.00", "10",
                "Electronics", "200.00", "500.00", "New", "0.10", "Credit Card", "Online"};
        assertThrows(Exception.class, () -> new SaleRecord(fields));
    }

    @Test
    @DisplayName("Test invalid numeric field throws exception")
    void testInvalidNumericField() {
        String[] fields = {"1001", "2023-01-15", "Alice", "North", "invalid", "10",
                "Electronics", "200.00", "500.00", "New", "0.10", "Credit Card", "Online"};
        assertThrows(NumberFormatException.class, () -> new SaleRecord(fields));
    }

    @Test
    @DisplayName("Test insufficient fields throws exception")
    void testInsufficientFields() {
        String[] fields = {"1001", "2023-01-15", "Alice"};
        assertThrows(IllegalArgumentException.class, () -> new SaleRecord(fields));
    }

    @Test
    @DisplayName("Test toString contains key fields")
    void testToString() {
        SaleRecord record = createTestRecord();
        String str = record.toString();
        assertTrue(str.contains("1001"));
        assertTrue(str.contains("North"));
    }

    private SaleRecord makeRecordWithDate(String date) {
        String[] fields = {"1001", date, "Alice", "North", "5000.00", "10",
                "Electronics", "200.00", "500.00", "New", "0.10", "Credit Card", "Online"};
        return new SaleRecord(fields);
    }
}