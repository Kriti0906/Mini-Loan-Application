# Mini Loan Origination Application
## Software Design Document

### 1. Project Overview

The Mini Loan Application is a Java-based, menu-driven console application developed for the Newgen Java and SQL Campus Assignment. It manages the complete loan origination lifecycle, from customer registration and draft loan capture through eligibility assessment, reviewer and credit approval, simulated disbursement, and transfer to a simulated Core Banking table.

The application supports `PERSONAL` and `EDUCATION` loan products and demonstrates Java object-oriented programming, JDBC database access, SQL reporting, financial calculations, database transactions, file handling, and scheduled background utilities.

### 2. Technology Stack

- **Programming Language:** Java 17
- **Database:** MySQL 8.0+
- **Database Connectivity:** JDBC (`lib/mysql-connector-j-8.4.0.jar`)
- **Build & Run Script:** `run.bat` (`javac` / `java` with UTF-8 encoding)
- **IDE:** Visual Studio Code
- **Database Tool:** MySQL Workbench / MySQL Shell

### 3. System Architecture

The application follows a layered architecture to separate user interaction, business rules, reporting, utilities, and database operations.

- **Model Layer (`model/`):** Plain Java classes and enums representing domain entities such as `Customer`, `Application`, `LoanDecision`, `Disbursement`, `ApplicationHistory`, `SystemAlert`, and `UtilityRun`.
- **Database Layer (`db/`):** Manages database configuration (`DBConfig` reading `src/db.properties`) and JDBC connections (`DBConnection`).
- **DAO Layer (`dao/`):** Performs all SQL CRUD operations using JDBC and `PreparedStatement`.
- **Service Layer (`service/`):** Implements business rules, validation, configurable parameters (`ProductConfig`, `BusinessDateConfig`), EMI/FOIR calculations, state control, and transaction handling.
- **Console Layer (`console/`):** Provides menu-driven user interaction and safe input parsing through `ConsoleHelper`.
- **Reports Layer (`reports/`):** Executes the six parameterised SQL reports and formats tabular console output.
- **Utility Layer (`utility/`):** Handles scheduled and manual background execution for overdue-review alerts, CSV export, and Core Banking data push.


### 4. Main Functional Modules

1. **Customer Registration:** Registers customers with name, date of birth, mobile number, address, KYC details, monthly net income, and existing monthly obligations.
2. **Customer Search:** Searches customers by ID, mobile number, or name keyword.
3. **Loan Application Capture:** Creates and edits `DRAFT` applications for `PERSONAL` or `EDUCATION` loans and displays application details and audit history.
4. **Eligibility Assessment:** Validates customer and product rules on submission, computes EMI and FOIR, saves the assessment snapshot, and routes the loan to `UNDER_REVIEW` or `REJECTED`.
5. **Review & Credit Approval:** Lets reviewers approve or reject `UNDER_REVIEW` applications and credit officers complete `CREDIT_APPROVAL` (with mandatory rejection reasons and an Application Form generation pointer on final approval).
6. **Loan Disbursement:** Disburses approved loans once using a globally unique disbursement reference and records the full approved amount.
7. **Core Banking Integration:** Transfers disbursed loan and customer details into the simulated `NG_CORE_BANKING` table and advances each case to `EXIT`.
8. **Overdue Review Utility:** Finds `UNDER_REVIEW` applications waiting more than two calendar days, creates persistent `REVIEW_OVERDUE` alerts without duplicates, and exports pending reviews to CSV.
9. **Loan Reports:** Exposes all six parameterised SQL reports through the console report menu.
10. **Business Date Configuration:** Lets users run the application with today's date (default) or a custom simulated date for testing age and overdue ageing rules.

### 5. Loan Eligibility Rules

All product parameters are stored in `ProductConfig.java` so business limits can be updated in one place.

#### PERSONAL Loan

- Loan amount: INR 50,000 to INR 5,00,000 (inclusive)
- Tenure: 12 to 60 months (inclusive)
- Minimum monthly income: INR 20,000
- Annual interest rate: 12%

#### EDUCATION Loan

- Loan amount: INR 1,00,000 to INR 10,00,000 (inclusive)
- Tenure: 12 to 84 months (inclusive)
- Minimum monthly income: INR 15,000
- Annual interest rate: 10%
- Co-borrower is not allowed.

#### Additional Validations

- Customer age must be between 21 and 60 completed years (checked using `Period.between`).
- Date of birth cannot be in the future.
- Mobile number must contain exactly 10 digits and be unique.
- Monthly income must be positive; existing monthly obligations cannot be negative.
- Only one active application per customer and product is allowed. Active statuses are `DRAFT`, `UNDER_REVIEW`, and `CREDIT_APPROVAL`. Re-applying is permitted after `REJECTED` or `EXIT`.
- Monetary values are formatted in Indian numbering format with the `INR` prefix (for example, `INR 1,00,000.00`).

### 6. Financial Calculations

#### EMI Calculation

EMI is calculated using the standard reducing-balance formula:

$$
EMI = \frac{P \times r \times (1+r)^n}{(1+r)^n - 1}
$$

Where:

- `P` = Requested loan amount
- `r` = Monthly interest rate (`annualRate / 12 / 100`)
- `n` = Loan tenure in months

#### FOIR Calculation

$$
FOIR(\%) = \frac{Existing\ Monthly\ Obligations + Rounded\ EMI}{Monthly\ Net\ Income} \times 100
$$

An application passes the affordability check when FOIR is less than or equal to 50%. Both EMI and FOIR are rounded to two decimal places using Java `BigDecimal` (`RoundingMode.HALF_UP`).

