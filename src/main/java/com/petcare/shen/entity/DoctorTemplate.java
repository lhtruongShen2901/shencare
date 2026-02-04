package com.petcare.shen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "DoctorTemplates")
public class DoctorTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TemplateId")
    private Integer templateId;

    @Column(name = "TemplateName", nullable = false)
    private String templateName; // Tên mẫu (VD: Khám Mắt Chuyên Sâu)

    // Lưu danh sách các trường cần khám, cách nhau bởi dấu phẩy
    // VD: "Nhãn áp trái,Nhãn áp phải,Kết mạc,Giác mạc"
    @Column(name = "FieldConfig", columnDefinition = "NVARCHAR(MAX)", nullable = false)
    private String fieldConfig;

    @Column(name = "CreatedBy")
    private Integer createdBy; // ID của Bác sĩ tạo mẫu này (để lọc mẫu riêng/chung)

    // =========================================================
    // CONSTRUCTORS
    // =========================================================

    public DoctorTemplate() {
    }

    public DoctorTemplate(String templateName, String fieldConfig, Integer createdBy) {
        this.templateName = templateName;
        this.fieldConfig = fieldConfig;
        this.createdBy = createdBy;
    }

    // =========================================================
    // GETTERS & SETTERS
    // =========================================================

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getFieldConfig() {
        return fieldConfig;
    }

    public void setFieldConfig(String fieldConfig) {
        this.fieldConfig = fieldConfig;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }
}