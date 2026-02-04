package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "PrescriptionItems")
public class PrescriptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PrescriptionItemId")
    private Integer prescriptionItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RecordId", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore // Ngăn lỗi Lazy khi nạp đơn thuốc cũ
    private MedicalRecord medicalRecord;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MedicineId", nullable = false)
    private Medicine medicine;

    // --- CHI TIẾT KÊ ĐƠN & GIÁ ---
    @Column(name = "Quantity")
    private Integer quantity; // Số lượng kê đơn

    @Column(name = "unit")
    private String unit; // Đơn vị (Hộp, Vỉ, Viên)

    @Column(name = "unitPrice", precision = 18, scale = 2)
    private BigDecimal unitPrice; // Snapshot đơn giá lúc kê đơn

    @Column(name = "totalPrice", precision = 18, scale = 2)
    private BigDecimal totalPrice; // quantity * unitPrice

    @Column(name = "medicineName", columnDefinition = "NVARCHAR(255)")
    private String medicineName; // Lưu tên thuốc snapshot

    // --- LIỀU DÙNG Y KHOA ---
    @Column(name = "dosage")
    private String dosage; // VD: 1 viên/lần

    @Column(name = "frequency")
    private String frequency; // VD: 2 lần/ngày

    @Column(name = "duration")
    private String duration; // VD: 5 ngày

    @Column(name = "note", columnDefinition = "NVARCHAR(MAX)")
    private String note; // Ghi chú cách dùng (Uống sau ăn...)

    @Column(name = "IsPurchasedAtClinic")
    private Boolean purchasedAtClinic; // Lưu xuống DB để tính hóa đơn cho Lễ tân

    public PrescriptionItem() {
    }

    // --- HELPER METHOD: Tự động tính tổng tiền ---
    public void calculateTotalPrice() {
        if (this.unitPrice != null && this.quantity != null) {
            this.totalPrice = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity));
        } else {
            this.totalPrice = BigDecimal.ZERO;
        }
    }

    // --- GETTERS & SETTERS ---
    public Integer getPrescriptionItemId() {
        return prescriptionItemId;
    }

    public void setPrescriptionItemId(Integer prescriptionItemId) {
        this.prescriptionItemId = prescriptionItemId;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isPurchasedAtClinic() {
        return Boolean.TRUE.equals(purchasedAtClinic);
    }

    public void setPurchasedAtClinic(Boolean purchasedAtClinic) {
        this.purchasedAtClinic = purchasedAtClinic;
    }
}
