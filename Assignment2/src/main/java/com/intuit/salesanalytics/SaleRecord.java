package com.intuit.salesanalytics;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Immutable value object representing a single sales transaction.
 *
 * <p>All fields are final and set through the constructor, ensuring
 * thread-safety and safe usage in stream operations.</p>
 *
 * @author Niraj Malpani
 * @version 1.0
 */
public final class SaleRecord {

    private final String transactionId;
    private final LocalDate date;
    private final String salesperson;
    private final String region;
    private final String productCategory;
    private final int quantity;
    private final double unitPrice;
    private final double unitCost;
    private final double totalAmount;
    private final String customerType;
    private final double discount;
    private final String paymentMethod;
    private final String salesChannel;

    /**
     * Constructs a SaleRecord by parsing CSV fields.
     *
     * @param fields array of strings from a CSV row
     * @throws IllegalArgumentException      if field count is insufficient
     * @throws java.time.format.DateTimeParseException if date is invalid
     * @throws NumberFormatException         if numeric fields are malformed
     */
    public SaleRecord(String[] fields) {
        if (fields.length < 13) {
            throw new IllegalArgumentException("Expected at least 13 fields, got: " + fields.length);
        }
        this.transactionId = fields[0].trim();
        this.date = LocalDate.parse(fields[1].trim());
        this.salesperson = fields[2].trim();
        this.region = fields[3].trim();
        this.totalAmount = Double.parseDouble(fields[4].trim());
        this.quantity = Integer.parseInt(fields[5].trim());
        this.productCategory = fields[6].trim();
        this.unitCost = Double.parseDouble(fields[7].trim());
        this.unitPrice = Double.parseDouble(fields[8].trim());
        this.customerType = fields[9].trim();
        this.discount = Double.parseDouble(fields[10].trim());
        this.paymentMethod = fields[11].trim();
        this.salesChannel = fields[12].trim();
    }

    // --- Getters ---

    public String getTransactionId() { return transactionId; }
    public LocalDate getDate() { return date; }
    public String getSalesperson() { return salesperson; }
    public String getRegion() { return region; }
    public String getProductCategory() { return productCategory; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getUnitCost() { return unitCost; }
    public double getTotalAmount() { return totalAmount; }
    public String getCustomerType() { return customerType; }
    public double getDiscount() { return discount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getSalesChannel() { return salesChannel; }

    // --- Derived fields ---

    /** Calculates profit: totalAmount - (unitCost * quantity) */
    public double getProfit() {
        return totalAmount - (unitCost * quantity);
    }

    /** Calculates profit margin as a percentage */
    public double getProfitMargin() {
        return totalAmount > 0 ? (getProfit() / totalAmount) * 100 : 0;
    }

    /** Returns quarter string (Q1-Q4) based on sale date */
    public String getQuarter() {
        int month = date.getMonthValue();
        return "Q" + ((month - 1) / 3 + 1);
    }

    /** Returns YYYY-MM formatted month for trend analysis */
    public String getMonth() {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    @Override
    public String toString() {
        return String.format("SaleRecord{id='%s', date=%s, region='%s', amount=%.2f}",
                transactionId, date, region, totalAmount);
    }
}