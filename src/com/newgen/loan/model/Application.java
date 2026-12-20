package com.newgen.loan.model;

import java.time.LocalDateTime;

// Represents a loan application and its product types and statuses.

public class Application {

    public enum ProductType {
        PERSONAL,
        EDUCATION
    }

    public enum Status {
        DRAFT,
        UNDER_REVIEW,
        CREDIT_APPROVAL,
        REJECTED,
        DISBURSEMENT,
        CORE_BANKING_PUSH,
        EXIT
    }


    private int applicationId;
    private int customerId;              
    private ProductType productType;     
    private double requestedAmount;      
    private int tenureMonths;            
    private double annualInterestRate;   
    private double emi;                  
    private double foir;                 
    private Status status;               
    private String branchCode;           
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private LocalDateTime decidedAt;


    public Application() {}

    public Application(int applicationId, int customerId, ProductType productType,
                       double requestedAmount, int tenureMonths, double annualInterestRate,
                       double emi, double foir, Status status, String branchCode,
                       LocalDateTime createdAt, LocalDateTime submittedAt, LocalDateTime decidedAt) {
        this.applicationId = applicationId;
        this.customerId = customerId;
        this.productType = productType;
        this.requestedAmount = requestedAmount;
        this.tenureMonths = tenureMonths;
        this.annualInterestRate = annualInterestRate;
        this.emi = emi;
        this.foir = foir;
        this.status = status;
        this.branchCode = branchCode;
        this.createdAt = createdAt;
        this.submittedAt = submittedAt;
        this.decidedAt = decidedAt;
    }


    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public ProductType getProductType() { return productType; }
    public void setProductType(ProductType productType) { this.productType = productType; }

    public double getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(double requestedAmount) { this.requestedAmount = requestedAmount; }

    public int getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(int tenureMonths) { this.tenureMonths = tenureMonths; }

    public double getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(double annualInterestRate) { this.annualInterestRate = annualInterestRate; }

    public double getEmi() { return emi; }
    public void setEmi(double emi) { this.emi = emi; }

    public double getFoir() { return foir; }
    public void setFoir(double foir) { this.foir = foir; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public LocalDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }

    @Override
    public String toString() {
        return "Application{" +
                "applicationId=" + applicationId +
                ", customerId=" + customerId +
                ", productType=" + productType +
                ", requestedAmount=" + requestedAmount +
                ", tenureMonths=" + tenureMonths +
                ", annualInterestRate=" + annualInterestRate +
                ", emi=" + emi +
                ", foir=" + foir +
                ", status=" + status +
                ", branchCode='" + branchCode + '\'' +
                ", createdAt=" + createdAt +
                ", submittedAt=" + submittedAt +
                ", decidedAt=" + decidedAt +
                '}';
    }
}
