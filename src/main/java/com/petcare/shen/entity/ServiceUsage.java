package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Entity
@Table(name = "ServiceUsage") // Khớp chính xác tên bảng trong SQL
public class ServiceUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UsageId") //
    private Integer usageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RecordId", nullable = false) //
    private MedicalRecord medicalRecord;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ServiceId", nullable = false) //
    private ServiceEntity service;

    @Column(name = "PriceAtTime", nullable = false) // Lưu giá thực tế tại lúc khám
    private BigDecimal priceAtTime;

    @Column(name = "Quantity") //
    private Integer quantity;

    @Column(name = "Note") //
    private String note;

    public ServiceUsage() {
    }

    // Getters & Setters
    public Integer getUsageId() {
        return usageId;
    }

    public void setUsageId(Integer usageId) {
        this.usageId = usageId;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    public ServiceEntity getService() {
        return service;
    }

    public void setService(ServiceEntity service) {
        this.service = service;
    }

    public BigDecimal getPriceAtTime() {
        return priceAtTime;
    }

    public void setPriceAtTime(BigDecimal priceAtTime) {
        this.priceAtTime = priceAtTime;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
