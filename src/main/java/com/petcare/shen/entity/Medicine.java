package com.petcare.shen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Medicines")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer medicineId;

    // --- 1. IDENTIFICATION & CLASSIFICATION (Định danh & Phân loại) ---
    @Column(nullable = false, columnDefinition = "NVARCHAR(255)")
    private String medicineName; // Tên thương mại (VD: NexGard)

    @Column(columnDefinition = "NVARCHAR(255)")
    private String genericName; // Hoạt chất (VD: Afoxolaner)

    @Column(length = 100)
    private String concentration; // Hàm lượng/Nồng độ (VD: 500mg, 10%)

    @Column(length = 100)
    private String registrationNumber; // Số đăng ký (SĐK/GPNK)

    @Column(length = 50)
    private String skuCode; // Mã vạch / SKU

    @Column(name = "ImageUrl")
    private String imageUrl; // Ảnh sản phẩm

    @ManyToOne
    @JoinColumn(name = "CategoryId")
    private MedicineCategory category; // Nhóm thuốc

    private String manufacturer; // Nhà sản xuất
    private String countryOfOrigin;// Nước sản xuất

    // --- 2. LOGISTICS & MULTI-UNIT CONVERSION (Quy đổi đa đơn vị - Anh hóa) ---
    private String unitBox = "Box"; // Đơn vị lớn (Hộp)
    private String unitBlister = "Blister"; // Đơn vị trung gian (Vỉ)
    private String unitPill = "Pill"; // Đơn vị nhỏ nhất (Viên/ml)

    // Tỷ lệ quy đổi 2 cấp: 1 Box = ? Blisters | 1 Blister = ? Pills
    private Integer factorBoxToBlister = 1;
    private Integer factorBlisterToPill = 1;

    // Tồn kho tính theo đơn vị nhỏ nhất (unitPill)
    private Integer stockQuantity = 0;
    private Integer minStockLevel = 0;

    // --- 3. DETAILED PRICING (Quản lý giá chi tiết - Anh hóa) ---
    private Double priceBox = 0.0;
    private Double priceBlister = 0.0;
    private Double pricePill = 0.0;
    private Double importPrice = 0.0; // Giá vốn tính trên đơn vị nhập

    // --- 4. MEDICAL INFORMATION & STORAGE (Thông tin y khoa) ---
    private String packing; // Quy cách đóng gói
    private String routeOfAdmin; // Đường dùng (Uống, Tiêm...)

    @Column(length = 100)
    private String targetSpecies; // Target Species (Dog, Cat...)

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String storageCondition; // Điều kiện bảo quản

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String contraindication; // Chống chỉ định

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String sideEffect; // Tác dụng phụ

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String userManual; // Hướng dẫn sử dụng

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description; // Mô tả chung

    // --- 5. MANAGEMENT FLAGS (Cờ quản lý) ---
    private Boolean requiresPrescription = false; // Thuốc kê đơn?
    private Boolean isVaccine = false; // Là Vaccine?
    private Boolean isControlled = false; // Thuốc kiểm soát đặc biệt?
    private Boolean isActive = true;

    public Medicine() {
    }

    // --- GETTERS & SETTERS (Đã cập nhật theo tên biến tiếng Anh) ---
    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getGenericName() {
        return genericName;
    }

    public void setGenericName(String genericName) {
        this.genericName = genericName;
    }

    public String getConcentration() {
        return concentration;
    }

    public void setConcentration(String concentration) {
        this.concentration = concentration;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public MedicineCategory getCategory() {
        return category;
    }

    public void setCategory(MedicineCategory category) {
        this.category = category;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }

    public String getUnitBox() {
        return unitBox;
    }

    public void setUnitBox(String unitBox) {
        this.unitBox = unitBox;
    }

    public String getUnitBlister() {
        return unitBlister;
    }

    public void setUnitBlister(String unitBlister) {
        this.unitBlister = unitBlister;
    }

    public String getUnitPill() {
        return unitPill;
    }

    public void setUnitPill(String unitPill) {
        this.unitPill = unitPill;
    }

    public Integer getFactorBoxToBlister() {
        return factorBoxToBlister;
    }

    public void setFactorBoxToBlister(Integer factorBoxToBlister) {
        this.factorBoxToBlister = factorBoxToBlister;
    }

    public Integer getFactorBlisterToPill() {
        return factorBlisterToPill;
    }

    public void setFactorBlisterToPill(Integer factorBlisterToPill) {
        this.factorBlisterToPill = factorBlisterToPill;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Integer getMinStockLevel() {
        return minStockLevel;
    }

    public void setMinStockLevel(Integer minStockLevel) {
        this.minStockLevel = minStockLevel;
    }

    public Double getPriceBox() {
        return priceBox;
    }

    public void setPriceBox(Double priceBox) {
        this.priceBox = priceBox;
    }

    public Double getPriceBlister() {
        return priceBlister;
    }

    public void setPriceBlister(Double priceBlister) {
        this.priceBlister = priceBlister;
    }

    public Double getPricePill() {
        return pricePill;
    }

    public void setPricePill(Double pricePill) {
        this.pricePill = pricePill;
    }

    public Double getImportPrice() {
        return importPrice;
    }

    public void setImportPrice(Double importPrice) {
        this.importPrice = importPrice;
    }

    public String getPacking() {
        return packing;
    }

    public void setPacking(String packing) {
        this.packing = packing;
    }

    public String getRouteOfAdmin() {
        return routeOfAdmin;
    }

    public void setRouteOfAdmin(String routeOfAdmin) {
        this.routeOfAdmin = routeOfAdmin;
    }

    public String getTargetSpecies() {
        return targetSpecies;
    }

    public void setTargetSpecies(String targetSpecies) {
        this.targetSpecies = targetSpecies;
    }

    public String getStorageCondition() {
        return storageCondition;
    }

    public void setStorageCondition(String storageCondition) {
        this.storageCondition = storageCondition;
    }

    public String getContraindication() {
        return contraindication;
    }

    public void setContraindication(String contraindication) {
        this.contraindication = contraindication;
    }

    public String getSideEffect() {
        return sideEffect;
    }

    public void setSideEffect(String sideEffect) {
        this.sideEffect = sideEffect;
    }

    public String getUserManual() {
        return userManual;
    }

    public void setUserManual(String userManual) {
        this.userManual = userManual;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getRequiresPrescription() {
        return requiresPrescription;
    }

    public void setRequiresPrescription(Boolean requiresPrescription) {
        this.requiresPrescription = requiresPrescription;
    }

    public Boolean getIsVaccine() {
        return isVaccine;
    }

    public void setIsVaccine(Boolean vaccine) {
        isVaccine = vaccine;
    }

    public Boolean getIsControlled() {
        return isControlled;
    }

    public void setIsControlled(Boolean controlled) {
        isControlled = controlled;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}
