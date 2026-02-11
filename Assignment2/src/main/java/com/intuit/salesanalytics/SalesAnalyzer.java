package com.intuit.salesanalytics;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core analytics engine for sales data. All methods use Java Streams API
 * with functional operations like filter, map, collect, groupingBy, and reduce.
 *
 * <p>Each method is stateless and non-mutating — the underlying data is never modified.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public class SalesAnalyzer {

    private final List<SaleRecord> records;

    /**
     * Creates a SalesAnalyzer with the given dataset.
     *
     * @param records the list of sale records to analyze
     */
    public SalesAnalyzer(List<SaleRecord> records) {
        this.records = Objects.requireNonNull(records, "Records list must not be null");
    }

    /**
     * Calculates total sales grouped by region.
     *
     * @return map of region to total sales amount, sorted by value descending
     */
    public Map<String, Double> getTotalSalesByRegion() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getRegion,
                        Collectors.summingDouble(SaleRecord::getTotalAmount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * Calculates average sale amount grouped by product category.
     *
     * @return map of category to average sale amount
     */
    public Map<String, Double> getAverageSaleByCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductCategory,
                        Collectors.averagingDouble(SaleRecord::getTotalAmount)
                ));
    }

    /**
     * Identifies the top N salespersons by total sales.
     *
     * @param n number of top performers to return
     * @return ordered map of salesperson to total sales
     */
    public Map<String, Double> getTopSalespersons(int n) {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getSalesperson,
                        Collectors.summingDouble(SaleRecord::getTotalAmount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * Calculates total sales per month for trend analysis.
     *
     * @return sorted map of YYYY-MM to total sales
     */
    public Map<String, Double> getMonthlySalesTrend() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getMonth,
                        TreeMap::new,
                        Collectors.summingDouble(SaleRecord::getTotalAmount)
                ));
    }

    /**
     * Filters sales records within a date range (inclusive).
     *
     * @param startDate the start date
     * @param endDate   the end date
     * @return filtered list of records within the range
     */
    public List<SaleRecord> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return records.stream()
                .filter(r -> !r.getDate().isBefore(startDate) && !r.getDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    /**
     * Calculates comprehensive statistics per product category.
     *
     * @return map of category to summary statistics
     */
    public Map<String, DoubleSummaryStatistics> getCategoryStatistics() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductCategory,
                        Collectors.summarizingDouble(SaleRecord::getTotalAmount)
                ));
    }

    /**
     * Analyzes customer type distribution with key metrics.
     *
     * @return map of customer type to metrics (count, total, avgSales, avgDiscount)
     */
    public Map<String, Map<String, Object>> getCustomerTypeAnalysis() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCustomerType,
                        Collectors.collectingAndThen(Collectors.toList(), list -> {
                            Map<String, Object> metrics = new LinkedHashMap<>();
                            metrics.put("count", list.size());
                            metrics.put("totalSales", list.stream()
                                    .mapToDouble(SaleRecord::getTotalAmount).sum());
                            metrics.put("avgSales", list.stream()
                                    .mapToDouble(SaleRecord::getTotalAmount).average().orElse(0));
                            metrics.put("avgDiscount", list.stream()
                                    .mapToDouble(SaleRecord::getDiscount).average().orElse(0));
                            return metrics;
                        })
                ));
    }

    /**
     * Identifies top N most profitable products by total profit.
     *
     * @param n number of products to return
     * @return ordered map of product id to total profit
     */
    public Map<String, Double> getTopProfitableProducts(int n) {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getTransactionId,
                        Collectors.summingDouble(SaleRecord::getProfit)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * Calculates payment method distribution as count and percentage.
     *
     * @return map of payment method to transaction count
     */
    public Map<String, Long> getPaymentMethodDistribution() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getPaymentMethod,
                        Collectors.counting()
                ));
    }

    /**
     * Performs quarterly performance analysis grouped by region.
     *
     * @return nested map of region → quarter → total sales
     */
    public Map<String, Map<String, Double>> getQuarterlyPerformanceByRegion() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getRegion,
                        Collectors.groupingBy(
                                SaleRecord::getQuarter,
                                Collectors.summingDouble(SaleRecord::getTotalAmount)
                        )
                ));
    }

    /**
     * Analyzes sales channel effectiveness (Online vs Retail).
     *
     * @return map of channel to metrics (totalSales, avgProfit)
     */
    public Map<String, Map<String, Double>> getSalesChannelAnalysis() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getSalesChannel,
                        Collectors.collectingAndThen(Collectors.toList(), list -> {
                            Map<String, Double> metrics = new LinkedHashMap<>();
                            metrics.put("totalSales", list.stream()
                                    .mapToDouble(SaleRecord::getTotalAmount).sum());
                            metrics.put("avgProfit", list.stream()
                                    .mapToDouble(SaleRecord::getProfit).average().orElse(0));
                            return metrics;
                        })
                ));
    }

    /**
     * Finds high-value transactions above a given threshold.
     *
     * @param threshold minimum sale amount
     * @return list of records above the threshold, sorted descending
     */
    public List<SaleRecord> getHighValueTransactions(double threshold) {
        return records.stream()
                .filter(r -> r.getTotalAmount() > threshold)
                .sorted(Comparator.comparingDouble(SaleRecord::getTotalAmount).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Analyzes discount impact by grouping into bands and calculating metrics.
     *
     * @return ordered map of discount band to metrics
     */
    public Map<String, Map<String, Double>> getDiscountImpactAnalysis() {
        Map<String, List<SaleRecord>> groups = records.stream()
                .collect(Collectors.groupingBy(r -> {
                    double d = r.getDiscount();
                    if (d == 0) return "No Discount";
                    if (d <= 0.10) return "1-10%";
                    if (d <= 0.20) return "11-20%";
                    return "21%+";
                }));

        List<String> order = List.of("No Discount", "1-10%", "11-20%", "21%+");
        Map<String, Map<String, Double>> result = new LinkedHashMap<>();

        for (String band : order) {
            if (!groups.containsKey(band)) continue;
            List<SaleRecord> list = groups.get(band);
            Map<String, Double> metrics = new LinkedHashMap<>();
            metrics.put("count", (double) list.size());
            metrics.put("avgSales", list.stream().mapToDouble(SaleRecord::getTotalAmount).average().orElse(0));
            metrics.put("avgProfit", list.stream().mapToDouble(SaleRecord::getProfit).average().orElse(0));
            result.put(band, metrics);
        }
        return result;
    }

    /**
     * Generates a comprehensive summary report with overall statistics.
     *
     * @return map containing salesStats and profitStats
     */
    public Map<String, DoubleSummaryStatistics> generateSummaryReport() {
        Map<String, DoubleSummaryStatistics> summary = new LinkedHashMap<>();
        summary.put("sales", records.stream()
                .mapToDouble(SaleRecord::getTotalAmount).summaryStatistics());
        summary.put("profit", records.stream()
                .mapToDouble(SaleRecord::getProfit).summaryStatistics());
        return summary;
    }

    /** Returns total number of records. */
    public int getRecordCount() {
        return records.size();
    }
}