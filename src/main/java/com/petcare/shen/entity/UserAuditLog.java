package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "UserAuditLogs")
public class UserAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer logId;

    @Column(name = "TargetUserId")
    private Integer targetUserId;

    @Column(name = "ActionType")
    private String actionType;

    @Column(name = "Description")
    private String description;

    @Column(name = "ChangedBy")
    private String changedBy;

    @Column(name = "ChangedAt")
    private LocalDateTime changedAt = LocalDateTime.now();

    // Constructor, Getter, Setter
    public UserAuditLog() {}
    public UserAuditLog(Integer targetUserId, String actionType, String description, String changedBy) {
        this.targetUserId = targetUserId;
        this.actionType = actionType;
        this.description = description;
        this.changedBy = changedBy;
    }
    
    // Bạn tự generate Getter/Setter nhé
    public Integer getLogId() { return logId; }
    public void setLogId(Integer logId) { this.logId = logId; }
    public Integer getTargetUserId() { return targetUserId; }
    public void setTargetUserId(Integer targetUserId) { this.targetUserId = targetUserId; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }
}