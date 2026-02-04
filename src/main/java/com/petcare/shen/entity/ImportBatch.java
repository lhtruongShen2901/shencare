package com.petcare.shen.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "ImportBatches")
public class ImportBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer batchId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MedicineId", nullable = false)
    @JsonIgnoreProperties({"importBatches", "stockLogs"}) // Ngắt vòng lặp vô tận khi gọi API
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "SupplierId")
    @JsonIgnoreProperties("importBatches") // Ngắt vòng lặp với nhà cung cấp
    private Supplier supplier;

    @Column(nullable = false)
    private String batchNumber;    // Số lô SX

    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date manufactureDate;  // Ngày sản xuất (MFG)

    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date expiryDate;       // Hạn sử dụng (EXP)

    // --- SỐ LƯỢNG QUY ĐỔI ĐA CẤP ---
    // SL nhập thực tế (Thường tính theo đơn vị lớn nhất như Hộp)
    private Integer quantityImported;

    // Tổng SL sau khi quy đổi ra đơn vị nhỏ nhất (Viên/ml) để quản lý tồn kho
    private Integer quantityConverted;

    // SL đơn vị nhỏ nhất còn lại trong lô này (trừ dần khi bán/kê đơn)
    private Integer remainingQuantity;

    // --- QUẢN LÝ GIÁ ---
    private Double importPriceTotal;   // Tổng tiền lô hàng (dùng để tính giá vốn)

    // --- KIỂM TRA CHẤT LƯỢNG (QA/QC) & LOGISTICS ---
    private Double receivedTemperature; // Nhiệt độ lúc nhận (Quan trọng cho Vaccine/Thuốc lạnh)
    private String packagingStatus;     // Tình trạng: Nguyên vẹn / Rách / Móp
    private String shelfLocation;       // Vị trí lưu kho cụ thể (Kệ/Tủ/Ngăn)

    @Temporal(TemporalType.TIMESTAMP)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date importDate = new Date(); // Ngày giờ thực hiện nhập kho

    public ImportBatch() {
    }

    // --- GETTERS & SETTERS ---
    public Integer getBatchId() {
        return batchId;
    }

    public void setBatchId(Integer batchId) {
        this.batchId = batchId;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public Date getManufactureDate() {
        return manufactureDate;
    }

    public void setManufactureDate(Date manufactureDate) {
        this.manufactureDate = manufactureDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getQuantityImported() {
        return quantityImported;
    }

    public void setQuantityImported(Integer quantityImported) {
        this.quantityImported = quantityImported;
    }

    public Integer getQuantityConverted() {
        return quantityConverted;
    }

    public void setQuantityConverted(Integer quantityConverted) {
        this.quantityConverted = quantityConverted;
    }

    public Integer getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(Integer remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public Double getImportPriceTotal() {
        return importPriceTotal;
    }

    public void setImportPriceTotal(Double importPriceTotal) {
        this.importPriceTotal = importPriceTotal;
    }

    public Double getReceivedTemperature() {
        return receivedTemperature;
    }

    public void setReceivedTemperature(Double receivedTemperature) {
        this.receivedTemperature = receivedTemperature;
    }

    public String getPackagingStatus() {
        return packagingStatus;
    }

    public void setPackagingStatus(String packagingStatus) {
        this.packagingStatus = packagingStatus;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public void setShelfLocation(String shelfLocation) {
        this.shelfLocation = shelfLocation;
    }

    public Date getImportDate() {
        return importDate;
    }

    public void setImportDate(Date importDate) {
        this.importDate = importDate;
    }
}
