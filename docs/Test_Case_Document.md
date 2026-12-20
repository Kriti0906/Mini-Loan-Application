# Mini Loan Origination Application
## Test Case Document

**Environment:** Java 17 | JDBC | MySQL (`loan_db`) | Console UI (`run.bat`)  
**Currency Format:** Indian numbering with `INR` prefix (e.g., `INR 1,00,000.00`)  
**Overall Result:** 12 / 12 Scenarios Passed

---

### 1. Test Cases

#### TC-01 — Product Minimum / Maximum Boundaries
- **Input / Action:** Submit a `PERSONAL` loan with `INR 40,000` (min `INR 50,000`) and an `EDUCATION` loan with `INR 12,00,000` (max `INR 10,00,000`).
- **Result:** Both applications move to `REJECTED` and display every failed rule (amount range and FOIR when exceeded).
- **Verified In:** `ProductConfig`, `EligibilityService.evaluate()`
- **Status:** Pass

#### TC-02 — Age Boundaries (`20`, `21`, `60`, `61`)
- **Input / Action:** Register customers with dates of birth giving completed ages `20`, `21`, `60`, and `61` on the business date.
- **Result:** Ages `20` and `61` are rejected; ages `21` and `60` are accepted and assigned customer IDs.
- **Verified In:** `CustomerService.validateCustomer()` (`Period.between`)
- **Status:** Pass

#### TC-03 — Duplicate Mobile & Duplicate Active Application
- **Input / Action:** Register again using existing mobile `9876543210`, and try creating a second `PERSONAL` draft while one is already active.
- **Result:** Both are blocked with clear error messages. Re-applying is permitted only after `REJECTED` or `EXIT`.
- **Verified In:** `CustomerService.registerCustomer()`, `ApplicationDAO.hasActiveApplication()`
- **Status:** Pass

#### TC-04 — Worked EMI Formula Example
- **Input / Action:** Submit a `PERSONAL` loan for `INR 1,00,000` over `12` months at `12%` p.a.
- **Result:** EMI is calculated as exactly `INR 8,884.88` (rounded with `BigDecimal`, `HALF_UP`).
- **Verified In:** `CalculationService.calculateEMI()`
- **Status:** Pass

#### TC-05 — FOIR Boundary (`50%` and Above)
- **Input / Action:** Submit with income `INR 20,000` / obligations `INR 1,115.12` (`50.0%`) and with income `INR 30,000` / obligations `INR 7,000` (`52.95%`).
- **Result:** `50.0%` passes (`UNDER_REVIEW`); `52.95%` fails (`REJECTED`, exceeds `50%`).
- **Verified In:** `CalculationService.calculateFOIR()`, `EligibilityService.evaluate()`
- **Status:** Pass

#### TC-06 — Invalid State Transitions & Missing Rejection Reason
- **Input / Action:** Attempt to edit a `REJECTED` application, disburse from `UNDER_REVIEW`, or reject without entering a reason.
- **Result:** All invalid actions are blocked cleanly and application status remains unchanged.
- **Verified In:** `ApplicationService`, `ReviewService`, `DisbursementService`
- **Status:** Pass

#### TC-07 — Application Form Generation Pointer
- **Input / Action:** Approve an `UNDER_REVIEW` loan (`3 → 1`), then grant final Credit Approval (`3 → 2`).
- **Result:** Moves `UNDER_REVIEW → CREDIT_APPROVAL → DISBURSEMENT` and prints `[Document Generation Pointer]: Application Form generated.`
- **Verified In:** `ReviewMenu.processCreditApproval()`
- **Status:** Pass

#### TC-08 — Disbursement Uniqueness & Validation
- **Input / Action:** Disburse with `DISB-REF-1001`; retry the same application; reuse `DISB-REF-1001` on another application; try a blank reference.
- **Result:** First payout succeeds (`CORE_BANKING_PUSH`); repeated payout, duplicate reference, and blank reference are blocked.
- **Verified In:** `DisbursementService.disburseLoan()`, `UNIQUE` constraints on `disbursement`
- **Status:** Pass

