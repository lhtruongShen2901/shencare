package com.petcare.shen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "MedicalRecordDetails")
public class MedicalRecordDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DetailId")
    private Integer detailId;

    // Liên kết n-1 với hồ sơ bệnh án gốc
    @ManyToOne
    @JoinColumn(name = "RecordId")
    @com.fasterxml.jackson.annotation.JsonIgnore // Ngăn không cho quay ngược lại cha khi parse JSON
    private MedicalRecord medicalRecord;

    @Column(name = "FieldName", nullable = false)
    private String fieldName; // Tên chỉ số (VD: Huyết áp, Nhịp tim...)

    @Column(name = "FieldValue", columnDefinition = "NVARCHAR(MAX)")
    private String fieldValue; // Kết quả đo đạc (VD: 120/80, Bình thường...)

    @Column(name = "Unit")
    private String unit; // Đơn vị đo (kg, mmHg, %)

    // =========================================================
    // CONSTRUCTORS
    // =========================================================
    public MedicalRecordDetail() {
    }

    public MedicalRecordDetail(MedicalRecord medicalRecord, String fieldName, String fieldValue) {
        this.medicalRecord = medicalRecord;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    // =========================================================
    // GETTERS & SETTERS
    // =========================================================
    public Integer getDetailId() {
        return detailId;
    }

    public void setDetailId(Integer detailId) {
        this.detailId = detailId;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldValue() {
        return fieldValue;
    }

    public void setFieldValue(String fieldValue) {
        this.fieldValue = fieldValue;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
