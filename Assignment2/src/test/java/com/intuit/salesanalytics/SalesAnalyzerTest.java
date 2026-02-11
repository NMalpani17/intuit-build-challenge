package com.intuit.salesanalytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SalesAnalyzerTest {

    private SalesAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        List<SaleRecord> testData = createTestData();
        analyzer = new SalesAnalyzer(testData);
    }

    private List<SaleRecord> createTestData() {
        List<SaleRecord> records = new ArrayList<>();
        records.add(makeRecord("1001", "2023-01-15", "Alice", "North", 5000, 10, "Electronics", 200, 500, "New", 0.10, "Credit Card", "Online"));
        records.add(makeRecord("1002", "2023-01-20", "Bob", "South", 3000, 5, "Furniture", 300, 600, "Returning", 0.05, "Cash", "Retail"));
        records.add(makeRecord("1003", "2023-02-10", "Charlie", "East", 7500, 15, "Electronics", 250, 500, "New", 0.15, "Bank Transfer", "Online"));
        records.add(makeRecord("1004", "2023-02-15", "Alice", "West", 4200, 7, "Clothing", 300, 600, "Returning", 0.20, "Credit Card", "Retail"));
        records.add(makeRecord("1005", "2023-03-05", "Bob", "North", 9000, 20, "Electronics", 200, 450, "New", 0.00, "Cash", "Online"));
        records.add(makeRecord("1006", "2023-03-20", "Charlie", "South", 2500, 5, "Food", 200, 500, "Returning", 0.10, "Bank Transfer", "Retail"));
        records.add(makeRecord("1007", "2023-04-12", "Alice", "East", 6000, 12, "Furniture", 250, 500, "New", 0.05, "Credit Card", "Online"));
        records.add(makeRecord("1008", "2023-05-18", "Bob", "West", 8500, 17, "Electronics", 300, 500, "Returning", 0.10, "Cash", "Retail"));
        records.add(makeRecord("1009", "2023-06-22", "Charlie", "North", 4500, 9, "Clothing", 250, 500, "New", 0.15, "Bank Transfer", "Online"));
        records.add(makeRecord("1010", "2023-07-30", "Alice", "South", 10000, 25, "Electronics", 200, 400, "Returning", 0.00, "Credit Card", "Retail"));
        return records;
    }

    private SaleRecord makeRecord(String id, String date, String rep, String region,
                                  double amount, int qty, String category, double cost,
                                  double price, String custType, double discount,
                                  String payment, String channel) {
        String[] fields = {id, date, rep, region, String.valueOf(amount), String.valueOf(qty),
                category, String.valueOf(cost), String.valueOf(price), custType,
                String.valueOf(discount), payment, channel};
        return new SaleRecord(fields);
    }

    // --- Core analysis tests ---

    @Test
    @DisplayName("Test total sales by region")
    void testTotalSalesByRegion() {
        Map<String, Double> result = analyzer.getTotalSalesByRegion();
        assertEquals(4, result.size());
        assertTrue(result.containsKey("North"));
        assertTrue(result.containsKey("South"));
        assertEquals(18500.0, result.get("North"), 0.01); // 5000 + 9000 + 4500
    }

    @Test
    @DisplayName("Test average sale by category")
    void testAverageSaleByCategory() {
        Map<String, Double> result = analyzer.getAverageSaleByCategory();
        assertTrue(result.containsKey("Electronics"));
        assertTrue(result.containsKey("Furniture"));
        // Electronics: (5000+7500+9000+8500+10000)/5 = 8000
        assertEquals(8000.0, result.get("Electronics"), 0.01);
    }

    @Test
    @DisplayName("Test top salespersons")
    void testTopSalespersons() {
        Map<String, Double> top2 = analyzer.getTopSalespersons(2);
        assertEquals(2, top2.size());
        // Alice: 5000+4200+6000+10000=25200, Bob: 3000+9000+8500=20500
        String firstKey = top2.keySet().iterator().next();
        assertEquals("Alice", firstKey);
    }

    @Test
    @DisplayName("Test monthly sales trend is sorted")
    void testMonthlySalesTrend() {
        Map<String, Double> trend = analyzer.getMonthlySalesTrend();
        List<String> months = new ArrayList<>(trend.keySet());
        // Should be chronologically sorted
        assertEquals("2023-01", months.get(0));
        assertEquals("2023-07", months.get(months.size() - 1));
    }

    @Test
    @DisplayName("Test sales by date range filter")
    void testSalesByDateRange() {
        List<SaleRecord> result = analyzer.getSalesByDateRange(
                LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 31));
        assertEquals(2, result.size()); // Jan 15 and Jan 20
    }

    @Test
    @DisplayName("Test date range with no results")
    void testSalesByDateRangeEmpty() {
        List<SaleRecord> result = analyzer.getSalesByDateRange(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31));
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test category statistics")
    void testCategoryStatistics() {
        Map<String, DoubleSummaryStatistics> stats = analyzer.getCategoryStatistics();
        assertTrue(stats.containsKey("Electronics"));
        assertEquals(5, stats.get("Electronics").getCount());
    }

    @Test
    @DisplayName("Test customer type analysis")
    void testCustomerTypeAnalysis() {
        Map<String, Map<String, Object>> result = analyzer.getCustomerTypeAnalysis();
        assertTrue(result.containsKey("New"));
        assertTrue(result.containsKey("Returning"));
        assertEquals(5, result.get("New").get("count"));
    }

    @Test
    @DisplayName("Test top profitable products")
    void testTopProfitableProducts() {
        Map<String, Double> result = analyzer.getTopProfitableProducts(3);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("Test payment method distribution")
    void testPaymentMethodDistribution() {
        Map<String, Long> result = analyzer.getPaymentMethodDistribution();
        assertEquals(3, result.size());
        assertTrue(result.containsKey("Credit Card"));
        assertTrue(result.containsKey("Cash"));
        assertTrue(result.containsKey("Bank Transfer"));
    }

    @Test
    @DisplayName("Test quarterly performance by region")
    void testQuarterlyPerformance() {
        Map<String, Map<String, Double>> result = analyzer.getQuarterlyPerformanceByRegion();
        assertTrue(result.containsKey("North"));
        assertTrue(result.get("North").containsKey("Q1"));
    }

    @Test
    @DisplayName("Test sales channel analysis")
    void testSalesChannelAnalysis() {
        Map<String, Map<String, Double>> result = analyzer.getSalesChannelAnalysis();
        assertTrue(result.containsKey("Online"));
        assertTrue(result.containsKey("Retail"));
        assertTrue(result.get("Online").get("totalSales") > 0);
    }

    @Test
    @DisplayName("Test high value transactions filter")
    void testHighValueTransactions() {
        List<SaleRecord> result = analyzer.getHighValueTransactions(8000);
        assertEquals(3, result.size()); // 8500, 9000, 10000
    }

    @Test
    @DisplayName("Test discount impact analysis")
    void testDiscountImpactAnalysis() {
        Map<String, Map<String, Double>> result = analyzer.getDiscountImpactAnalysis();
        assertTrue(result.containsKey("No Discount"));
        assertTrue(result.containsKey("1-10%"));
    }

    @Test
    @DisplayName("Test summary report")
    void testSummaryReport() {
        Map<String, DoubleSummaryStatistics> summary = analyzer.generateSummaryReport();
        assertTrue(summary.containsKey("sales"));
        assertTrue(summary.containsKey("profit"));
        assertEquals(10, summary.get("sales").getCount());
    }

    // --- Edge cases ---

    @Test
    @DisplayName("Test empty dataset")
    void testEmptyDataset() {
        SalesAnalyzer empty = new SalesAnalyzer(new ArrayList<>());
        assertTrue(empty.getTotalSalesByRegion().isEmpty());
        assertTrue(empty.getHighValueTransactions(9000).isEmpty());
        assertEquals(0, empty.getRecordCount());
    }

    @Test
    @DisplayName("Test single record dataset")
    void testSingleRecord() {
        List<SaleRecord> single = List.of(
                makeRecord("1001", "2023-01-15", "Alice", "North", 5000, 10,
                        "Electronics", 200, 500, "New", 0.10, "Credit Card", "Online"));
        SalesAnalyzer singleAnalyzer = new SalesAnalyzer(single);

        assertEquals(1, singleAnalyzer.getRecordCount());
        assertEquals(1, singleAnalyzer.getTotalSalesByRegion().size());
        assertEquals(5000.0, singleAnalyzer.getTotalSalesByRegion().get("North"), 0.01);
    }

    @Test
    @DisplayName("Test null records list throws exception")
    void testNullRecordsThrows() {
        assertThrows(NullPointerException.class, () -> new SalesAnalyzer(null));
    }
}