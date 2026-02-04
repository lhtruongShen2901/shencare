package com.petcare.shen.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Suppliers")
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer supplierId;

    @Column(nullable = false, columnDefinition = "NVARCHAR(255)")
    private String supplierName;

    @Column(length = 20)
    private String phoneNumber;

    @Column(length = 100)
    private String email;

    @Column(length = 50)
    private String taxCode;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String address;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String note;

    @Column(length = 255)
    private String logoUrl;

    private Boolean isActive = true;

    private LocalDateTime startDate;

    private LocalDateTime stopDate;

    private LocalDateTime lastStatusChange;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String cooperationHistory;

    /**
     * BỔ SUNG: Danh sách ảnh chứng từ liên quan (hợp đồng, giấy ngưng hợp
     * tác...) Sử dụng bảng phụ 'SupplierDocuments' để lưu nhiều file
     */
    @ElementCollection(fetch = FetchType.EAGER) // Thêm dòng này để tải ảnh ngay lập tức
    @CollectionTable(name = "SupplierDocuments", joinColumns = @JoinColumn(name = "supplier_id"))
    @Column(name = "document_url")
    private List<String> documentUrls = new ArrayList<>();

    @OneToMany(mappedBy = "supplier", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ImportBatch> importBatches;

    public Supplier() {
    }

    // --- Getters & Setters ---
    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getStopDate() {
        return stopDate;
    }

    public void setStopDate(LocalDateTime stopDate) {
        this.stopDate = stopDate;
    }

    public LocalDateTime getLastStatusChange() {
        return lastStatusChange;
    }

    public void setLastStatusChange(LocalDateTime lastStatusChange) {
        this.lastStatusChange = lastStatusChange;
    }

    public String getCooperationHistory() {
        return cooperationHistory;
    }

    public void setCooperationHistory(String cooperationHistory) {
        this.cooperationHistory = cooperationHistory;
    }

    public List<ImportBatch> getImportBatches() {
        return importBatches;
    }

    public void setImportBatches(List<ImportBatch> importBatches) {
        this.importBatches = importBatches;
    }

    public List<String> getDocumentUrls() {
        return documentUrls;
    }

    public void setDocumentUrls(List<String> documentUrls) {
        this.documentUrls = documentUrls;
    }
}