#### TC-09 — Transactional Integrity & Audit Trail
- **Input / Action:** Run `submit`, `review`, `credit approval`, `disbursement`, and `core push` using `setAutoCommit(false)` and `commit()`.
- **Result:** Produces a complete, sequential audit trail in `application_history` with zero partial or orphaned rows.
- **Verified In:** `ApplicationService`, `ReviewService`, `DisbursementService`, `CoreDataPushUtility`
- **Status:** Pass

#### TC-10 — Review Ageing (`2` vs `3` Days)
- **Input / Action:** Submit an application on business date `2026-12-15`; run Report `4` on `2026-12-17` (`2` days) and `2026-12-18` (`3` days).
- **Result:** At `2` days, no overdue records appear; at `3` days, the application is listed with `Days Waiting = 3`.
- **Verified In:** `BusinessDateConfig`, `ReportService.runOverdueReviews()`
- **Status:** Pass

#### TC-11 — Repeat Utility Execution 
- **Input / Action:** Run `OverdueReviewUtility` (`6 → 1`) twice and `CoreDataPushUtility` (`6 → 2`) twice.
- **Result:** Overdue alerts create `1` alert (+ CSV export) on run 1 and `0` on run 2. Core Banking push processes `1` case to `EXIT` on run 1 and `0` on run 2.
- **Verified In:** `SystemAlertDAO` (`INSERT IGNORE` + `UNIQUE`), `CoreBankingDAO` (`UNIQUE ApplicationID`)
- **Status:** Pass

#### TC-12 — Persistence After Application Restart
- **Input / Action:** Exit via Option `8`, relaunch `.\run.bat`, and view the completed loan (`2 → 4`).
- **Result:** Status `EXIT`, amount `INR 1,00,000.00`, EMI `INR 8,884.88`, and all 6 audit entries reload directly from MySQL.
- **Verified In:** `DBConnection`, `ApplicationMenu.viewDetails()`
- **Status:** Pass

---

### 2. Verified End-to-End Audit Trail

```text
[2026-12-21T02:54:36] Action: CREATED_DRAFT     | null -> DRAFT                     | By: APPLICANT      | Note: Application created in DRAFT stage
[2026-12-21T02:57:01] Action: SUBMIT            | DRAFT -> UNDER_REVIEW             | By: APPLICANT      | Note: Eligibility checks passed successfully
[2026-12-21T02:57:45] Action: REVIEW_APPROVE    | UNDER_REVIEW -> CREDIT_APPROVAL   | By: REV_SMK        | Note: Reviewer approved application
[2026-12-21T02:58:10] Action: CREDIT_APPROVE    | CREDIT_APPROVAL -> DISBURSEMENT   | By: CRED_SMK       | Note: Credit approval completed; ready for disbursement
[2026-12-21T02:59:10] Action: DISBURSE          | DISBURSEMENT -> CORE_BANKING_PUSH | By: DISB_SMK       | Note: Disbursed INR 1,00,000.00 Ref: SMOKE-REF-001
[2026-12-21T02:59:30] Action: CORE_BANKING_PUSH | CORE_BANKING_PUSH -> EXIT         | By: SYSTEM_UTILITY | Note: Case data pushed to NG_CORE_BANKING; moved to EXIT terminal stage.
```

---

### 3. Quick MySQL Evidence Queries

```sql
USE loan_db;
SELECT * FROM customer;
SELECT application_id, application_number, product, branch_code, requested_amount, proposed_emi, foir_percentage, status FROM loan_application;
SELECT * FROM disbursement;
SELECT * FROM application_history ORDER BY application_id, performed_at;
SELECT * FROM system_alerts;
SELECT * FROM utility_run;
SELECT * FROM NG_CORE_BANKING;
```
