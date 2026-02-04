package com.petcare.shen.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public class ServiceDTO {

    private Integer serviceId;
    private String serviceName;
    private String description;
    private BigDecimal price; // Giá mặc định
    private Integer durationMinutes;
    private Boolean isActive;
    private Integer categoryId; 
    private String detailedDescription;
    private String preRequisites;
    private MultipartFile imageFile; 
    private String formTemplate;

    // Danh sách các khoảng giá linh hoạt đi kèm
    private List<ServicePriceDTO> prices = new ArrayList<>();

    public ServiceDTO() {
    }

    // =========================================================
    // INNER DTO CHO BẢNG GIÁ LINH HOẠT
    // =========================================================
    public static class ServicePriceDTO {
        private Integer priceId;
        private String petType;      // DOG, CAT, ALL
        private String gender;       // M, F, ALL
        private Double minWeight;
        private Double maxWeight;
        private Integer minAgeMonths;
        private Integer maxAgeMonths;
        private BigDecimal calculatedPrice;
        private String description;

        // Getters & Setters cho Inner DTO
        public Integer getPriceId() { return priceId; }
        public void setPriceId(Integer priceId) { this.priceId = priceId; }
        public String getPetType() { return petType; }
        public void setPetType(String petType) { this.petType = petType; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public Double getMinWeight() { return minWeight; }
        public void setMinWeight(Double minWeight) { this.minWeight = minWeight; }
        public Double getMaxWeight() { return maxWeight; }
        public void setMaxWeight(Double maxWeight) { this.maxWeight = maxWeight; }
        public Integer getMinAgeMonths() { return minAgeMonths; }
        public void setMinAgeMonths(Integer minAgeMonths) { this.minAgeMonths = minAgeMonths; }
        public Integer getMaxAgeMonths() { return maxAgeMonths; }
        public void setMaxAgeMonths(Integer maxAgeMonths) { this.maxAgeMonths = maxAgeMonths; }
        public BigDecimal getCalculatedPrice() { return calculatedPrice; }
        public void setCalculatedPrice(BigDecimal calculatedPrice) { this.calculatedPrice = calculatedPrice; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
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

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }

    public String getFormTemplate() {
        return formTemplate;
    }

    public void setFormTemplate(String formTemplate) {
        this.formTemplate = formTemplate;
    }

    public List<ServicePriceDTO> getPrices() {
        return prices;
    }

    public void setPrices(List<ServicePriceDTO> prices) {
        this.prices = prices;
    }
}