package com.newgen.loan.model;

import java.time.LocalDateTime;

// Represents a reviewer's decision on a loan application.
public class LoanDecision {



    public enum DecisionOutcome {
        APPROVED,
        REJECTED
    }


    private int decisionId;
    private int applicationId;          
    private String reviewerCode;        
    private DecisionOutcome outcome;    
    private String decisionReason;      
    private LocalDateTime decidedAt;

    
    public LoanDecision() {}

    public LoanDecision(int decisionId, int applicationId, String reviewerCode,
                        DecisionOutcome outcome, String decisionReason,
                        LocalDateTime decidedAt) {
        this.decisionId = decisionId;
        this.applicationId = applicationId;
        this.reviewerCode = reviewerCode;
        this.outcome = outcome;
        this.decisionReason = decisionReason;
        this.decidedAt = decidedAt;
    }


    public int getDecisionId() { return decisionId; }
    public void setDecisionId(int decisionId) { this.decisionId = decisionId; }

    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }

    public String getReviewerCode() { return reviewerCode; }
    public void setReviewerCode(String reviewerCode) { this.reviewerCode = reviewerCode; }

    public DecisionOutcome getOutcome() { return outcome; }
    public void setOutcome(DecisionOutcome outcome) { this.outcome = outcome; }

    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }

    public LocalDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }


    @Override
    public String toString() {
        return "LoanDecision{" +
                "decisionId=" + decisionId +
                ", applicationId=" + applicationId +
                ", reviewerCode='" + reviewerCode + '\'' +
                ", outcome=" + outcome +
                ", decisionReason='" + decisionReason + '\'' +
                ", decidedAt=" + decidedAt +
                '}';
    }
}
