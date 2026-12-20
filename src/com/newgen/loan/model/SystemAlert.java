package com.newgen.loan.model;

import java.time.LocalDateTime;

//  Represents a system alert raised by the background utility
public class SystemAlert {

    

    private int alertId;
    private int applicationId;      
    private String alertType;       
    private LocalDateTime createdAt;

   
    public SystemAlert() {}

    
    public SystemAlert(int alertId, int applicationId, String alertType, LocalDateTime createdAt) {
        this.alertId = alertId;
        this.applicationId = applicationId;
        this.alertType = alertType;
        this.createdAt = createdAt;
    }

    

    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }

    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

   
    @Override
    public String toString() {
        return "SystemAlert{" +
                "alertId=" + alertId +
                ", applicationId=" + applicationId +
                ", alertType='" + alertType + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
