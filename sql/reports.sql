-- Application Register
-- Shows application details with customer name.
-- Product and status filters are optional.
SELECT 
    la.application_number,
    c.name AS customer_name,
    la.product,
    la.requested_amount,
    la.proposed_emi,
    la.status,
    la.submitted_at
FROM loan_application la
JOIN customer c ON la.customer_id = c.customer_id
WHERE (? IS NULL OR la.product = ?)
  AND (? IS NULL OR la.status = ?)
ORDER BY la.submitted_at DESC;

-- Product Pipeline
-- Counts applications and totals requested amounts by product and status
SELECT 
    product,
    status,
    COUNT(*) AS total_applications,
    COALESCE(SUM(requested_amount), 0.00) AS total_requested_amount
FROM loan_application
GROUP BY product, status
ORDER BY product, status;

-- Counts applications and totals requested amounts by branch and product
SELECT 
    branch_code,
    branch_name,
    product,
    COUNT(*) AS total_applications,
    COALESCE(SUM(requested_amount), 0.00) AS total_requested_amount
FROM loan_application
GROUP BY branch_code, branch_name, product
ORDER BY branch_code, product;

-- Disbursement Summary
-- Shows daily disbursement count and total amount for a date range.
SELECT 
    DATE(d.disbursed_at) AS disbursement_date,
    COUNT(d.disbursement_id) AS total_disbursed_count,
    COALESCE(SUM(d.amount), 0.00) AS total_disbursed_amount
FROM disbursement d
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY DATE(d.disbursed_at)
ORDER BY disbursement_date ASC;

-- Shows disbursement totals for each branch within a date range
SELECT 
    la.branch_code,
    la.branch_name,
    COUNT(d.disbursement_id) AS total_disbursed_count,
    COALESCE(SUM(d.amount), 0.00) AS total_disbursed_amount
FROM disbursement d
JOIN loan_application la ON d.application_id = la.application_id
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY la.branch_code, la.branch_name
ORDER BY la.branch_code ASC;

-- Overdue Reviews
-- Finds applications under review for more than two days.
-- Uses a reference date to calculate waiting time.
SELECT 
    la.application_id,
    la.application_number,
    c.name AS customer_name,
    la.product,
    la.requested_amount,
    la.submitted_at,
    DATEDIFF(?, DATE(la.submitted_at)) AS days_waiting
FROM loan_application la
JOIN customer c ON la.customer_id = c.customer_id
WHERE la.status = 'UNDER_REVIEW'
  AND DATEDIFF(?, DATE(la.submitted_at)) > 2
ORDER BY days_waiting DESC;

-- Customers Without Disbursement
-- Lists customers who have applications but no disbursements
SELECT DISTINCT 
    c.customer_id,
    c.name AS customer_name,
    c.mobile,
    c.monthly_income,
    c.created_at
FROM customer c
JOIN loan_application la ON c.customer_id = la.customer_id
WHERE c.customer_id NOT IN (
    SELECT DISTINCT la2.customer_id
    FROM loan_application la2
    JOIN disbursement d ON la2.application_id = d.application_id
)
ORDER BY c.customer_id ASC;

-- Repeat Applicants
-- Lists customers with multiple applications and their total requested amount
SELECT 
    c.customer_id,
    c.name AS customer_name,
    c.mobile,
    COUNT(la.application_id) AS total_applications,
    COALESCE(SUM(la.requested_amount), 0.00) AS total_requested_amount
FROM customer c
JOIN loan_application la ON c.customer_id = la.customer_id
GROUP BY c.customer_id, c.name, c.mobile
HAVING COUNT(la.application_id) > 1
ORDER BY total_applications DESC, total_requested_amount DESC;
