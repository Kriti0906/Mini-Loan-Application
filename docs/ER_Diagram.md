# Mini Loan Origination Application
## Entity-Relationship (ER) Diagram

**Database:** `loan_db` (MySQL 8.0+)  
**Schema File:** `sql/schema.sql`  
**Total Tables:** 7

---

## 1. ER Diagram

```mermaid
erDiagram
    CUSTOMER {
        int customer_id PK "AUTO_INCREMENT"
        varchar_100 name "NOT NULL"
        date date_of_birth "NOT NULL"
        varchar_10 mobile UK "NOT NULL, CHECK len=10"
        varchar_255 address "NULL"
        varchar_50 kyc_details "NULL"
        decimal_15_2 monthly_income "NOT NULL"
        decimal_15_2 existing_monthly_obligations "NOT NULL, DEFAULT 0.00"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    LOAN_APPLICATION {
        int application_id PK "AUTO_INCREMENT"
        varchar_50 application_number UK "NOT NULL"
        int customer_id FK "NOT NULL"
        enum product "NOT NULL (PERSONAL, EDUCATION)"
        varchar_20 branch_code "NOT NULL, DEFAULT DEL01"
        varchar_100 branch_name "NOT NULL, DEFAULT Main Branch"
        decimal_15_2 requested_amount "NOT NULL"
        int tenure_months "NOT NULL"
        decimal_15_2 monthly_income "NOT NULL (snapshot)"
        decimal_15_2 existing_monthly_obligations "NOT NULL (snapshot)"
        decimal_5_2 annual_interest_rate "NOT NULL"
        decimal_15_2 proposed_emi "NOT NULL, DEFAULT 0.00"
        decimal_5_2 foir_percentage "NOT NULL, DEFAULT 0.00"
        boolean eligible "NOT NULL, DEFAULT FALSE"
        text eligibility_reasons "NULL"
        enum status "NOT NULL (7 stages), DEFAULT DRAFT"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
        datetime submitted_at "NULL"
        datetime decided_at "NULL"
        varchar_50 reviewer_code "NULL"
        varchar_255 decision_reason "NULL"
    }

    DISBURSEMENT {
        int disbursement_id PK "AUTO_INCREMENT"
        int application_id FK, UK "NOT NULL (1 per loan)"
        varchar_100 reference_number UK "NOT NULL (globally unique)"
        decimal_15_2 amount "NOT NULL"
        timestamp disbursed_at "DEFAULT CURRENT_TIMESTAMP"
    }

    APPLICATION_HISTORY {
        int history_id PK "AUTO_INCREMENT"
        int application_id FK "NOT NULL"
        varchar_50 action "NOT NULL"
        varchar_50 old_status "NULL"
        varchar_50 new_status "NOT NULL"
        varchar_50 performed_by "NOT NULL"
        timestamp performed_at "DEFAULT CURRENT_TIMESTAMP"
        varchar_255 remarks "NULL"
    }

    SYSTEM_ALERTS {
        int alert_id PK "AUTO_INCREMENT"
        int application_id FK "NOT NULL"
        varchar_50 alert_type "NOT NULL"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    UTILITY_RUN {
        int run_id PK "AUTO_INCREMENT"
        varchar_100 utility_name "NOT NULL"
        datetime started_at "NOT NULL"
        datetime completed_at "NULL"
        enum result "NOT NULL (SUCCESS, FAILURE)"
        int applications_processed "DEFAULT 0"
        int alerts_created "DEFAULT 0"
        text error_message "NULL"
    }

    NG_CORE_BANKING {
        int core_banking_id PK "AUTO_INCREMENT"
        int CustomerID "NOT NULL"
        int ApplicationID FK, UK "NOT NULL (no duplicates)"
        varchar_100 CustomerName "NOT NULL"
        varchar_255 Address "NULL"
        date DOB "NOT NULL"
        varchar_50 KYCDetails "NULL"
        decimal_15_2 ApprovedAmount "NOT NULL"
        decimal_15_2 DisbursedAmount "NOT NULL"
        datetime DisbursedDate "NOT NULL"
        timestamp pushed_at "DEFAULT CURRENT_TIMESTAMP"
    }

    CUSTOMER ||--o{ LOAN_APPLICATION : "submits (1 : N)"
    LOAN_APPLICATION ||--o| DISBURSEMENT : "settled by (1 : 0..1)"
    LOAN_APPLICATION ||--o{ APPLICATION_HISTORY : "audited by (1 : N)"
    LOAN_APPLICATION ||--o{ SYSTEM_ALERTS : "triggers (1 : N)"
    LOAN_APPLICATION ||--o| NG_CORE_BANKING : "pushed to (1 : 0..1)"
```

