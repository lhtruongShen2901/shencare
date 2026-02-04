package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ServicePrices")
public class ServicePrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PriceId")
    private Integer priceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ServiceId", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private ServiceEntity service;

    // Các điều kiện lọc (Có thể null nếu áp dụng cho tất cả)
    @Column(name = "PetType")
    private String petType; // DOG, CAT, ALL

    @Column(name = "Gender")
    private String gender; // M, F, ALL

    @Column(name = "MinWeight")
    private Double minWeight; // Khoảng cân nặng từ

    @Column(name = "MaxWeight")
    private Double maxWeight; // Khoảng cân nặng đến

    @Column(name = "MinAgeMonths")
    private Integer minAgeMonths; // Độ tuổi từ (tháng)

    @Column(name = "MaxAgeMonths")
    private Integer maxAgeMonths; // Độ tuổi đến (tháng)

    // Giá áp dụng
    @Column(name = "CalculatedPrice", nullable = false)
    private BigDecimal calculatedPrice;

    @Column(name = "Description")
    private String description; // Price description (e.g., Large Dog > 15kg)

    public ServicePrice() {
    }

    // Getters và Setters
    public Integer getPriceId() {
        return priceId;
    }

    public void setPriceId(Integer priceId) {
        this.priceId = priceId;
    }

    public ServiceEntity getService() {
        return service;
    }

    public void setService(ServiceEntity service) {
        this.service = service;
    }

    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = petType;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Double getMinWeight() {
        return minWeight;
    }

    public void setMinWeight(Double minWeight) {
        this.minWeight = minWeight;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public Integer getMinAgeMonths() {
        return minAgeMonths;
    }

    public void setMinAgeMonths(Integer minAgeMonths) {
        this.minAgeMonths = minAgeMonths;
    }

    public Integer getMaxAgeMonths() {
        return maxAgeMonths;
    }

    public void setMaxAgeMonths(Integer maxAgeMonths) {
        this.maxAgeMonths = maxAgeMonths;
    }

    public BigDecimal getCalculatedPrice() {
        return calculatedPrice;
    }

    public void setCalculatedPrice(BigDecimal calculatedPrice) {
        this.calculatedPrice = calculatedPrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}