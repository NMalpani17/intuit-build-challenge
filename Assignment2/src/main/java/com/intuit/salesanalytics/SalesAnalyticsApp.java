package com.intuit.salesanalytics;

import java.util.*;

/**
 * Main application demonstrating sales data analysis using Java Streams API.
 *
 * <p>Loads CSV data, runs all analytical operations, and prints formatted results.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class SalesAnalyticsApp {

    private static final String CSV_PATH = "/sales_data.csv";

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("         SALES DATA ANALYTICS APPLICATION");
        System.out.println("=".repeat(60));

        try {
            // Load data
            SalesDataLoader loader = new SalesDataLoader();
            List<SaleRecord> records = loader.loadFromClasspath(CSV_PATH);
            System.out.printf("Loaded %d sales records from %s%n%n", records.size(), CSV_PATH);

            SalesAnalyzer analyzer = new SalesAnalyzer(records);

            // 1. Summary Report
            printSummary(analyzer);

            // 2. Sales by Region
            System.out.println("=== TOTAL SALES BY REGION ===");
            analyzer.getTotalSalesByRegion()
                    .forEach((region, total) -> System.out.printf("  %-10s: $%,12.2f%n", region, total));
            System.out.println();

            // 3. Average Sale by Category
            System.out.println("=== AVERAGE SALE BY CATEGORY ===");
            analyzer.getAverageSaleByCategory()
                    .forEach((cat, avg) -> System.out.printf("  %-14s: $%,10.2f%n", cat, avg));
            System.out.println();

            // 4. Top 5 Salespersons
            System.out.println("=== TOP 5 SALESPERSONS ===");
            analyzer.getTopSalespersons(5)
                    .forEach((name, total) -> System.out.printf("  %-10s: $%,12.2f%n", name, total));
            System.out.println();

            // 5. Monthly Sales Trend
            System.out.println("=== MONTHLY SALES TREND ===");
            analyzer.getMonthlySalesTrend()
                    .forEach((month, total) -> System.out.printf("  %s: $%,12.2f%n", month, total));
            System.out.println();

            // 6. Category Statistics
            System.out.println("=== CATEGORY PERFORMANCE STATISTICS ===");
            analyzer.getCategoryStatistics().forEach((cat, stats) ->
                    System.out.printf("  %-14s: Count=%d, Total=$%,.2f, Avg=$%,.2f, Min=$%,.2f, Max=$%,.2f%n",
                            cat, stats.getCount(), stats.getSum(), stats.getAverage(),
                            stats.getMin(), stats.getMax()));
            System.out.println();

            // 7. Customer Type Analysis
            System.out.println("=== CUSTOMER TYPE ANALYSIS ===");
            analyzer.getCustomerTypeAnalysis().forEach((type, metrics) ->
                    System.out.printf("  %-10s: Transactions=%d, Total=$%,.2f, Avg=$%,.2f, Avg Discount=%.1f%%%n",
                            type, metrics.get("count"), metrics.get("totalSales"),
                            metrics.get("avgSales"), (Double) metrics.get("avgDiscount") * 100));
            System.out.println();

            // 8. Top 5 Profitable Products
            System.out.println("=== TOP 5 MOST PROFITABLE PRODUCTS ===");
            analyzer.getTopProfitableProducts(5)
                    .forEach((id, profit) -> System.out.printf("  Product %-6s: $%,10.2f profit%n", id, profit));
            System.out.println();

            // 9. Payment Method Distribution
            System.out.println("=== PAYMENT METHOD DISTRIBUTION ===");
            Map<String, Long> payments = analyzer.getPaymentMethodDistribution();
            long totalTx = payments.values().stream().mapToLong(Long::longValue).sum();
            payments.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .forEach(e -> System.out.printf("  %-15s: %,5d transactions (%.1f%%)%n",
                            e.getKey(), e.getValue(), (e.getValue() * 100.0) / totalTx));
            System.out.println();

            // 10. Quarterly Performance by Region
            System.out.println("=== QUARTERLY PERFORMANCE BY REGION ===");
            analyzer.getQuarterlyPerformanceByRegion().forEach((region, quarters) -> {
                System.out.println("  " + region + ":");
                quarters.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(e -> System.out.printf("    %s: $%,12.2f%n", e.getKey(), e.getValue()));
            });
            System.out.println();

            // 11. Sales Channel Effectiveness
            System.out.println("=== SALES CHANNEL EFFECTIVENESS ===");
            analyzer.getSalesChannelAnalysis().forEach((channel, metrics) ->
                    System.out.printf("  %-10s: Total=$%,12.2f, Avg Profit=$%,10.2f%n",
                            channel, metrics.get("totalSales"), metrics.get("avgProfit")));
            System.out.println();

            // 12. High-Value Transactions
            System.out.println("=== HIGH-VALUE TRANSACTIONS (>$9,000) ===");
            List<SaleRecord> highValue = analyzer.getHighValueTransactions(9000);
            System.out.printf("  Found %d high-value transactions%n", highValue.size());
            highValue.stream().limit(10).forEach(r ->
                    System.out.printf("  Product %-6s: $%,10.2f (%s, Rep: %s)%n",
                            r.getTransactionId(), r.getTotalAmount(), r.getRegion(), r.getSalesperson()));
            System.out.println();

            // 13. Discount Impact
            System.out.println("=== DISCOUNT IMPACT ANALYSIS ===");
            analyzer.getDiscountImpactAnalysis().forEach((band, metrics) ->
                    System.out.printf("  %-12s: Count=%,5.0f, Avg Sales=$%,8.2f, Avg Profit=$%,10.2f%n",
                            band, metrics.get("count"), metrics.get("avgSales"), metrics.get("avgProfit")));
            System.out.println();

            System.out.println("=".repeat(60));
            System.out.println("Analysis complete! All operations executed successfully.");

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printSummary(SalesAnalyzer analyzer) {
        System.out.println("=== OVERALL SUMMARY ===");
        Map<String, DoubleSummaryStatistics> summary = analyzer.generateSummaryReport();

        DoubleSummaryStatistics sales = summary.get("sales");
        DoubleSummaryStatistics profit = summary.get("profit");

        System.out.printf("  Sales:  Count=%d, Total=$%,.2f, Avg=$%,.2f, Min=$%,.2f, Max=$%,.2f%n",
                sales.getCount(), sales.getSum(), sales.getAverage(), sales.getMin(), sales.getMax());
        System.out.printf("  Profit: Count=%d, Total=$%,.2f, Avg=$%,.2f, Min=$%,.2f, Max=$%,.2f%n",
                profit.getCount(), profit.getSum(), profit.getAverage(), profit.getMin(), profit.getMax());
        System.out.printf("  Overall Profit Margin: %.2f%%%n%n",
                sales.getSum() > 0 ? (profit.getSum() / sales.getSum()) * 100 : 0);
    }
}