**Worked Example (`PERSONAL`, `INR 1,00,000`, 12 months, 12% p.a.):**
- EMI = `INR 8,884.88`
- At income `INR 30,000` and obligations `INR 5,000`: FOIR = `46.28%` (Pass)
- At income `INR 30,000` and obligations `INR 7,000`: FOIR = `52.95%` (Fail)

### 7. Application Workflow

Normal workflow:

`DRAFT → UNDER_REVIEW → CREDIT_APPROVAL → DISBURSEMENT → CORE_BANKING_PUSH → EXIT`

Rejection paths:

- `DRAFT → REJECTED` when automatic eligibility checks fail on submission (all failed rules are displayed).
- `UNDER_REVIEW → REJECTED` when rejected by a reviewer (reason required).
- `CREDIT_APPROVAL → REJECTED` when rejected by a credit officer (reason required).

Editing is permitted only in `DRAFT`. `REJECTED` and `EXIT` are terminal states with no further changes allowed.

### 8. Database Design

The `loan_db` database contains seven MySQL tables defined in `sql/schema.sql`:

- **customer:** Stores customer profile, date of birth, unique 10-digit mobile (`CHECK` length = 10), address, KYC details, monthly income, and existing obligations.
- **loan_application:** Stores loan requests, product and branch details, snapshotted financials, calculated EMI/FOIR, eligibility result and reasons, status, and reviewer decision details.
- **disbursement:** Stores disbursed amount, date, and globally unique disbursement reference. Enforces at most one disbursement per application via `UNIQUE(application_id)`.
- **application_history:** Maintains a chronological audit trail of every action, old/new status, user, timestamp, and remarks.
- **system_alerts:** Stores overdue-review alerts with `UNIQUE(application_id, alert_type)` to prevent duplicate alerts.
- **utility_run:** Logs every scheduled and manual utility execution (`SUCCESS`/`FAILURE`, counts, and any error message).
- **NG_CORE_BANKING:** Stores flat customer and loan details transferred to the simulated Core Banking system, with `UNIQUE(ApplicationID)` to prevent duplicate entries.

Primary keys, foreign keys (`ON DELETE RESTRICT`), `NOT NULL`, `ENUM`, `CHECK`, and `UNIQUE` constraints protect data integrity at the database level alongside Java validations.

### 9. Transaction Management

Multi-step operations—loan submission, reviewer decision, credit approval, disbursement, and Core Banking push—run inside explicit JDBC transactions (`conn.setAutoCommit(false)`).

Related updates share the same `Connection` so they either all `commit()` together or all `rollback()` if any step fails. This prevents partial status changes or missing audit records.

### 10. Automated Utilities

Both utilities implement `Runnable` and are managed by `UtilityRunner` using Java's `ScheduledExecutorService`, allowing identical logic for both scheduled runs and the "Run Utility Now" option.

#### Overdue Review Utility (`OverdueReviewUtility`)

- Checks applications currently in `UNDER_REVIEW` status.
- Identifies cases waiting more than two calendar days from submission based on the configured business date.
- Inserts one persistent `REVIEW_OVERDUE` alert per application using `INSERT IGNORE` and the table's `UNIQUE` constraint (no duplicates on repeat runs).
- Exports pending reviews to `pending_reviews_YYYYMMDD.csv` with an `OverdueFlag` column (`Yes`/`No`).
- Does not approve or reject applications automatically.

#### Core Data Push Utility (`CoreDataPushUtility`)

- Checks for applications in `CORE_BANKING_PUSH` status after simulated disbursement.
- Inserts customer and loan data into `NG_CORE_BANKING` (checking uniqueness first and backed by a `UNIQUE` constraint on `ApplicationID`).
- Advances each pushed application to the terminal `EXIT` status and records a `SYSTEM_UTILITY` audit entry in the same transaction.
- Processes each case in its own transaction so one failure never blocks other cases or drops records.

### 11. Reports

Six parameterised SQL reports are stored in `sql/reports.sql` and exposed through `ReportMenu`:

1. **Application Register:** Filter by product and status (optional; `ALL` for all records).
2. **Product Pipeline:** Application count and sum of requested amounts grouped by product/status, and by branch/product.
3. **Daily / Monthly / Quarterly Disbursement:** Count and total disbursed amount for a supplied date range, plus branch-wise breakdown.
4. **Overdue Reviews:** `UNDER_REVIEW` applications waiting more than two calendar days, showing customer, amount, and days waiting.
5. **Customers Without Disbursement:** Customers with at least one application and no disbursement across any application (returned once each).
6. **Repeat Applicants:** Customers with more than one application using `GROUP BY` and `HAVING`, with application count and total requested amount.

### 12. Exception Handling, Security and Configuration

- Input parsing uses `ConsoleHelper` so invalid numbers, dates, or choices do not crash the application.
- All user-input SQL queries use `PreparedStatement` with `?` placeholders to prevent SQL injection.
- `try-with-resources` closes JDBC resources and CSV writers cleanly.
- Database credentials stay in local `src/db.properties` (ignored by `.gitignore`); `src/db.properties.example` provides a safe template, and `DBConfig` keeps no hardcoded password fallback.
- JDBC uses `serverTimezone=Asia/Kolkata` so MySQL and Java timestamps match in IST.

### 13. Conclusion

The Mini Loan Application demonstrates clean layered Java design, JDBC transaction handling, MySQL constraints, accurate financial calculations, SQL reporting, and idempotent background utilities across the complete lending workflow.
