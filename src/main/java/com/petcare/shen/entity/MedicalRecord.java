package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "MedicalRecords")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RecordId")
    private Integer recordId;

    // Quan hệ 1-1: Mỗi Booking chỉ có một hồ sơ bệnh án duy nhất
    @OneToOne
    @JoinColumn(name = "BookingId", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "DoctorId")
    private User doctor;

    @Column(name = "VisitDate")
    private LocalDateTime visitDate;

    // =================================================================
    // CẬP NHẬT: SNAPSHOT GIÁ DỊCH VỤ (Hỗ trợ Billing)
    // =================================================================
    @Column(name = "ServicePriceAtTime", precision = 18, scale = 0)
    private BigDecimal servicePriceAtTime;

    // =================================================================
    // CẬP NHẬT: QUAN HỆ BẢNG CON (Prescription, Details, Attachments)
    // =================================================================
    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<PrescriptionItem> prescriptionItems;

    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ServiceUsage> serviceUsages = new ArrayList<>();

    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<MedicalRecordDetail> details = new ArrayList<>();

    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<MedicalRecordAttachment> attachments = new ArrayList<>();

    // =================================================================
    // THÔNG TIN KHÁM BỆNH CHUNG
    // =================================================================
    @Column(name = "Symptoms", columnDefinition = "NVARCHAR(MAX)")
    private String symptoms;

    @Column(name = "Diagnosis", columnDefinition = "NVARCHAR(MAX)")
    private String diagnosis;

    @Column(name = "Treatment", columnDefinition = "NVARCHAR(MAX)")
    private String treatment;

    @Column(name = "Prescription", columnDefinition = "NVARCHAR(MAX)")
    private String prescription; // Ghi chú đơn thuốc dạng text (nếu có)

    @Column(name = "DoctorNotes", columnDefinition = "NVARCHAR(MAX)")
    private String doctorNotes;

    @Column(name = "FollowUpDate")
    private LocalDateTime followUpDate;

    @Column(name = "CreatedAt", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UpdatedAt")
    private LocalDateTime updatedAt;

    // =================================================================
    // 1. SINH HIỆU & CHỈ SỐ CƠ BẢN (Vital Signs)
    // =================================================================
    @Column(name = "Weight")
    private Double weight;

    @Column(name = "Temperature")
    private Double temperature;

    @Column(name = "HeartRate")
    private Integer heartRate;

    @Column(name = "RespRate")
    private Integer respRate;

    @Column(name = "MucousMembrane")
    private String mucousMembrane;

    @Column(name = "CapillaryRefillTime")
    private String capillaryRefillTime;

    @Column(name = "BCS")
    private Integer bodyConditionScore;

    @Column(name = "PainScore")
    private Integer painScore;

    // =================================================================
    // 2. KHÁM CHI TIẾT (Physical Exam fields)
    // =================================================================
    @Column(name = "ExamSkin", columnDefinition = "NVARCHAR(MAX)")
    private String examSkin;
    @Column(name = "ExamEars", columnDefinition = "NVARCHAR(MAX)")
    private String examEars;
    @Column(name = "ExamEyes", columnDefinition = "NVARCHAR(MAX)")
    private String examEyes;
    @Column(name = "ExamAbdomen", columnDefinition = "NVARCHAR(MAX)")
    private String examAbdomen;
    @Column(name = "ExamOral", columnDefinition = "NVARCHAR(MAX)")
    private String examOral;
    @Column(name = "ExamLymphNodes", columnDefinition = "NVARCHAR(MAX)")
    private String examLymphNodes;
    @Column(name = "PhysicalExamNote", columnDefinition = "NVARCHAR(MAX)")
    private String physicalExamNote;

    public MedicalRecord() {
    }

    // =================================================================
    // GETTERS & SETTERS
    // =================================================================
    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public User getDoctor() {
        return doctor;
    }

    public void setDoctor(User doctor) {
        this.doctor = doctor;
    }

    public LocalDateTime getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDateTime visitDate) {
        this.visitDate = visitDate;
    }

    public BigDecimal getServicePriceAtTime() {
        return servicePriceAtTime;
    }

    public void setServicePriceAtTime(BigDecimal servicePriceAtTime) {
        this.servicePriceAtTime = servicePriceAtTime;
    }

    public List<PrescriptionItem> getPrescriptionItems() {
        return prescriptionItems;
    }

    public void setPrescriptionItems(List<PrescriptionItem> prescriptionItems) {
        this.prescriptionItems = prescriptionItems;
    }

    public List<ServiceUsage> getServiceUsages() {
        return serviceUsages;
    }

    public void setServiceUsages(List<ServiceUsage> serviceUsages) {
        this.serviceUsages = serviceUsages;
    }

    public List<MedicalRecordDetail> getDetails() {
        return details;
    }

    public void setDetails(List<MedicalRecordDetail> details) {
        this.details = details;
    }

    public List<MedicalRecordAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<MedicalRecordAttachment> attachments) {
        this.attachments = attachments;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public void setFollowUpDate(LocalDateTime followUpDate) {
        this.followUpDate = followUpDate;
    }

    public LocalDateTime getFollowUpDate() {
        return followUpDate;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }

    public Integer getRespRate() {
        return respRate;
    }

    public void setRespRate(Integer respRate) {
        this.respRate = respRate;
    }

    public String getMucousMembrane() {
        return mucousMembrane;
    }

    public void setMucousMembrane(String mucousMembrane) {
        this.mucousMembrane = mucousMembrane;
    }

    public String getCapillaryRefillTime() {
        return capillaryRefillTime;
    }

    public void setCapillaryRefillTime(String capillaryRefillTime) {
        this.capillaryRefillTime = capillaryRefillTime;
    }

    public Integer getBodyConditionScore() {
        return bodyConditionScore;
    }

    public void setBodyConditionScore(Integer bodyConditionScore) {
        this.bodyConditionScore = bodyConditionScore;
    }

    public Integer getPainScore() {
        return painScore;
    }

    public void setPainScore(Integer painScore) {
        this.painScore = painScore;
    }

    public String getExamSkin() {
        return examSkin;
    }

    public void setExamSkin(String examSkin) {
        this.examSkin = examSkin;
    }

    public String getExamEars() {
        return examEars;
    }

    public void setExamEars(String examEars) {
        this.examEars = examEars;
    }

    public String getExamEyes() {
        return examEyes;
    }

    public void setExamEyes(String examEyes) {
        this.examEyes = examEyes;
    }

    public String getExamAbdomen() {
        return examAbdomen;
    }

    public void setExamAbdomen(String examAbdomen) {
        this.examAbdomen = examAbdomen;
    }

    public String getExamOral() {
        return examOral;
    }

    public void setExamOral(String examOral) {
        this.examOral = examOral;
    }

    public String getExamLymphNodes() {
        return examLymphNodes;
    }

    public void setExamLymphNodes(String examLymphNodes) {
        this.examLymphNodes = examLymphNodes;
    }

    public String getPhysicalExamNote() {
        return physicalExamNote;
    }

    public void setPhysicalExamNote(String physicalExamNote) {
        this.physicalExamNote = physicalExamNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // =================================================================
    // LIFECYCLE CALLBACKS
    // =================================================================
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.visitDate == null) {
            this.visitDate = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void setFollowUpDate(LocalDate date) {
        if (date != null) {
            // Chuyển LocalDate sang LocalDateTime lúc 08:00:00
            this.followUpDate = date.atTime(java.time.LocalTime.of(8, 0));
        } else {
            this.followUpDate = null;
        }
    }

}
