package com.petcare.shen.dto;

import org.springframework.web.multipart.MultipartFile;

public class ServiceCategoryDTO {
    private Integer categoryId;
    private String categoryName;
    private String description; // Mô tả ngắn
    private String detailedInfo; // Bài viết chi tiết
    private Boolean isActive;
    
    // Dùng để hứng file upload từ form
    private MultipartFile imageFile; 

    // Constructor mặc định
    public ServiceCategoryDTO() {}

    // Getter & Setter
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDetailedInfo() { return detailedInfo; }
    public void setDetailedInfo(String detailedInfo) { this.detailedInfo = detailedInfo; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public MultipartFile getImageFile() { return imageFile; }
    public void setImageFile(MultipartFile imageFile) { this.imageFile = imageFile; }
}