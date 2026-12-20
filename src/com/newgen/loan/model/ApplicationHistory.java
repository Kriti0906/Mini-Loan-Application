package com.newgen.loan.model;

import java.time.LocalDateTime;

// Represents an application's status change history.
public class ApplicationHistory {


    private int historyId;
    private int applicationId;            
    private String action;                
    private String oldStatus;             
    private String newStatus;             
    private String performedBy;           
    private LocalDateTime performedAt;    
    private String remarks;               


   
    public ApplicationHistory() {}

    public ApplicationHistory(int historyId, int applicationId, String action,
                               String oldStatus, String newStatus,
                               String performedBy, LocalDateTime performedAt,
                               String remarks) {
        this.historyId = historyId;
        this.applicationId = applicationId;
        this.action = action;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.performedBy = performedBy;
        this.performedAt = performedAt;
        this.remarks = remarks;
    }

   

    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }

    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }

    public LocalDateTime getPerformedAt() { return performedAt; }
    public void setPerformedAt(LocalDateTime performedAt) { this.performedAt = performedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    
    @Override
    public String toString() {
        return "ApplicationHistory{" +
                "historyId=" + historyId +
                ", applicationId=" + applicationId +
                ", action='" + action + '\'' +
                ", oldStatus='" + oldStatus + '\'' +
                ", newStatus='" + newStatus + '\'' +
                ", performedBy='" + performedBy + '\'' +
                ", performedAt=" + performedAt +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}