---

### 2. Relationships Explained

- **Customer to Loan Application (One-to-Many):** One customer can submit multiple loan applications over time (for example, re-applying after a rejection or applying for both `PERSONAL` and `EDUCATION` loans). Each application belongs to exactly one customer via `customer_id`.
- **Loan Application to Disbursement (One-to-Zero-or-One):** A loan application has no disbursement while in draft/review/rejected, and at most one disbursement once approved. The `UNIQUE` constraint on `disbursement.application_id` guarantees a loan can never be disbursed twice.
- **Loan Application to Application History (One-to-Many):** Every action on an application (`CREATED_DRAFT`, `SUBMIT`, `REVIEW_APPROVE`, `CREDIT_APPROVE`, `DISBURSE`, `CORE_BANKING_PUSH`, or rejection) adds one row in `application_history`, creating a full chronological audit trail.
- **Loan Application to System Alerts (One-to-Many):** An application can trigger alerts from background monitoring. A composite unique constraint on `(application_id, alert_type)` ensures the same alert type (such as `REVIEW_OVERDUE`) is saved only once per application.
- **Loan Application to NG_CORE_BANKING (One-to-Zero-or-One):** After disbursement, the loan is transferred once to the simulated Core Banking table before moving to `EXIT`. The `UNIQUE` constraint on `ApplicationID` prevents duplicate Core Banking entries.
- **Utility Run (Standalone):** `utility_run` has no foreign keys because it logs system-wide batch executions of `OverdueReviewUtility` and `CoreDataPushUtility` rather than a single loan.

---

### 3. Table Overview

- **customer:** Stores applicant personal details, date of birth, unique 10-digit mobile number, address, KYC details, monthly income, and existing monthly obligations.
- **loan_application:** Stores loan request, product (`PERSONAL` / `EDUCATION`), branch details, financial snapshot captured at submission, calculated EMI and FOIR, eligibility result, workflow status, and reviewer decision details.
- **disbursement:** Stores disbursed amount, timestamp, and a globally unique payment reference.
- **application_history:** Stores the permanent audit trail of every workflow action and status change.
- **system_alerts:** Stores overdue-review alerts generated by `OverdueReviewUtility`.
- **NG_CORE_BANKING:** Stores flat customer and loan disbursement details transferred for simulated Core Banking integration.
- **utility_run:** Logs each scheduled or manual utility execution (`started_at`, `completed_at`, `result`, counts, and any error message).

---

### 4. Key Constraints & Design Notes

- **Primary Keys (`PK`):** Every table uses an `AUTO_INCREMENT` integer primary key.
- **Foreign Keys (`FK`):** Linked with `ON DELETE RESTRICT` so customer and loan history cannot be deleted accidentally.
- **Unique Keys (`UK`):** Enforce unique `mobile`, `application_number`, `disbursement.application_id`, `disbursement.reference_number`, `(application_id, alert_type)`, and `NG_CORE_BANKING.ApplicationID`.
- **Check & Enum Constraints:** `CHECK (CHAR_LENGTH(mobile) = 10)` validates mobile length at the database level; `ENUM` restricts valid products, statuses, and utility results.
- **Financial Snapshots:** `monthly_income` and `existing_monthly_obligations` are copied onto `loan_application` on submission so past eligibility decisions remain accurate even if customer details change later.
- **Denormalized Integration Table:** `NG_CORE_BANKING` intentionally stores flat customer and disbursement details to match the external Core Banking target table format.
