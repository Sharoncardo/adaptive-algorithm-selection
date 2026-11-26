# Adaptive Optimization via Automated Algorithm Selection (AAS)

An academic engineering system for **Adaptive Optimization** through runtime meta-feature characterization and automated sorting algorithm selection. AAS examines measurable mathematical and structural properties of numeric datasets, evaluates a transparent rule-based decision model, executes the chosen algorithm, compares it across four core sorting algorithms on independent dataset copies using repeated executions (median time), and records persistent benchmarks in a remote **Supabase PostgreSQL** database.

---

## 1. System Architecture

AAS is engineered as a Spring Boot layered web application integrated with Supabase PostgreSQL and a responsive Bootstrap 5 dashboard:

```
[ User Browser / Web Client ]
          │
          │ HTTP / REST / Thymeleaf
          ▼
┌─────────────────────────────────────────────────────────────┐
│                 Spring Boot Backend (Java 21)               │
├──────────────────────────────┬──────────────────────────────┤
│ Presentation Controllers      │ ApiController, WebController │
├──────────────────────────────┼──────────────────────────────┤
│ Presentation Layer           │ Thymeleaf, HTML5, CSS3,      │
│                              │ Chart.js, Bootstrap 5.3      │
├──────────────────────────────┼──────────────────────────────┤
│ Meta-Feature Analyzer        │ MetaFeatureAnalyzer          │
│ - Size N                     │ - Duplicate Frequency %      │
│ - Sortedness %               │ - Extrema (Min, Max, Range)  │
├──────────────────────────────┼──────────────────────────────┤
│ Selection Engine             │ AlgorithmSelectionEngine     │
│                              │ (Rule-based decision tree)   │
├──────────────────────────────┼──────────────────────────────┤
│ Sorting Algorithm Library    │ Insertion Sort, Merge Sort,  │
│                              │ Quick Sort, Heap Sort        │
├──────────────────────────────┼──────────────────────────────┤
│ Verification & Measurement   │ CorrectnessVerifier          │
│                              │ 5-Run Median nanoTime + Ops  │
├──────────────────────────────┼──────────────────────────────┤
│ Persistence Layer            │ Spring Data JPA / Hibernate  │
└──────────────────────────────┴──────────────────────────────┘
          │
          │ PostgreSQL JDBC Driver (SSL Required)
          ▼
┌─────────────────────────────────────────────────────────────┐
│                 Supabase PostgreSQL Database                │
│  - Table: experiments                                       │
│  - Table: algorithm_comparisons                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 2. Technology Stack

- **Backend**:
  - Java 21 (Eclipse Adoptium OpenJDK 21 LTS)
  - Spring Boot 3.2.5
  - Spring Data JPA & Hibernate 6
  - Maven 3.9
- **Frontend**:
  - Thymeleaf Template Engine
  - HTML5 & Modern CSS3 (Responsive Blue-and-White theme)
  - JavaScript (ES6+ Fetch API, DOM Controller, Client-side Filtering & CSV generation)
  - Bootstrap 5.3 & Bootstrap Icons
  - Chart.js 4.4 (Multi-metric Execution Time & Operations Breakdown Charts)
- **Database**:
  - Supabase PostgreSQL (Cloud Database)
  - PostgreSQL JDBC Driver (`org.postgresql:postgresql`)

---

## 3. Core Enhancements & Features

### A. Repeated Executions & Median Execution Time
To eliminate JVM JIT warmup noise and CPU clock throttling variations, benchmark executions run **5 repeated iterations** on fresh, independent dataset clones. The **median execution time** is calculated and reported alongside the minimum and maximum observed runtimes.

### B. Dual Highlighting: Recommended vs. Fastest Measured Algorithm
The comparison dashboard highlights both:
- **Recommended Algorithm** (`badge-recommended`): Chosen by the AAS rule-based decision engine based on meta-features.
- **Fastest Measured Algorithm** (`badge-fastest`): The empirically fastest algorithm observed during the current benchmark.
- **Optimal Selection Match!** (`badge-optimal`): Displayed when the theoretical AAS recommendation matches the empirically fastest algorithm.

### C. Side-by-side Original vs. Sorted Output & Correctness Verification
- Displays original and sorted datasets side-by-side with element count badges.
- **Verification Guarantee**: Every run verifies:
  1. Monotonically non-decreasing order (\(\forall i: a_i \le a_{i+1}\)).
  2. Conservation of elements: Hash frequency matching guarantees zero data loss or value corruption.

### D. Multi-Metric Performance Visualizations
Interactive Chart.js visualizations render:
1. **Median Execution Time (ms)** with custom bar colors identifying recommended and fastest algorithms.
2. **Operations Breakdown** grouped bar chart comparing Key Comparisons vs Swaps/Shifts.

### E. History Search, Filtering & CSV Export
- Search experiment records by ID, pattern, or algorithm name.
- Filter dropdowns for Dataset Pattern and Algorithm.
- Live experiment counter (`X of Y records`).
- Client-side and server-side CSV export buttons (`/api/experiments/export/csv`).

### F. Rule-Based Automated Selection Engine
Documented decision rules implemented in `AlgorithmSelectionEngine.java`:

| Rule Identifier | Trigger Condition | Recommended Algorithm | Algorithmic Justification |
| :--- | :--- | :--- | :--- |
| `RULE_1_SMALL_DATASET` | \(N \le 45\) | **Insertion Sort** | For small datasets, constant factors dominate. Insertion Sort executes in-place in CPU cache with zero recursion overhead. |
| `RULE_2_NEARLY_SORTED` | \(N > 45\) and \(\text{Sortedness} \ge 85.0\%\) | **Insertion Sort** | Naturally adaptive: inner loop terminates in \(O(1)\) on ordered pairs, achieving near-linear \(O(N)\) runtime. |
| `RULE_3_REVERSE_SORTED` | \(N > 45\) and \(\text{Sortedness} \le 15.0\%\) | **Merge Sort** | Reverse order causes quadratic partition risks in standard quicksort. Merge Sort guarantees deterministic \(O(N \log N)\) bounds. |
| `RULE_4_HIGH_DUPLICATES` | \(N > 45\) and \(\text{Duplicate Freq} \ge 40.0\%\) | **Merge Sort** | Heavy duplicate clustering causes partition imbalance in two-way quicksort. Merge Sort guarantees stable logarithmic depth. |
| `RULE_5_LARGE_DATASET_INPLACE` | \(N \ge 2000\) | **Heap Sort** | Strictly in-place \(O(N \log N)\) with \(O(1)\) auxiliary space, avoiding both external buffers and deep recursion call stacks. |
| `RULE_6_GENERAL_RANDOM` | General Unsorted Distribution | **Quick Sort** | Lowest constant factors, cache locality, and median-of-three pivot selection deliver optimal average-case throughput. |

---

## 4. Supabase Database Schema

### Table: `experiments`
| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | `int8` (BIGINT) | NO | Primary key (Identity) |
| `original_dataset` | `text` | NO | Input dataset formatted string |
| `dataset_pattern` | `varchar` | YES | Selected or inferred pattern |
| `dataset_size` | `int4` (INTEGER) | NO | Element count \(N\) |
| `sortedness_percentage`| `float8` (DOUBLE) | YES | Calculated sortedness % |
| `duplicate_frequency` | `float8` (DOUBLE) | YES | Calculated duplicate % |
| `minimum_value` | `float8` (DOUBLE) | YES | Minimum numeric value |
| `maximum_value` | `float8` (DOUBLE) | YES | Maximum numeric value |
| `selected_algorithm` | `varchar` | YES | Recommended algorithm |
| `selection_reason` | `text` | YES | Documented explanation |
| `sorted_output` | `text` | YES | Resulting sorted dataset |
| `execution_time` | `int8` (BIGINT) | YES | Median runtime in nanoseconds |
| `operation_count` | `int8` (BIGINT) | YES | Total operations count |
| `correctness_status` | `bool` (BOOLEAN) | YES | Verification status |
| `created_at` | `timestamptz` | YES | Timestamp with timezone |

### Table: `algorithm_comparisons`
| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | `int8` (BIGINT) | NO | Primary key (Identity) |
| `experiment_id` | `int8` (BIGINT) | NO | Foreign key referencing `experiments(id)` |
| `algorithm_name` | `varchar` | NO | Name of compared algorithm |
| `execution_time` | `int8` (BIGINT) | YES | Median runtime in nanoseconds |
| `operation_count` | `int8` (BIGINT) | YES | Comparisons + Swaps/Moves |
| `correctness_status` | `bool` (BOOLEAN) | YES | Verification status |

---

## 5. Build, Test and Execution Instructions

### Running the Test Suite
```powershell
mvn clean test
```

### Building the Executable Package
```powershell
mvn clean package -DskipTests
```

### Running the Application
```powershell
java -jar target\aas-optimization-1.0.0.jar
```
Or:
```powershell
mvn spring-boot:run
```

Access in your browser:
- **Dashboard**: [http://localhost:8080/](http://localhost:8080/)
- **Experiment History**: [http://localhost:8080/history](http://localhost:8080/history)
- **Selection Rules & Theory**: [http://localhost:8080/rules](http://localhost:8080/rules)
