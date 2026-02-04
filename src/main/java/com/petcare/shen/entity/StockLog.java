package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "StockLogs")
public class StockLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer logId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MedicineId", nullable = false)
    private Medicine medicine;

    @Column(name = "ActionType", length = 20)
    private String actionType; // IMPORT, EXPORT, ADJUST, RETURN

    @Column(name = "QuantityChange")
    private Integer quantityChange; // + nhập, - xuất

    @Column(name = "Note", columnDefinition = "NVARCHAR(255)")
    private String note;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt = LocalDateTime.now();

    public StockLog() {
    }

    // Getters

    public Integer getLogId() {
        return logId;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public String getActionType() {
        return actionType;
    }

    public Integer getQuantityChange() {
        return quantityChange;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters

    public void setLogId(Integer logId) {
        this.logId = logId;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public void setQuantityChange(Integer quantityChange) {
        this.quantityChange = quantityChange;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
