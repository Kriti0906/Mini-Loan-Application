package com.newgen.loan.model;

import java.time.LocalDateTime;

//  Represents the disbursement record for an approved loan.
public class Disbursement {

   

    private int disbursementId;
    private int applicationId;        
    private String referenceNumber;   
    private double disbursedAmount;   
    private LocalDateTime disbursedAt;

   
    public Disbursement() {}

    public Disbursement(int disbursementId, int applicationId, String referenceNumber,
                        double disbursedAmount, LocalDateTime disbursedAt) {
        this.disbursementId = disbursementId;
        this.applicationId = applicationId;
        this.referenceNumber = referenceNumber;
        this.disbursedAmount = disbursedAmount;
        this.disbursedAt = disbursedAt;
    }

    

    public int getDisbursementId() { return disbursementId; }
    public void setDisbursementId(int disbursementId) { this.disbursementId = disbursementId; }

    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public double getDisbursedAmount() { return disbursedAmount; }
    public void setDisbursedAmount(double disbursedAmount) { this.disbursedAmount = disbursedAmount; }

    public LocalDateTime getDisbursedAt() { return disbursedAt; }
    public void setDisbursedAt(LocalDateTime disbursedAt) { this.disbursedAt = disbursedAt; }

    

    @Override
    public String toString() {
        return "Disbursement{" +
                "disbursementId=" + disbursementId +
                ", applicationId=" + applicationId +
                ", referenceNumber='" + referenceNumber + '\'' +
                ", disbursedAmount=" + disbursedAmount +
                ", disbursedAt=" + disbursedAt +
                '}';
    }
}
