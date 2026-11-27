[![Java CI with Maven](https://github.com/Timer2334/ledger-tui/actions/workflows/maven.yml/badge.svg)](https://github.com/Timer2334/ledger-tui/actions/workflows/maven.yml)

# LedgerTUI

Terminal-based financial report aggregator and cross-period reconciliation tool for monthly and annual CSV ledgers.

Built with Java 21 and [Lanterna](https://github.com/mabe02/lanterna) — runs entirely in the terminal with keyboard-driven windows, dialogs, and summary tables, requiring no external database.

## Report Formats Comparison: Monthly vs. Annual

| | Monthly Report | Annual Report |
|---|---|---|
| **Filename Pattern** | `m.YYYYMM.csv` (e.g., `m.202001.csv`) | `y.YYYY.csv` (e.g., `y.2020.csv`) |
| **Import Mode** | Batch directory scan (loads all `m*` files) | Single file selection (loads a `y*` file) |
| **Data Granularity** | Itemized transactions (`quantity × sum_of_one`) | Pre-aggregated monthly totals |
| **Boolean Flag Format** | Uppercase (`TRUE` / `FALSE`) | Lowercase (`true` / `false`) |
| **Computed Analytics** | Total revenue, total cost, top-earning item & qty, largest expense & amount | Net profit per month, average monthly revenue, average monthly expense |
| **Role in Reconciliation** | Ground-truth totals derived from itemized records | High-level summary validated against monthly totals |

**In summary:**
* Import **monthly reports** when you need itemized performance metrics (profit leaders and peak expenses) and transaction-level totals.
* Import **annual reports** to inspect net monthly profit trends and yearly averages.
* Load **both** for the same fiscal year to run automated cross-report reconciliation and catch accounting discrepancies immediately.

---

## Quick Start

### Prerequisites
* **JDK 21+**
* **Apache Maven 3.8+**

### Build and Run

```bash
git clone [https://github.com/Timer2334/ledger-tui.git](https://github.com/Timer2334/ledger-tui.git)
cd ledger-tui
mvn compile dependency:copy-dependencies
```

Launch the TUI on **Linux / macOS**:
```bash
java -cp "target/classes:target/dependency/*" org.example.Main
```

Launch the TUI on **Windows (PowerShell / CMD)**:
```powershell
java -cp "target/classes;target/dependency/*" org.example.Main
```

> Sample CSV datasets are bundled in `exampleFiles/` (`m.202001.csv` and `y.2020.csv`) so you can test import, reconciliation, and analytics immediately after launching.

---

## Detailed Guide

1. [Input Data Specification](#input-data-specification)
2. [Interactive Workflow](#interactive-workflow)
3. [Application Behavior](#application-behavior)
4. [Architecture](#architecture)
5. [CI & Build Verification](#ci--build-verification)
6. [License](#license)

---

## Input Data Specification

All CSV files must be UTF-8 encoded and include a single header line (skipped automatically during parsing). Whitespace around values is trimmed.

### 1) Monthly Reports (`m.YYYYMM.csv`)

Each file represents one calendar month. The parser extracts the 4-digit year and 2-digit month (`01`–`12`) directly from characters `2..8` of the filename (e.g., `m.202001.csv` -> `JANUARY 2020`).

Schema: `item_name, is_expense, quantity, sum_of_one`

Example:
```csv
item_name, is_expense, quantity, sum_of_one
Balloons, TRUE, 5000, 5
Ice Cream Machines, TRUE, 12, 15000
Ice Cream Sales, FALSE, 1000, 120
```

Parsing the rows above produces the following monthly aggregation:
* **Total Revenue:** `120,000` (`1000 × 120`)
* **Total Cost:** `205,000` (`5000 × 5 + 12 × 15000`)
* **Top Profit Item:** `Ice Cream Sales` (`Qty: 1000`)
* **Largest Expense:** `Ice Cream Machines` (`Amount: 180,000`)

### 2) Annual Reports (`y.YYYY.csv`)

Each file summarizes one fiscal year. The parser extracts the 4-digit year from characters `2..6` of the filename (e.g., `y.2020.csv` -> `2020`).

Schema: `month, amount, is_expense`

Example:
```csv
month, amount, is_expense
01,100000,false
01,30000,true
02,321690,false
02,130000,true
03,999999,true
03,999999,false
```

Each month must contain two consecutive entries: one revenue record (`false`) and one expense record (`true`), in either order. Parsing the rows above produces:
* **Monthly Net Profit:** `JANUARY: 70,000`, `FEBRUARY: 191,690`, `MARCH: 0`
* **Average Monthly Revenue:** `473,896`
* **Average Monthly Expense:** `386,666`

---

## Interactive Workflow

After a brief startup splash screen (dismissed automatically after 1.5 seconds or on any keypress), LedgerTUI opens the main navigation menu.

### Main Menu

Use arrow keys (`↑` / `↓`) and `Enter` to select an action, or `Cancel` / `Esc` to exit.

![Main menu](images/1.png)

### Importing Reports

* **Add Annual Report** opens a file picker dialog. Select any `y.YYYY.csv` file to parse and register its yearly summary.

![Annual report file picker](images/2.png)

* **Add Monthly Report** opens a directory picker dialog. Select a folder containing one or more `m.YYYYMM.csv` files; all matching files in that directory are ingested in a single pass.

![Monthly reports directory picker](images/3.png)

### Report Reconciliation

Select **Report Reconciliation** to cross-check all loaded monthly totals against annual summaries for overlapping years.

Using the bundled files in `exampleFiles/`, January 2020 reports `120,000 / 205,000` in `m.202001.csv` versus `100,000 / 30,000` in `y.2020.csv`, immediately flagging the mismatch:

![Reconciliation discrepancy dialog](images/4.png)

If all overlapping months match, the dialog confirms `No discrepancies`.

### Viewing Financial Summaries

Both **View Annual Report Data** and **View Monthly Reports Data** first prompt you to pick from the currently loaded fiscal years:

![Year selection dialog](images/5.png)

* **Annual Report View** displays net profit (`revenue - cost`) for every recorded month alongside yearly average monthly revenue and expense:

![Annual report summary table](images/6.png)

* **Monthly Reports View** displays itemized aggregations per month, including total revenue, total cost, top-performing revenue item (with quantity), and largest expense (with amount):

![Monthly reports breakdown table](images/7.png)

---

## Application Behavior

### File Filtering Rules
* **Annual import:** Only regular files whose filename starts with `y` are processed; other files are ignored safely.
* **Monthly import:** Only top-level regular files inside the selected directory whose filename starts with `m` are processed (non-recursive).

### Reconciliation Logic
* LedgerTUI computes the set intersection of years present in both monthly and annual stores (`commonYears`).
* For each common year, months `01`–`12` are compared sequentially. Months present in only one of the two datasets are skipped rather than treated as errors.
* Equality between monthly and annual `MonthData` records is evaluated strictly on `totalRevenue` and `totalCost`, ignoring itemized metadata (`profitLeaderName`, `largestExpenseName`) that annual reports do not carry.
* Reconciliation halts on the first detected mismatch and returns `(Year, Month)`.

### Duplicate & Conflict Handling
* Re-importing an identical monthly or annual report is idempotent and leaves state unchanged.
* Importing a report for an already-loaded `(Year)` or `(Year, Month)` whose totals differ from existing in-memory data throws an `IllegalStateException` to prevent silent overwrites.

### Session Lifecycle & Arithmetic
* All financial totals use 64-bit signed integers (`long`) to prevent 32-bit overflow during `quantity × sum_of_one` calculations.
* Data is held in memory (`HashMap<Integer, YearData>`) for the duration of the terminal session; source CSV files are accessed read-only and never modified.

---

## Architecture

The codebase separates UI rendering, file-system orchestration, CSV processing, and domain models into focused packages under `src/main/java/org/example`:

| Package / Class | Responsibility |
|---|---|
| `Main` | Application entry point; initializes in-memory annual and monthly report stores |
| `UI` | Lanterna `MultiWindowTextGUI` screens, dialogs, tables, and menu event bindings |
| `AppController` | File/directory validation and dispatch to report processors |
| `processor.MonthlyReportProcessor` | Parses `m.YYYYMM.csv`, computes totals, profit leaders, and peak expenses |
| `processor.AnnualReportProcessor` | Parses `y.YYYY.csv` and builds yearly `MonthData[12]` structures |
| `processor.DataReconciliation` | Cross-validates overlapping years/months and reports discrepancies |
| `dataClass.*` | Immutable Java `record` models (`MonthData`, `YearData`, `MonthlyReport`, `YearlyReport`) and `MonthName` enum |
| `utils.*` | Generic `Pair<F, S>` record and file-reading utilities |

---

## CI & Build Verification

Continuous integration is configured via GitHub Actions (`.github/workflows/maven.yml`) and runs `mvn -B package --file pom.xml` on every push and pull request targeting `main`, along with Maven dependency graph submission.

Check the latest build history via the workflow badge:

[![Java CI with Maven](https://github.com/Timer2334/ledger-tui/actions/workflows/maven.yml/badge.svg)](https://github.com/Timer2334/ledger-tui/actions/workflows/maven.yml)

---

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
