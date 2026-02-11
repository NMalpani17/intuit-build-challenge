# Build Challenge - SWE1

Two Java assignments demonstrating concurrent programming and functional data analysis.

## Prerequisites

- Java JDK 21+
- Maven 3.6+

---

## Assignment 1: Producer-Consumer Pattern

Thread-safe data transfer system using a bounded blocking queue with `ReentrantLock` and `Condition` variables.

### Classes

- **Item** — Immutable data object with id, data, and timestamp
- **SharedQueue** — Bounded blocking queue with `enqueue()`, `dequeue()`, timed dequeue, and `getQueueStatus()`
- **Producer** — Reads items from source and enqueues them; blocks when queue is full
- **Consumer** — Dequeues items with timeout support; blocks when queue is empty
- **DataTransferManager** — Orchestrates threads with `startTransfer()`, `stopTransfer()`, `waitForCompletion()`, and `verifyTransfer()`
- **ProducerConsumerApp** — Main demo with 15 items, queue capacity 10

### How to Run

```bash
cd Assignment1
mvn clean compile
mvn exec:java -Dexec.mainClass="com.intuit.producerconsumer.ProducerConsumerApp"
```

### Tests (27 cases)

```bash
cd Assignment1
mvn test
```

Covers: item validation, FIFO ordering, blocking on full/empty queue, timed dequeue, producer/consumer lifecycle, transfer verification, edge cases.

### Sample Output

```
=== DATA TRANSFER STARTED ===
Items: 15 | Queue capacity: 10

[PRODUCER] Starting — 15 items to produce
[CONSUMER] Starting — expecting 15 items
[QUEUE] Enqueued: Item{id=1, data='Payload-1'} | Size: 1/10
[CONSUMER] Processed: Item{id=1, data='Payload-1'} (1/15)
...
[PRODUCER] Finished — 15 items produced
[CONSUMER] Finished — 15 items consumed

=== RESULTS ===
Source items:      15
Transferred items: 15
Transfer verified: true
```

---

## Assignment 2: Sales Data Analytics

Sales analysis application processing 1,000 CSV records using Java Streams API with `filter()`, `map()`, `collect()`, `groupingBy()`, `summarizingDouble()`, and `reduce()`.

### Classes

- **SaleRecord** — Immutable transaction record parsed from CSV with derived fields (profit, quarter, month)
- **SalesDataLoader** — Loads and parses CSV from classpath or file path; skips malformed rows gracefully
- **SalesAnalyzer** — 13 analytical methods, all returning data (not printing) for testability
- **SalesAnalyticsApp** — Main demo running all analyses

### Analytical Methods

`generateSummaryReport()`, `getTotalSalesByRegion()`, `getAverageSaleByCategory()`, `getTopSalespersons(n)`, `getMonthlySalesTrend()`, `getSalesByDateRange()`, `getCategoryStatistics()`, `getCustomerTypeAnalysis()`, `getTopProfitableProducts(n)`, `getPaymentMethodDistribution()`, `getQuarterlyPerformanceByRegion()`, `getSalesChannelAnalysis()`, `getHighValueTransactions(threshold)`, `getDiscountImpactAnalysis()`

### Dataset

[Kaggle Sales Dataset](https://www.kaggle.com/datasets/vinothkannaece/sales-dataset) — 1,000 transactions, 14 columns, comma-delimited. Placed in `Assignment2/src/main/resources/sales_data.csv`.

### How to Run

```bash
cd Assignment2
mvn clean compile
mvn exec:java -Dexec.mainClass="com.intuit.salesanalytics.SalesAnalyticsApp"
```

### Tests (32 cases)

```bash
cd Assignment2
mvn test
```

Covers: record parsing, profit/margin calculations, quarter logic, all 13 analysis methods, date range filtering, empty/single record datasets, invalid input handling.

### Sample Output

```
============================================================
         SALES DATA ANALYTICS APPLICATION
============================================================
Loaded 1000 sales records from /sales_data.csv

=== TOTAL SALES BY REGION ===
  North     : $1,369,612.51
  East      : $1,259,792.93
  West      : $1,235,608.93
  South     : $1,154,250.86

=== TOP 5 SALESPERSONS ===
  David     : $1,141,737.36
  Bob       : $1,080,990.63
  Eve       : $  970,183.99
  Alice     : $  965,541.77
  Charlie   : $  860,811.48

=== PAYMENT METHOD DISTRIBUTION ===
  Credit Card    :   345 transactions (34.5%)
  Bank Transfer  :   342 transactions (34.2%)
  Cash           :   313 transactions (31.3%)

Analysis complete! All operations executed successfully.
```

---

## Project Structure

```
├── Assignment1/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/intuit/producerconsumer/
│       │   ├── Item.java
│       │   ├── SharedQueue.java
│       │   ├── Producer.java
│       │   ├── Consumer.java
│       │   ├── DataTransferManager.java
│       │   └── ProducerConsumerApp.java
│       └── test/java/com/intuit/producerconsumer/
│           ├── ItemTest.java
│           ├── SharedQueueTest.java
│           ├── ProducerTest.java
│           ├── ConsumerTest.java
│           └── DataTransferManagerTest.java
│
├── Assignment2/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/intuit/salesanalytics/
│       │   ├── SaleRecord.java
│       │   ├── SalesDataLoader.java
│       │   ├── SalesAnalyzer.java
│       │   └── SalesAnalyticsApp.java
│       ├── main/resources/
│       │   └── sales_data.csv
│       └── test/java/com/intuit/salesanalytics/
│           ├── SaleRecordTest.java
│           ├── SalesDataLoaderTest.java
│           └── SalesAnalyzerTest.java
│
├── .gitignore
└── README.md
```

## Assumptions

- Single producer, single consumer for Assignment 1
- CSV is comma-delimited with ISO date format (YYYY-MM-DD)
- Profit calculated as: totalAmount - (unitCost × quantity)
- Malformed CSV rows are logged and skipped
- `Thread.sleep()` used to simulate real-world processing latency

## Author

**Niraj Malpani**