package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Services")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ServiceId")
    private Integer serviceId;

    @Column(name = "ServiceName", nullable = false, unique = true)
    private String serviceName;

    @Column(name = "Description", columnDefinition = "NVARCHAR(MAX)")
    private String description;

    // Giá mặc định/cơ bản (Sử dụng khi không khớp bất kỳ khoảng giá linh hoạt nào)
    @Column(name = "Price", nullable = false)
    private BigDecimal price;

    @Column(name = "DurationMinutes")
    private Integer durationMinutes = 30; // Mặc định 30 phút/ca

    @Column(name = "IsActive")
    private Boolean isActive = true;

    @Column(name = "ImageUrl")
    private String imageUrl;

    @Column(name = "DetailedDescription", columnDefinition = "NVARCHAR(MAX)")
    private String detailedDescription;

    @Column(name = "PreRequisites", columnDefinition = "NVARCHAR(MAX)")
    private String preRequisites; // VD: Cần nhịn ăn trước 8h

    @ManyToOne
    @JoinColumn(name = "CategoryId")
    private ServiceCategory category;

    @Column(name = "FormTemplate")
    private String formTemplate; // Giá trị: GENERAL, VACCINE, SURGERY, IMAGING

    // =========================================================
    // CẬP NHẬT MỚI: QUAN HỆ VỚI BẢNG GIÁ LINH HOẠT
    // =========================================================

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<ServicePrice> priceList = new ArrayList<>();

    // =========================================================
    // CONSTRUCTORS
    // =========================================================

    public ServiceEntity() {
    }

    // =========================================================
    // HELPER METHODS (Dùng để thêm/xóa khoảng giá dễ dàng hơn)
    // =========================================================

    public void addPrice(ServicePrice servicePrice) {
        priceList.add(servicePrice);
        servicePrice.setService(this);
    }

    public void removePrice(ServicePrice servicePrice) {
        priceList.remove(servicePrice);
        servicePrice.setService(null);
    }

    // =========================================================
    // GETTER & SETTER
    // =========================================================

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getDuration() {
        return this.durationMinutes;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDetailedDescription() {
        return detailedDescription;
    }

    public void setDetailedDescription(String detailedDescription) {
        this.detailedDescription = detailedDescription;
    }

    public String getPreRequisites() {
        return preRequisites;
    }

    public void setPreRequisites(String preRequisites) {
        this.preRequisites = preRequisites;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public void setCategory(ServiceCategory category) {
        this.category = category;
    }

    public String getFormTemplate() {
        return formTemplate;
    }

    public void setFormTemplate(String formTemplate) {
        this.formTemplate = formTemplate;
    }

    public List<ServicePrice> getPriceList() {
        return priceList;
    }

    public void setPriceList(List<ServicePrice> priceList) {
        this.priceList = priceList;
    }
}