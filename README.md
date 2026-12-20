# Mini Loan Origination Application

A modular, console-driven loan origination system implementing an end-to-end lending lifecycle with automated eligibility checks, transactional integrity, six SQL reports, and idempotent background utilities.

---

## Project Structure

```text
MiniLoanApplication/
├── src/
│   ├── db.properties.example
│   └── com/newgen/loan/
│       ├── model/
│       ├── db/
│       ├── dao/
│       ├── service/
│       ├── console/
│       ├── reports/
│       └── utility/
├── sql/
│   ├── schema.sql
│   └── reports.sql
├── lib/
│   └── mysql-connector-j-8.4.0.jar
├── docs/
│   ├── ER_Diagram.md
│   ├── Design_Document.md
│   ├── Test_Case_Document.md
│   ├── Test_Scenarios_Verification_Guide.md
│   └── Mini_Loan_Origination_Presentation.pptx
└── run.bat
```

## Loan Lifecycle

```text
DRAFT ──(Eligible)──► UNDER_REVIEW ──(Approve)──► CREDIT_APPROVAL ──(Approve)──► DISBURSEMENT ──► CORE_BANKING_PUSH ──► EXIT
  │                        │                             │
  ▼                        ▼                             ▼
REJECTED                REJECTED                      REJECTED   (Terminal)
```

## Tech Stack

- **Java 17**
- **JDBC**
- **MySQL**

## Key Formulas

- **EMI:** `P × r × (1+r)^n / ((1+r)^n - 1)` where `r = annualRate / 1200` (rounded to 2 decimals via `BigDecimal` `HALF_UP`)
- **FOIR:** `(existingObligations + roundedEMI) / monthlyIncome × 100` — eligible when **≤ 50%**

## How to Run

1. Run `sql/schema.sql` in **MySQL Workbench** or **MySQL Shell** (`\sql` mode) to create `loan_db`.
2. Copy `src/db.properties.example` to `src/db.properties` and set your MySQL username/password.
3. Run from PowerShell:
   ```powershell
   .\run.bat
   ```
